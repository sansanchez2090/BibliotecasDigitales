package co.bibliotecas.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegistroSolicitud(
		@NotBlank(message = "es obligatorio")
		@Size(max = 120, message = "debe tener máximo 120 caracteres")
		String nombre,

		@NotBlank(message = "es obligatorio")
		@Email(message = "no es un correo válido")
		@Size(max = 255, message = "debe tener máximo 255 caracteres")
		String email,

		// BCrypt solo usa los primeros 72 bytes; por encima se rechaza en vez de truncar en silencio.
		@NotBlank(message = "es obligatoria")
		@Size(min = 8, max = 72, message = "debe tener entre 8 y 72 caracteres")
		String password) {
}
