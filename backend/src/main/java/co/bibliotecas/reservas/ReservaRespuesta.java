package co.bibliotecas.reservas;

import java.time.OffsetDateTime;

import co.bibliotecas.catalogo.EjemplarResumen;
import co.bibliotecas.catalogo.LibroBreveRespuesta;
import co.bibliotecas.catalogo.SedeResumenRespuesta;

/** Respuesta de {@code POST /api/reservas} y elemento de {@code GET /api/reservas}. */
public record ReservaRespuesta(Long id, LibroBreveRespuesta libro, SedeResumenRespuesta sede, EstadoReserva estado,
		OffsetDateTime creadaEn, OffsetDateTime fechaLimite) {

	static ReservaRespuesta de(Reserva reserva, EjemplarResumen ejemplar) {
		return new ReservaRespuesta(reserva.getId(), ejemplar.libro(), ejemplar.sede(), reserva.getEstado(),
				reserva.getCreadaEn(), reserva.getFechaLimite());
	}

}
