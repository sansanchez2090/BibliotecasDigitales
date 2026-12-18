package co.bibliotecas.auth;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
class AuthController {

	private final AuthService authService;
	private final UsuarioService usuarioService;

	AuthController(AuthService authService, UsuarioService usuarioService) {
		this.authService = authService;
		this.usuarioService = usuarioService;
	}

	@PostMapping("/registro")
	@ResponseStatus(HttpStatus.CREATED)
	SesionRespuesta registrar(@Valid @RequestBody RegistroSolicitud solicitud) {
		return authService.registrar(solicitud);
	}

	@PostMapping("/login")
	SesionRespuesta login(@Valid @RequestBody LoginSolicitud solicitud) {
		return authService.login(solicitud);
	}

	@GetMapping("/me")
	UsuarioRespuesta me(@AuthenticationPrincipal Jwt jwt) {
		return usuarioService.buscar(Long.valueOf(jwt.getSubject()));
	}

}
