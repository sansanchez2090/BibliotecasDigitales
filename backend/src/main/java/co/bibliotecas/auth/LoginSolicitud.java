package co.bibliotecas.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record LoginSolicitud(
		@NotBlank(message = "es obligatorio")
		@Email(message = "no es un correo válido")
		String email,

		@NotBlank(message = "es obligatoria")
		String password) {
}
