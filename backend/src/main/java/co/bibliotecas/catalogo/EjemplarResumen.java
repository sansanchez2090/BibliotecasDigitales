package co.bibliotecas.catalogo;

/** Qué libro es un ejemplar y en qué sede está; lo usa el módulo de reservas. */
public record EjemplarResumen(Long ejemplarId, LibroBreveRespuesta libro, SedeResumenRespuesta sede) {
}
