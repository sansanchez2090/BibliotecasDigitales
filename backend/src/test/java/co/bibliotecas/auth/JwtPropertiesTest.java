package co.bibliotecas.auth;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Duration;

import org.junit.jupiter.api.Test;

class JwtPropertiesTest {

	@Test
	void rechazaUnaClaveDeMenosDe32Bytes() {
		assertThatThrownBy(() -> new JwtProperties("a".repeat(31), Duration.ofHours(1)))
				.isInstanceOf(IllegalStateException.class);
	}

	@Test
	void aceptaUnaClaveDe32Bytes() {
		assertThatCode(() -> new JwtProperties("a".repeat(32), Duration.ofHours(1))).doesNotThrowAnyException();
	}

	@Test
	void rechazaUnaExpiracionNoPositiva() {
		assertThatThrownBy(() -> new JwtProperties("a".repeat(32), Duration.ZERO))
				.isInstanceOf(IllegalStateException.class);
	}

}
