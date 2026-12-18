package co.bibliotecas.catalogo;

/** Elemento de {@code GET /api/libros}. */
public record LibroResumenRespuesta(Long id, String titulo, String autor, String genero, Integer anio,
		int sedesDisponibles) {
}
