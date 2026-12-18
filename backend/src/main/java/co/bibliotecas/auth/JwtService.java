package co.bibliotecas.auth;

import java.time.Instant;

import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

/** Emite los JWT (HS256). La validación la hace el resource server con el JwtDecoder de SecurityConfig. */
@Service
class JwtService {

	static final String EMISOR = "bibliotecas";

	private final JwtEncoder encoder;
	private final JwtProperties propiedades;

	JwtService(JwtEncoder encoder, JwtProperties propiedades) {
		this.encoder = encoder;
		this.propiedades = propiedades;
	}

	String emitir(Usuario usuario) {
		Instant ahora = Instant.now();
		JwtClaimsSet claims = JwtClaimsSet.builder()
				.issuer(EMISOR)
				.issuedAt(ahora)
				.expiresAt(ahora.plus(propiedades.expiracion()))
				.subject(usuario.getId().toString())
				.claim("nombre", usuario.getNombre())
				.claim("email", usuario.getEmail())
				.build();
		JwsHeader cabecera = JwsHeader.with(MacAlgorithm.HS256).build();
		return encoder.encode(JwtEncoderParameters.from(cabecera, claims)).getTokenValue();
	}

}
