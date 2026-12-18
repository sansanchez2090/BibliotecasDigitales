package co.bibliotecas.auth;

import java.util.Locale;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

	private final UsuarioRepository usuarios;
	private final PasswordEncoder passwordEncoder;
	private final JwtService jwtService;
	/** Hash con el que se compara cuando el email no existe, para que ambos casos tarden lo mismo. */
	private final String hashSenuelo;

	AuthService(UsuarioRepository usuarios, PasswordEncoder passwordEncoder, JwtService jwtService) {
		this.usuarios = usuarios;
		this.passwordEncoder = passwordEncoder;
		this.jwtService = jwtService;
		this.hashSenuelo = passwordEncoder.encode("contraseña-señuelo-para-tiempo-constante");
	}

	@Transactional
	public SesionRespuesta registrar(RegistroSolicitud solicitud) {
		String email = normalizarEmail(solicitud.email());
		if (usuarios.existsByEmail(email)) {
			throw new EmailEnUsoException();
		}
		Usuario usuario = new Usuario(solicitud.nombre().trim(), email, passwordEncoder.encode(solicitud.password()));
		try {
			usuario = usuarios.saveAndFlush(usuario);
		} catch (DataIntegrityViolationException e) {
			// Dos registros simultáneos con el mismo email: el índice único ux_usuarios_email decide.
			throw new EmailEnUsoException();
		}
		return sesionPara(usuario);
	}

	@Transactional(readOnly = true)
	public SesionRespuesta login(LoginSolicitud solicitud) {
		Usuario usuario = usuarios.findByEmail(normalizarEmail(solicitud.email())).orElse(null);
		String hash = usuario != null ? usuario.getPasswordHash() : hashSenuelo;
		boolean coincide = passwordEncoder.matches(solicitud.password(), hash);
		if (usuario == null || !coincide) {
			throw new CredencialesInvalidasException();
		}
		return sesionPara(usuario);
	}

	private SesionRespuesta sesionPara(Usuario usuario) {
		return new SesionRespuesta(jwtService.emitir(usuario), UsuarioRespuesta.de(usuario));
	}

	static String normalizarEmail(String email) {
		return email.trim().toLowerCase(Locale.ROOT);
	}

}
