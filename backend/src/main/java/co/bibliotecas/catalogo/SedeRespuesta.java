package co.bibliotecas.catalogo;

/** Elemento de {@code GET /api/sedes}. */
public record SedeRespuesta(Long id, String nombre, String direccion, String horario, Double latitud,
		Double longitud) {

	static SedeRespuesta de(Sede s) {
		return new SedeRespuesta(s.getId(), s.getNombre(), s.getDireccion(), s.getHorario(), s.getLatitud(),
				s.getLongitud());
	}

}
