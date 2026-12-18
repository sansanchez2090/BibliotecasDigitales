package co.bibliotecas.catalogo;

import java.time.LocalDate;
import java.util.List;

/** Respuesta de {@code GET /api/libros/{id}}. */
public record LibroDetalleRespuesta(Long id, String titulo, String autor, String genero, Integer anio,
		Integer paginas, String sinopsis, List<Disponibilidad> disponibilidad) {

	/** {@code fechaDevolucion} se serializa como {@code null} cuando no aplica, como en el contrato. */
	public record Disponibilidad(SedeResumenRespuesta sede, DisponibilidadSede.Estado estado,
			LocalDate fechaDevolucion) {
	}

}
