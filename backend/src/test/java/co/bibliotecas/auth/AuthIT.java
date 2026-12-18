package co.bibliotecas.auth;

import static org.hamcrest.Matchers.emptyOrNullString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.UUID;

import javax.crypto.spec.SecretKeySpec;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.test.web.servlet.MockMvc;

import com.jayway.jsonpath.JsonPath;
import com.nimbusds.jose.jwk.source.ImmutableSecret;

import co.bibliotecas.TestcontainersConfiguration;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class AuthIT {

	@Autowired
	MockMvc mvc;

	@Autowired
	JwtEncoder jwtEncoder;

	@Test
	void registroDevuelve201ConTokenYUsuario() throws Exception {
		String email = emailUnico();

		mvc.perform(post("/api/auth/registro").contentType(MediaType.APPLICATION_JSON)
						.content(registro("Ana Pérez", email.toUpperCase(), "secreta123")))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.token", not(emptyOrNullString())))
				.andExpect(jsonPath("$.usuario.id").isNumber())
				.andExpect(jsonPath("$.usuario.nombre").value("Ana Pérez"))
				.andExpect(jsonPath("$.usuario.email").value(email))
				.andExpect(jsonPath("$.usuario.password").doesNotExist())
				.andExpect(jsonPath("$.usuario.passwordHash").doesNotExist());
	}

	@Test
	void registroConEmailRepetidoDevuelveEmailEnUso() throws Exception {
		String email = emailUnico();
		registrar(email);

		mvc.perform(post("/api/auth/registro").contentType(MediaType.APPLICATION_JSON)
						.content(registro("Otra Ana", email.toUpperCase(), "secreta123")))
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.codigo").value("EMAIL_EN_USO"))
				.andExpect(jsonPath("$.mensaje", not(emptyOrNullString())))
				.andExpect(jsonPath("$.campos").doesNotExist());
	}

	@Test
	void registroInvalidoDevuelveValidacionConCampos() throws Exception {
		mvc.perform(post("/api/auth/registro").contentType(MediaType.APPLICATION_JSON)
						.content(registro("", "no-es-correo", "corta")))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.codigo").value("VALIDACION"))
				.andExpect(jsonPath("$.campos.nombre").exists())
				.andExpect(jsonPath("$.campos.email").value("no es un correo válido"))
				.andExpect(jsonPath("$.campos.password").exists());
	}

	@Test
	void passwordDeMasDe72BytesSeRechazaAunqueTengaMenosDe72Caracteres() throws Exception {
		mvc.perform(post("/api/auth/registro").contentType(MediaType.APPLICATION_JSON)
						.content(registro("Ana", emailUnico(), "ñ".repeat(37)))) // 37 caracteres, 74 bytes
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.codigo").value("VALIDACION"))
				.andExpect(jsonPath("$.campos.password").exists());
	}

	@Test
	void passwordDeExactamente72BytesFuncionaEnRegistroYLogin() throws Exception {
		String email = emailUnico();
		String password = "ñ".repeat(36); // 72 bytes

		mvc.perform(post("/api/auth/registro").contentType(MediaType.APPLICATION_JSON)
						.content(registro("Ana", email, password)))
				.andExpect(status().isCreated());
		mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
						.content(login(email, password)))
				.andExpect(status().isOk());
		// Cambiar solo el último carácter ya cuenta (está dentro de los 72 bytes que BCrypt procesa).
		mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
						.content(login(email, "ñ".repeat(35) + "n")))
				.andExpect(status().isUnauthorized());
	}

	@Test
	void cuerpoMalFormadoDevuelveValidacion() throws Exception {
		mvc.perform(post("/api/auth/registro").contentType(MediaType.APPLICATION_JSON).content("{nombre:"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.codigo").value("VALIDACION"));
	}

	@Test
	void loginCorrectoDevuelve200YElMismoCuerpoQueElRegistro() throws Exception {
		String email = emailUnico();
		registrar(email);

		mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
						.content(login(email, "secreta123")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.token", not(emptyOrNullString())))
				.andExpect(jsonPath("$.usuario.email").value(email));
	}

	@Test
	void loginConPasswordIncorrectaOEmailInexistenteDevuelveCredencialesInvalidas() throws Exception {
		String email = emailUnico();
		registrar(email);

		mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
						.content(login(email, "otra-clave")))
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.codigo").value("CREDENCIALES_INVALIDAS"));

		mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
						.content(login(emailUnico(), "secreta123")))
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.codigo").value("CREDENCIALES_INVALIDAS"));
	}

	@Test
	void meConTokenDevuelveElUsuario() throws Exception {
		String email = emailUnico();
		String token = JsonPath.read(registrar(email), "$.token");

		mvc.perform(get("/api/auth/me").header("Authorization", "Bearer " + token))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.email").value(email))
				.andExpect(jsonPath("$.nombre").value("Ana Pérez"))
				.andExpect(jsonPath("$.id").isNumber());
	}

	@Test
	void meSinTokenDevuelveNoAutenticado() throws Exception {
		mvc.perform(get("/api/auth/me"))
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.codigo").value("NO_AUTENTICADO"));
	}

	@Test
	void meConTokenInvalidoDevuelveNoAutenticado() throws Exception {
		mvc.perform(get("/api/auth/me").header("Authorization", "Bearer no.es.un-token"))
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.codigo").value("NO_AUTENTICADO"));
	}

	@Test
	void meConTokenExpiradoDevuelveNoAutenticado() throws Exception {
		Instant hace2h = Instant.now().minusSeconds(7200);
		String token = firmar(jwtEncoder, JwtClaimsSet.builder().issuer(JwtService.EMISOR).subject("1")
				.issuedAt(hace2h).expiresAt(hace2h.plusSeconds(60)).build());

		mvc.perform(get("/api/auth/me").header("Authorization", "Bearer " + token))
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.codigo").value("NO_AUTENTICADO"));
	}

	@Test
	void meConTokenFirmadoConOtraClaveDevuelveNoAutenticado() throws Exception {
		JwtEncoder otraClave = new NimbusJwtEncoder(new ImmutableSecret<>(new SecretKeySpec(
				"otra-clave-de-al-menos-32-bytes-para-hs256!!".getBytes(StandardCharsets.UTF_8), "HmacSHA256")));
		String token = firmar(otraClave, JwtClaimsSet.builder().issuer(JwtService.EMISOR).subject("1")
				.issuedAt(Instant.now()).expiresAt(Instant.now().plusSeconds(600)).build());

		mvc.perform(get("/api/auth/me").header("Authorization", "Bearer " + token))
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.codigo").value("NO_AUTENTICADO"));
	}

	private String registrar(String email) throws Exception {
		return mvc.perform(post("/api/auth/registro").contentType(MediaType.APPLICATION_JSON)
						.content(registro("Ana Pérez", email, "secreta123")))
				.andExpect(status().isCreated())
				.andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
	}

	private static String firmar(JwtEncoder encoder, JwtClaimsSet claims) {
		return encoder.encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), claims))
				.getTokenValue();
	}

	private static String emailUnico() {
		return "ana-" + UUID.randomUUID() + "@correo.com";
	}

	private static String registro(String nombre, String email, String password) {
		return """
				{"nombre": "%s", "email": "%s", "password": "%s"}""".formatted(nombre, email, password);
	}

	private static String login(String email, String password) {
		return """
				{"email": "%s", "password": "%s"}""".formatted(email, password);
	}

}
