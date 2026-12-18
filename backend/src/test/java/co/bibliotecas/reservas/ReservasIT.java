package co.bibliotecas.reservas;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.matchesPattern;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.support.TransactionTemplate;

import com.jayway.jsonpath.JsonPath;

import co.bibliotecas.TestcontainersConfiguration;

/**
 * Reservas de punta a punta sobre PostgreSQL real: reglas, aislamiento entre usuarios y concurrencia
 * (bloqueo FOR UPDATE del usuario e índice único parcial, ADR 0001).
 *
 * Datos de V2 usados: el libro 8 (La casa grande) tiene un único ejemplar (23), disponible en la sede 6;
 * el libro 2 tiene un único ejemplar en Teusaquillo (sede 5); el libro 16 solo tiene un ejemplar prestado.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class ReservasIT {

	static final String FECHA_BOGOTA = "^\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}:\\d{2}-05:00$";

	@Autowired
	MockMvc mvc;
	@Autowired
	ReservaService servicio;
	@Autowired
	JdbcTemplate jdbc;
	@Autowired
	TransactionTemplate tx;

	/** Las reservas afectan la disponibilidad que comprueban otras clases de prueba: se borran siempre. */
	@AfterEach
	void limpiar() {
		jdbc.update("DELETE FROM reservas");
	}

	// =====================================================================
	// Flujo HTTP
	// =====================================================================

	@Test
	void reservarListarYCancelar() throws Exception {
		Usuario ana = registrar();

		String creada = reservar(ana, 2, 5)
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.id").isNumber())
				.andExpect(jsonPath("$.libro.id").value(2))
				.andExpect(jsonPath("$.libro.titulo").value("El amor en los tiempos del cólera"))
				.andExpect(jsonPath("$.libro.autor").value("Gabriel García Márquez"))
				.andExpect(jsonPath("$.libro.genero").doesNotExist())
				.andExpect(jsonPath("$.sede.id").value(5))
				.andExpect(jsonPath("$.sede.nombre").value("Sede Teusaquillo"))
				.andExpect(jsonPath("$.sede.direccion").value("Carrera 24 # 40-55"))
				.andExpect(jsonPath("$.sede.horario").value("Lun a Sáb 8:00-20:00; Dom 10:00-17:00"))
				.andExpect(jsonPath("$.sede.latitud").doesNotExist())
				.andExpect(jsonPath("$.estado").value("ACTIVA"))
				.andExpect(jsonPath("$.creadaEn", matchesPattern(FECHA_BOGOTA)))
				.andExpect(jsonPath("$.fechaLimite", matchesPattern(FECHA_BOGOTA)))
				.andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
		Integer id = JsonPath.read(creada, "$.id");
		OffsetDateTime creadaEn = OffsetDateTime.parse(JsonPath.read(creada, "$.creadaEn"));
		OffsetDateTime fechaLimite = OffsetDateTime.parse(JsonPath.read(creada, "$.fechaLimite"));
		assertThat(Duration.between(creadaEn, fechaLimite)).isEqualTo(Duration.ofHours(48));

		// El ejemplar deja de estar disponible para los demás.
		mvc.perform(get("/api/libros/2"))
				.andExpect(jsonPath("$.disponibilidad[?(@.sede.id == 5)].estado", contains("RESERVADO")));

		// Listar: mismo formato, leído de la base (las fechas siguen en hora de Bogotá).
		mvc.perform(get("/api/reservas").header("Authorization", ana.bearer()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(1)))
				.andExpect(jsonPath("$[0].id").value(id))
				.andExpect(jsonPath("$[0].libro.titulo").value("El amor en los tiempos del cólera"))
				.andExpect(jsonPath("$[0].sede.nombre").value("Sede Teusaquillo"))
				.andExpect(jsonPath("$[0].estado").value("ACTIVA"))
				.andExpect(jsonPath("$[0].creadaEn").value(creadaEn.toString()))
				.andExpect(jsonPath("$[0].fechaLimite").value(fechaLimite.toString()));

		// Cancelar: 204 sin cuerpo; el ejemplar vuelve a estar disponible.
		mvc.perform(delete("/api/reservas/" + id).header("Authorization", ana.bearer()))
				.andExpect(status().isNoContent())
				.andExpect(result -> assertThat(result.getResponse().getContentLength()).isZero());
		mvc.perform(get("/api/reservas").header("Authorization", ana.bearer()))
				.andExpect(jsonPath("$", hasSize(0)));
		mvc.perform(get("/api/libros/2"))
				.andExpect(jsonPath("$.disponibilidad[?(@.sede.id == 5)].estado", contains("DISPONIBLE")));
		assertThat(jdbc.queryForObject("SELECT cancelada_en IS NOT NULL FROM reservas WHERE id = ?", Boolean.class, id))
				.isTrue();

		// Cancelar otra vez.
		mvc.perform(delete("/api/reservas/" + id).header("Authorization", ana.bearer()))
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.codigo").value("RESERVA_NO_ACTIVA"));
	}

	@Test
	void listarOrdenaPorFechaLimiteAscendente() throws Exception {
		Usuario ana = registrar();
		int primera = idDe(reservar(ana, 1, 1));
		int segunda = idDe(reservar(ana, 3, 1));
		int tercera = idDe(reservar(ana, 4, 1));
		// La segunda vence antes que las demás.
		jdbc.update("UPDATE reservas SET fecha_limite = fecha_limite - interval '1 hour' WHERE id = ?", segunda);

		mvc.perform(get("/api/reservas").header("Authorization", ana.bearer()))
				.andExpect(jsonPath("$[*].id", contains(segunda, primera, tercera)));
	}

	@Test
	void cuartaReservaDevuelveLimiteReservasAunqueTambienSeaDuplicada() throws Exception {
		Usuario ana = registrar();
		reservar(ana, 1, 1).andExpect(status().isCreated());
		reservar(ana, 2, 5).andExpect(status().isCreated());
		reservar(ana, 3, 1).andExpect(status().isCreated());

		reservar(ana, 4, 1)
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.codigo").value("LIMITE_RESERVAS"))
				.andExpect(jsonPath("$.mensaje")
						.value("Ya tienes 3 reservas activas. Cancela una para poder reservar otro libro."));
		reservar(ana, 2, 2) // el libro 2 ya está reservado, pero el límite se valida primero
				.andExpect(jsonPath("$.codigo").value("LIMITE_RESERVAS"));
	}

	@Test
	void elMismoLibroEnOtraSedeDevuelveReservaDuplicada() throws Exception {
		Usuario ana = registrar();
		reservar(ana, 2, 5).andExpect(status().isCreated());

		reservar(ana, 2, 2) // Usaquén sí tiene un ejemplar disponible del libro 2
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.codigo").value("RESERVA_DUPLICADA"));
	}

	@Test
	void sedeSinEjemplarReservableDevuelveSinEjemplarDisponible() throws Exception {
		Usuario ana = registrar();

		reservar(ana, 16, 1) // único ejemplar prestado
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.codigo").value("SIN_EJEMPLAR_DISPONIBLE"));
		reservar(ana, 1, 5) // el libro 1 no tiene ejemplares en Teusaquillo
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.codigo").value("SIN_EJEMPLAR_DISPONIBLE"));

		Usuario beto = registrar();
		reservar(beto, 8, 6).andExpect(status().isCreated());
		reservar(ana, 8, 6) // único ejemplar ya reservado por otro usuario
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.codigo").value("SIN_EJEMPLAR_DISPONIBLE"));
	}

	@Test
	void libroOSedeInexistenteDevuelveNoEncontrado() throws Exception {
		Usuario ana = registrar();
		reservar(ana, 999, 1).andExpect(status().isNotFound()).andExpect(jsonPath("$.codigo").value("NO_ENCONTRADO"));
		reservar(ana, 1, 999).andExpect(status().isNotFound()).andExpect(jsonPath("$.codigo").value("NO_ENCONTRADO"));
	}

	@Test
	void cuerpoInvalidoDevuelveValidacion() throws Exception {
		Usuario ana = registrar();
		mvc.perform(post("/api/reservas").header("Authorization", ana.bearer())
						.contentType(MediaType.APPLICATION_JSON).content("{\"libroId\": 2}"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.codigo").value("VALIDACION"))
				.andExpect(jsonPath("$.campos.sedeId").value("es obligatorio"));
	}

	@Test
	void sinTokenDevuelveNoAutenticado() throws Exception {
		mvc.perform(get("/api/reservas")).andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.codigo").value("NO_AUTENTICADO"));
		mvc.perform(post("/api/reservas").contentType(MediaType.APPLICATION_JSON).content("{\"libroId\":2,\"sedeId\":5}"))
				.andExpect(status().isUnauthorized());
		mvc.perform(delete("/api/reservas/1")).andExpect(status().isUnauthorized());
	}

	@Test
	void cadaUsuarioSoloVeYCancelaSusPropiasReservas() throws Exception {
		Usuario ana = registrar();
		Usuario beto = registrar();
		int deAna = idDe(reservar(ana, 2, 5));

		mvc.perform(get("/api/reservas").header("Authorization", beto.bearer()))
				.andExpect(jsonPath("$", hasSize(0)));
		// Misma respuesta que para una reserva inexistente: no se revela que existe.
		mvc.perform(delete("/api/reservas/" + deAna).header("Authorization", beto.bearer()))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.codigo").value("NO_ENCONTRADO"));
		mvc.perform(delete("/api/reservas/999999").header("Authorization", beto.bearer()))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.codigo").value("NO_ENCONTRADO"));
		mvc.perform(get("/api/reservas").header("Authorization", ana.bearer()))
				.andExpect(jsonPath("$[*].id", contains(deAna)));
	}

	// =====================================================================
	// Concurrencia
	// =====================================================================

	/**
	 * Dos reservas simultáneas del mismo ejemplar (libro 8 en la sede 6 tiene uno solo), de dos usuarios
	 * distintos: exactamente una gana y la otra recibe SIN_EJEMPLAR_DISPONIBLE.
	 */
	@Test
	void dosReservasSimultaneasDelMismoEjemplarSoloUnaGana() throws Exception {
		Long ana = registrar().id();
		Long beto = registrar().id();

		List<Resultado> resultados = enParalelo(List.of(
				() -> servicio.reservar(ana, 8L, 6L),
				() -> servicio.reservar(beto, 8L, 6L)));

		assertThat(contar(resultados)).isEqualTo(Map.of("OK", 1L, "SinEjemplarDisponibleException", 1L));
		assertThat(activasDelEjemplar(23)).isEqualTo(1);
	}

	/** Lo mismo con seis usuarios compitiendo por el mismo ejemplar. */
	@Test
	void seisUsuariosPorElMismoEjemplarSoloUnoGana() throws Exception {
		List<Callable<ReservaRespuesta>> tareas = new ArrayList<>();
		for (int i = 0; i < 6; i++) {
			Long usuario = registrar().id();
			tareas.add(() -> servicio.reservar(usuario, 8L, 6L));
		}

		assertThat(contar(enParalelo(tareas))).isEqualTo(Map.of("OK", 1L, "SinEjemplarDisponibleException", 5L));
		assertThat(activasDelEjemplar(23)).isEqualTo(1);
	}

	/**
	 * Fuerza el camino del índice único parcial: la otra transacción inserta la reserva del ejemplar 23 y
	 * aún no confirma, así que la consulta de disponibilidad de Beto todavía lo ve libre. Su INSERT queda
	 * esperando en el índice; cuando la primera confirma, falla con unique_violation y el servicio lo
	 * traduce a SinEjemplarDisponibleException.
	 */
	@Test
	void elIndiceParcialDecideCuandoAmbasTransaccionesVieronElEjemplarLibre() throws Exception {
		Long ana = registrar().id();
		Long beto = registrar().id();
		CountDownLatch insertado = new CountDownLatch(1);
		CountDownLatch confirmar = new CountDownLatch(1);
		ExecutorService hilos = Executors.newFixedThreadPool(2);
		try {
			Future<?> deAna = hilos.submit(() -> tx.executeWithoutResult(estado -> {
				jdbc.update("INSERT INTO reservas (usuario_id, ejemplar_id, estado, creada_en, fecha_limite) "
						+ "VALUES (?, 23, 'ACTIVA', now(), now() + interval '48 hours')", ana);
				insertado.countDown();
				esperar(confirmar);
			}));
			assertThat(insertado.await(10, TimeUnit.SECONDS)).isTrue();

			Future<ReservaRespuesta> deBeto = hilos.submit(() -> servicio.reservar(beto, 8L, 6L));
			esperarInsertBloqueadoEnReservas();
			confirmar.countDown();
			deAna.get(10, TimeUnit.SECONDS);

			assertThat(resultado(deBeto).tipo()).isEqualTo("SinEjemplarDisponibleException");
			assertThat(activasDelEjemplar(23)).isEqualTo(1);
		} finally {
			confirmar.countDown();
			hilos.shutdownNow();
		}
	}

	/** El bloqueo FOR UPDATE del usuario impide que peticiones simultáneas suyas superen el máximo de 3. */
	@Test
	void peticionesSimultaneasDelMismoUsuarioNoSuperanElLimite() throws Exception {
		Long ana = registrar().id();
		long[][] libroSede = { { 1, 1 }, { 2, 2 }, { 3, 1 }, { 4, 1 }, { 5, 2 }, { 7, 1 } };
		List<Callable<ReservaRespuesta>> tareas = new ArrayList<>();
		for (long[] ls : libroSede) {
			tareas.add(() -> servicio.reservar(ana, ls[0], ls[1]));
		}

		assertThat(contar(enParalelo(tareas))).isEqualTo(Map.of("OK", 3L, "LimiteReservasException", 3L));
		assertThat(activasDelUsuario(ana)).isEqualTo(3);
	}

	/** Y que reserven dos veces el mismo libro en sedes distintas al mismo tiempo. */
	@Test
	void peticionesSimultaneasDelMismoUsuarioNoDuplicanUnLibro() throws Exception {
		Long ana = registrar().id();
		// El libro 20 (El principito) está disponible en las sedes 2, 3, 4 y 6.
		List<Callable<ReservaRespuesta>> tareas = List.of(
				() -> servicio.reservar(ana, 20L, 2L),
				() -> servicio.reservar(ana, 20L, 3L),
				() -> servicio.reservar(ana, 20L, 4L),
				() -> servicio.reservar(ana, 20L, 6L));

		assertThat(contar(enParalelo(tareas))).isEqualTo(Map.of("OK", 1L, "ReservaDuplicadaException", 3L));
		assertThat(activasDelUsuario(ana)).isEqualTo(1);
	}

	// =====================================================================
	// Utilidades
	// =====================================================================

	record Usuario(Long id, String token) {
		String bearer() {
			return "Bearer " + token;
		}
	}

	record Resultado(String tipo) {
	}

	private Usuario registrar() throws Exception {
		String email = "reservas-" + UUID.randomUUID() + "@prueba.co";
		String json = mvc.perform(post("/api/auth/registro").contentType(MediaType.APPLICATION_JSON)
						.content("{\"nombre\":\"Prueba\",\"email\":\"" + email + "\",\"password\":\"secreta123\"}"))
				.andExpect(status().isCreated())
				.andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
		return new Usuario(((Number) JsonPath.read(json, "$.usuario.id")).longValue(), JsonPath.read(json, "$.token"));
	}

	private ResultActions reservar(Usuario u, long libroId, long sedeId) throws Exception {
		return mvc.perform(post("/api/reservas").header("Authorization", u.bearer())
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"libroId\":" + libroId + ",\"sedeId\":" + sedeId + "}"));
	}

	private static int idDe(ResultActions r) throws Exception {
		return JsonPath.read(r.andExpect(status().isCreated()).andReturn().getResponse().getContentAsString(), "$.id");
	}

	/** Lanza todas las tareas a la vez (misma barrera de salida) y espera sus resultados. */
	private static List<Resultado> enParalelo(List<Callable<ReservaRespuesta>> tareas) throws InterruptedException {
		ExecutorService hilos = Executors.newFixedThreadPool(tareas.size());
		CountDownLatch salida = new CountDownLatch(1);
		try {
			List<Future<ReservaRespuesta>> futuros = new ArrayList<>();
			for (Callable<ReservaRespuesta> tarea : tareas) {
				futuros.add(hilos.submit(() -> {
					salida.await();
					return tarea.call();
				}));
			}
			salida.countDown();
			List<Resultado> resultados = new ArrayList<>();
			for (Future<ReservaRespuesta> f : futuros) {
				resultados.add(resultado(f));
			}
			return resultados;
		} finally {
			hilos.shutdownNow();
		}
	}

	private static Resultado resultado(Future<ReservaRespuesta> futuro) throws InterruptedException {
		try {
			futuro.get(30, TimeUnit.SECONDS);
			return new Resultado("OK");
		} catch (ExecutionException e) {
			return new Resultado(e.getCause().getClass().getSimpleName());
		} catch (java.util.concurrent.TimeoutException e) {
			return new Resultado("TIMEOUT");
		}
	}

	private static Map<String, Long> contar(List<Resultado> resultados) {
		return resultados.stream().collect(Collectors.groupingBy(Resultado::tipo, Collectors.counting()));
	}

	/** Espera a que un INSERT en reservas esté bloqueado esperando un lock (el del índice único). */
	private void esperarInsertBloqueadoEnReservas() throws InterruptedException {
		for (int i = 0; i < 100; i++) {
			Integer bloqueados = jdbc.queryForObject("""
					SELECT count(*) FROM pg_stat_activity
					 WHERE wait_event_type = 'Lock' AND query ILIKE 'insert into reservas%'
					""", Integer.class);
			if (bloqueados != null && bloqueados > 0) {
				return;
			}
			Thread.sleep(100);
		}
		throw new AssertionError("El INSERT de la segunda reserva nunca quedó esperando en el índice");
	}

	private static void esperar(CountDownLatch latch) {
		try {
			if (!latch.await(30, TimeUnit.SECONDS)) {
				throw new IllegalStateException("tiempo agotado");
			}
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
			throw new IllegalStateException(e);
		}
	}

	private int activasDelEjemplar(long ejemplarId) {
		return jdbc.queryForObject("SELECT count(*) FROM reservas WHERE ejemplar_id = ? AND estado = 'ACTIVA'",
				Integer.class, ejemplarId);
	}

	private int activasDelUsuario(long usuarioId) {
		return jdbc.queryForObject("SELECT count(*) FROM reservas WHERE usuario_id = ? AND estado = 'ACTIVA'",
				Integer.class, usuarioId);
	}

}
