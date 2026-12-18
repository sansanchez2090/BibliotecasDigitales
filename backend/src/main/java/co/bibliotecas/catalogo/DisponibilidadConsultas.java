package co.bibliotecas.catalogo;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

/**
 * Consultas de lectura que cruzan el catálogo con las reservas activas. Van en SQL porque la
 * disponibilidad es un dato derivado (ADR 0001): un ejemplar es reservable si está
 * {@code disponible} y no tiene una reserva {@code ACTIVA}.
 */
@Repository
class DisponibilidadConsultas {

	/** Sedes distintas con al menos un ejemplar reservable del libro {@code l}. */
	private static final String SEDES_DISPONIBLES = """
			(SELECT count(DISTINCT e.sede_id)
			   FROM ejemplares e
			  WHERE e.libro_id = l.id
			    AND e.estado = 'disponible'
			    AND NOT EXISTS (SELECT 1 FROM reservas r WHERE r.ejemplar_id = e.id AND r.estado = 'ACTIVA'))
			""";

	private static final String LISTADO = "SELECT l.id, l.titulo, l.autor, l.genero, l.anio, "
			+ SEDES_DISPONIBLES + " AS sedes_disponibles FROM libros l ";

	private static final String ORDEN = " ORDER BY lower(unaccent(l.titulo)), l.id";

	private final JdbcClient jdbc;

	DisponibilidadConsultas(JdbcClient jdbc) {
		this.jdbc = jdbc;
	}

	List<LibroResumenRespuesta> listar() {
		return jdbc.sql(LISTADO + ORDEN).query(LibroResumenRespuesta.class).list();
	}

	/**
	 * Busca por título o autor sin distinguir mayúsculas ni tildes.
	 *
	 * @param texto texto libre; los comodines de LIKE ({@code %}, {@code _}) se tratan como literales
	 */
	List<LibroResumenRespuesta> buscar(String texto) {
		String patron = "%" + escaparLike(texto) + "%";
		return jdbc.sql(LISTADO + """
				WHERE lower(unaccent(l.titulo)) LIKE lower(unaccent(:patron)) ESCAPE '\\'
				   OR lower(unaccent(l.autor))  LIKE lower(unaccent(:patron)) ESCAPE '\\'
				""" + ORDEN)
				.param("patron", patron)
				.query(LibroResumenRespuesta.class)
				.list();
	}

	/** Ejemplares del libro con su sede y si tienen una reserva activa, ordenados por nombre de sede. */
	List<EjemplarConSede> ejemplaresDeLibro(Long libroId) {
		return jdbc.sql("""
				SELECT s.id AS sede_id, s.nombre, s.direccion, s.horario,
				       e.estado, e.fecha_devolucion,
				       EXISTS (SELECT 1 FROM reservas r WHERE r.ejemplar_id = e.id AND r.estado = 'ACTIVA') AS reservado
				  FROM ejemplares e
				  JOIN sedes s ON s.id = e.sede_id
				 WHERE e.libro_id = :libroId
				 ORDER BY s.nombre, s.id, e.id
				""")
				.param("libroId", libroId)
				.query((rs, i) -> new EjemplarConSede(
						new SedeResumenRespuesta(rs.getLong("sede_id"), rs.getString("nombre"),
								rs.getString("direccion"), rs.getString("horario")),
						new DisponibilidadSede.EjemplarEstado(rs.getString("estado"),
								rs.getObject("fecha_devolucion", LocalDate.class), rs.getBoolean("reservado"))))
				.list();
	}

	/** Un ejemplar reservable del libro en la sede (el de menor id), si hay alguno. */
	Optional<Long> ejemplarReservable(Long libroId, Long sedeId) {
		return jdbc.sql("""
				SELECT e.id
				  FROM ejemplares e
				 WHERE e.libro_id = :libroId
				   AND e.sede_id = :sedeId
				   AND e.estado = 'disponible'
				   AND NOT EXISTS (SELECT 1 FROM reservas r WHERE r.ejemplar_id = e.id AND r.estado = 'ACTIVA')
				 ORDER BY e.id
				 LIMIT 1
				""")
				.param("libroId", libroId)
				.param("sedeId", sedeId)
				.query(Long.class)
				.optional();
	}

	List<EjemplarResumen> resumenEjemplares(Collection<Long> ejemplarIds) {
		return jdbc.sql("""
				SELECT e.id AS ejemplar_id, l.id AS libro_id, l.titulo, l.autor,
				       s.id AS sede_id, s.nombre, s.direccion, s.horario
				  FROM ejemplares e
				  JOIN libros l ON l.id = e.libro_id
				  JOIN sedes s ON s.id = e.sede_id
				 WHERE e.id IN (:ids)
				""")
				.param("ids", ejemplarIds)
				.query((rs, i) -> new EjemplarResumen(rs.getLong("ejemplar_id"),
						new LibroBreveRespuesta(rs.getLong("libro_id"), rs.getString("titulo"), rs.getString("autor")),
						new SedeResumenRespuesta(rs.getLong("sede_id"), rs.getString("nombre"),
								rs.getString("direccion"), rs.getString("horario"))))
				.list();
	}

	static String escaparLike(String texto) {
		return texto.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
	}

	record EjemplarConSede(SedeResumenRespuesta sede, DisponibilidadSede.EjemplarEstado ejemplar) {
	}

}
