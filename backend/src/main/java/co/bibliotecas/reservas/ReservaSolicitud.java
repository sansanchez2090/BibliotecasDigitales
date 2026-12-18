package co.bibliotecas.reservas;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record ReservaSolicitud(
		@NotNull(message = "es obligatorio") @Positive(message = "no es válido") Long libroId,
		@NotNull(message = "es obligatorio") @Positive(message = "no es válido") Long sedeId) {
}
