package co.bibliotecas.reservas;

import java.util.List;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Reservas del usuario autenticado (el id sale del {@code sub} del JWT, nunca del cuerpo). */
@RestController
@RequestMapping("/api/reservas")
class ReservaController {

	private final ReservaService reservas;

	ReservaController(ReservaService reservas) {
		this.reservas = reservas;
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	ReservaRespuesta reservar(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody ReservaSolicitud solicitud) {
		return reservas.reservar(usuarioId(jwt), solicitud.libroId(), solicitud.sedeId());
	}

	@GetMapping
	List<ReservaRespuesta> listar(@AuthenticationPrincipal Jwt jwt) {
		return reservas.listarActivas(usuarioId(jwt));
	}

	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	void cancelar(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id) {
		reservas.cancelar(usuarioId(jwt), id);
	}

	private static Long usuarioId(Jwt jwt) {
		return Long.valueOf(jwt.getSubject());
	}

}
