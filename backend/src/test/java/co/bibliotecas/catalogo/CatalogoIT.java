package co.bibliotecas.catalogo;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Instant;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import co.bibliotecas.TestcontainersConfiguration;

/** Catálogo público sobre los datos reales de la migración V2. */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class CatalogoIT {

	@Autowired
	MockMvc mvc;

	@Autowired
	JdbcTemplate jdbc;

	@Autowired
	JwtEncoder jwtEncoder;

	// ---------- Búsqueda ----------

	@Test
	void buscarGarciaMarquezSinTildesEncuentraSusTresLibrosOrdenadosPorTitulo() throws Exception {
		mvc.perform(get("/api/libros").param("q", "garcia marquez"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[*].titulo", contains(
						"Cien años de soledad",
						"Crónica de una muerte anunciada",
						"El amor en los tiempos del cólera")))
				.andExpect(jsonPath("$[*].autor", contains(
						"Gabriel García Márquez", "Gabriel García Márquez", "Gabriel García Márquez")));
	}

	@Test
	void laBusquedaNoDistingueMayusculasNiTildes() throws Exception {
		mvc.perform(get("/api/libros").param("q", "GARCÍA MÁRQUEZ"))
				.andExpect(jsonPath("$", hasSize(3)));
		mvc.perform(get("/api/libros").param("q", "cronica"))
				.andExpect(jsonPath("$[*].id", contains(3)));
		mvc.perform(get("/api/libros").param("q", "SÁBATO"))
				.andExpect(jsonPath("$[*].titulo", contains("El túnel")));
	}

	@Test
	void buscaPorTituloOAutor() throws Exception {
		mvc.perform(get("/api/libros").param("q", "principito"))
				.andExpect(jsonPath("$[*].id", contains(20)));
		mvc.perform(get("/api/libros").param("q", "orwell"))
				.andExpect(jsonPath("$[*].id", contains(19)));
	}

	@Test
	void losComodinesDeLikeSeBuscanComoTexto() throws Exception {
		mvc.perform(get("/api/libros").param("q", "%"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(0)));
		mvc.perform(get("/api/libros").param("q", "_"))
				.andExpect(jsonPath("$", hasSize(0)));
	}

	@Test
	void sinQDevuelveLos24LibrosOrdenadosPorTituloConSedesDisponibles() throws Exception {
		mvc.perform(get("/api/libros"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(24)))
				.andExpect(jsonPath("$[0].titulo").value("1984"))
				.andExpect(jsonPath("$[23].titulo").value("Un mundo feliz"))
				.andExpect(jsonPath("$[?(@.id == 2)].sedesDisponibles", contains(3)))
				// Libro 16 (El túnel): su único ejemplar está prestado.
				.andExpect(jsonPath("$[?(@.id == 16)].sedesDisponibles", contains(0)))
				.andExpect(jsonPath("$[0].paginas").doesNotExist());
	}

	// ---------- Detalle ----------

	@Test
	void detalleDelLibro2MuestraChapineroPrestadoHastaEl9DeEnero() throws Exception {
		mvc.perform(get("/api/libros/2"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(2))
				.andExpect(jsonPath("$.titulo").value("El amor en los tiempos del cólera"))
				.andExpect(jsonPath("$.paginas").value(464))
				.andExpect(jsonPath("$.sinopsis", containsString("Florentino Ariza")))
				.andExpect(jsonPath("$.disponibilidad[*].sede.nombre", contains(
						"Sede Chapinero", "Sede La Candelaria", "Sede Teusaquillo", "Sede Usaquén")))
				.andExpect(jsonPath("$.disponibilidad[0].sede.id").value(1))
				.andExpect(jsonPath("$.disponibilidad[0].sede.direccion").value("Calle 61 # 9-41"))
				.andExpect(jsonPath("$.disponibilidad[0].sede.horario").value("Lun a Sáb 8:00-20:00; Dom 10:00-16:00"))
				.andExpect(jsonPath("$.disponibilidad[0].sede.latitud").doesNotExist())
				.andExpect(jsonPath("$.disponibilidad[0].estado").value("PRESTADO"))
				.andExpect(jsonPath("$.disponibilidad[0].fechaDevolucion").value("2027-01-09"))
				.andExpect(jsonPath("$.disponibilidad[1].estado").value("DISPONIBLE"))
				.andExpect(jsonPath("$.disponibilidad[2].estado").value("DISPONIBLE"))
				.andExpect(jsonPath("$.disponibilidad[3].estado").value("DISPONIBLE"))
				// El contrato muestra fechaDevolucion: null explícito, no omitido.
				.andExpect(content().string(containsString("\"estado\":\"DISPONIBLE\",\"fechaDevolucion\":null")));
	}

	@Test
	@Transactional // MockMvc corre en el mismo hilo: ve la reserva insertada y todo se revierte al final
	void unaSedeCuyoUnicoEjemplarTieneReservaActivaApareceReservada() throws Exception {
		// Libro 8 (La casa grande) solo tiene el ejemplar 23, disponible, en la sede 6 (La Candelaria).
		Long usuario = jdbc.queryForObject("INSERT INTO usuarios (nombre, email, password_hash) "
				+ "VALUES ('Prueba', 'reservado-it@prueba.co', 'x') RETURNING id", Long.class);
		jdbc.update("INSERT INTO reservas (usuario_id, ejemplar_id, estado, creada_en, fecha_limite) "
				+ "VALUES (?, 23, 'ACTIVA', now(), now() + interval '48 hours')", usuario);

		mvc.perform(get("/api/libros/8"))
				.andExpect(jsonPath("$.disponibilidad", hasSize(1)))
				.andExpect(jsonPath("$.disponibilidad[0].sede.nombre").value("Sede La Candelaria"))
				.andExpect(jsonPath("$.disponibilidad[0].estado").value("RESERVADO"));
		mvc.perform(get("/api/libros").param("q", "la casa grande"))
				.andExpect(jsonPath("$[0].sedesDisponibles").value(0));
	}

	@Test
	@Transactional
	void unaReservaCanceladaNoQuitaDisponibilidad() throws Exception {
		Long usuario = jdbc.queryForObject("INSERT INTO usuarios (nombre, email, password_hash) "
				+ "VALUES ('Prueba', 'cancelada-it@prueba.co', 'x') RETURNING id", Long.class);
		jdbc.update("INSERT INTO reservas (usuario_id, ejemplar_id, estado, creada_en, fecha_limite, cancelada_en) "
				+ "VALUES (?, 23, 'CANCELADA', now(), now() + interval '48 hours', now())", usuario);

		mvc.perform(get("/api/libros/8"))
				.andExpect(jsonPath("$.disponibilidad[0].estado").value("DISPONIBLE"));
		mvc.perform(get("/api/libros").param("q", "la casa grande"))
				.andExpect(jsonPath("$[0].sedesDisponibles").value(1));
	}

	@Test
	void libroInexistenteDevuelveNoEncontrado() throws Exception {
		mvc.perform(get("/api/libros/999"))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.codigo").value("NO_ENCONTRADO"));
	}

	@Test
	void idNoNumericoDevuelveValidacion() throws Exception {
		mvc.perform(get("/api/libros/abc"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.codigo").value("VALIDACION"))
				.andExpect(jsonPath("$.campos").doesNotExist());
	}

	// ---------- Sedes ----------

	@Test
	void sedesDevuelveLasSeisConCoordenadas() throws Exception {
		mvc.perform(get("/api/sedes"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(6)))
				.andExpect(jsonPath("$[0].nombre").value("Sede Chapinero"))
				.andExpect(jsonPath("$[0].direccion").value("Calle 61 # 9-41"))
				.andExpect(jsonPath("$[0].latitud").value(4.6489))
				.andExpect(jsonPath("$[0].longitud").value(-74.0636));
	}

	// ---------- Token en rutas públicas y rutas inválidas ----------

	@Test
	void unTokenVencidoNoImpideVerElCatalogo() throws Exception {
		String vencido = token(Instant.now().minusSeconds(7200), Instant.now().minusSeconds(3600));

		mvc.perform(get("/api/libros").header("Authorization", "Bearer " + vencido))
				.andExpect(status().isOk());
		mvc.perform(get("/api/libros/2").header("Authorization", "Bearer " + vencido))
				.andExpect(status().isOk());
		mvc.perform(get("/api/sedes").header("Authorization", "Bearer " + vencido))
				.andExpect(status().isOk());
	}

	@Test
	void unTokenMalFormadoTampocoImpideVerElCatalogo() throws Exception {
		mvc.perform(get("/api/libros").header("Authorization", "Bearer basura"))
				.andExpect(status().isOk());
	}

	@Test
	void rutaInexistenteBajoRutaPublicaDevuelveNoEncontrado() throws Exception {
		mvc.perform(get("/api/libros/2/foo"))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.codigo").value("NO_ENCONTRADO"));
	}

	@Test
	void rutaInexistenteProtegidaDevuelve401SinTokenY404ConToken() throws Exception {
		mvc.perform(get("/api/no-existe"))
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.codigo").value("NO_AUTENTICADO"));
		mvc.perform(get("/api/no-existe").header("Authorization", "Bearer " + tokenValido()))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.codigo").value("NO_ENCONTRADO"));
	}

	@Test
	void metodoNoAdmitidoDevuelve401SinTokenY405ConToken() throws Exception {
		mvc.perform(put("/api/libros/2"))
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.codigo").value("NO_AUTENTICADO"));
		mvc.perform(put("/api/libros/2").header("Authorization", "Bearer " + tokenValido()))
				.andExpect(status().isMethodNotAllowed())
				.andExpect(jsonPath("$.codigo").value("METODO_NO_PERMITIDO"));
	}

	private String tokenValido() {
		return token(Instant.now(), Instant.now().plusSeconds(600));
	}

	private String token(Instant emitido, Instant expira) {
		JwtClaimsSet claims = JwtClaimsSet.builder().issuer("bibliotecas").subject("1")
				.issuedAt(emitido).expiresAt(expira).build();
		return jwtEncoder.encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), claims))
				.getTokenValue();
	}

}
