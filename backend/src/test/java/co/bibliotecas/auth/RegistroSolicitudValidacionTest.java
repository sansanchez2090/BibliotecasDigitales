package co.bibliotecas.auth;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.charset.StandardCharsets;
import java.util.Set;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import jakarta.validation.ValidatorFactory;

/** Límite de la contraseña: mínimo 8 caracteres y máximo 72 bytes en UTF-8. */
class RegistroSolicitudValidacionTest {

	static ValidatorFactory fabrica;
	static Validator validator;

	@BeforeAll
	static void crear() {
		fabrica = Validation.buildDefaultValidatorFactory();
		validator = fabrica.getValidator();
	}

	@AfterAll
	static void cerrar() {
		fabrica.close();
	}

	@Test
	void aceptaExactamente72BytesAscii() {
		assertThat(erroresDePassword("a".repeat(72))).isEmpty();
	}

	@Test
	void rechaza73BytesAscii() {
		assertThat(erroresDePassword("a".repeat(73))).hasSize(1);
	}

	@Test
	void cuentaBytesNoCaracteresConLetrasDeDosBytes() {
		String treintaYSeisEnies = "ñ".repeat(36);
		String treintaYSieteEnies = "ñ".repeat(37);
		assertThat(treintaYSeisEnies.getBytes(StandardCharsets.UTF_8)).hasSize(72);
		assertThat(treintaYSieteEnies).hasSize(37); // muy por debajo de 72 caracteres...

		assertThat(erroresDePassword(treintaYSeisEnies)).isEmpty();
		assertThat(erroresDePassword(treintaYSieteEnies)).hasSize(1); // ...pero son 74 bytes
	}

	@Test
	void cuentaBytesConEmojisDeCuatroBytes() {
		String emoji = "\uD83D\uDCDA"; // 📚: 2 chars en Java, 4 bytes en UTF-8
		assertThat(erroresDePassword(emoji.repeat(18))).isEmpty(); // 72 bytes
		assertThat(erroresDePassword(emoji.repeat(19))).hasSize(1); // 76 bytes
	}

	@Test
	void elMinimoSigueSiendo8Caracteres() {
		assertThat(erroresDePassword("ñññññññ")).hasSize(1); // 7 caracteres aunque sean 14 bytes
		assertThat(erroresDePassword("ññññññññ")).isEmpty();
	}

	private Set<ConstraintViolation<RegistroSolicitud>> erroresDePassword(String password) {
		return validator.validateProperty(new RegistroSolicitud("Ana", "ana@correo.com", password), "password");
	}

}
