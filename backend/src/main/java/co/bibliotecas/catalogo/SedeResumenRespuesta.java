package co.bibliotecas.catalogo;

/** Sede tal como aparece dentro del detalle de un libro y de una reserva (sin coordenadas). */
public record SedeResumenRespuesta(Long id, String nombre, String direccion, String horario) {
}
