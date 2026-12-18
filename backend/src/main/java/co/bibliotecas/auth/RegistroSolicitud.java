package co.bibliotecas.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import co.bibliotecas.common.MaxBytesUtf8;

public record RegistroSolicitud(
		@NotBlank(message = "es obligatorio")
		@Size(max = 120, message = "debe tener máximo 120 caracteres")
		String nombre,

		@NotBlank(message = "es obligatorio")
		@Email(message = "no es un correo válido")
		@Size(max = 255, message = "debe tener máximo 255 caracteres")
		String email,

		// BCrypt solo usa los primeros 72 bytes: por encima se rechaza en vez de truncar en silencio.
		// El límite es en bytes UTF-8 (una «ñ» o una tilde ocupan 2, un emoji 4), no en caracteres.
		@NotBlank(message = "es obligatoria")
		@Size(min = 8, message = "debe tener al menos 8 caracteres")
		@MaxBytesUtf8(value = 72, message = "es demasiado larga (máximo 72 bytes; las letras con tilde, la ñ y los emojis ocupan más de uno)")
		String password) {
}
