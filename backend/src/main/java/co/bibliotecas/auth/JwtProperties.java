package co.bibliotecas.auth;

import java.nio.charset.StandardCharsets;
import java.time.Duration;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Configuración del JWT ({@code app.jwt.*}).
 *
 * @param secret     clave HS256; en producción llega por la variable de entorno JWT_SECRET
 * @param expiracion vigencia del token (ISO-8601, por ejemplo PT8H)
 */
@ConfigurationProperties("app.jwt")
public record JwtProperties(String secret, Duration expiracion) {

	public JwtProperties {
		if (secret == null || secret.getBytes(StandardCharsets.UTF_8).length < 32) {
			throw new IllegalStateException("app.jwt.secret (JWT_SECRET) debe tener al menos 32 bytes para HS256");
		}
		if (expiracion == null || expiracion.isNegative() || expiracion.isZero()) {
			throw new IllegalStateException("app.jwt.expiracion debe ser una duración positiva");
		}
	}

}
