package co.bibliotecas.catalogo;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import co.bibliotecas.common.NoEncontradoException;

/** Punto de entrada del módulo catálogo (también para otros módulos). */
@Service
@Transactional(readOnly = true)
public class CatalogoService {

	private final LibroRepository libros;
	private final SedeRepository sedes;
	private final DisponibilidadConsultas disponibilidad;

	CatalogoService(LibroRepository libros, SedeRepository sedes, DisponibilidadConsultas disponibilidad) {
		this.libros = libros;
		this.sedes = sedes;
		this.disponibilidad = disponibilidad;
	}

	/** Sin texto (o en blanco) devuelve todo el catálogo; con texto filtra por título o autor. */
	public List<LibroResumenRespuesta> buscarLibros(String texto) {
		if (texto == null || texto.isBlank()) {
			return disponibilidad.listar();
		}
		return disponibilidad.buscar(texto.trim());
	}

	public LibroDetalleRespuesta detalleLibro(Long id) {
		Libro libro = libros.findById(id).orElseThrow(() -> new NoEncontradoException("El libro no existe."));

		// Agrupa por sede conservando el orden por nombre que trae la consulta.
		Map<SedeResumenRespuesta, List<DisponibilidadSede.EjemplarEstado>> porSede = new LinkedHashMap<>();
		for (DisponibilidadConsultas.EjemplarConSede fila : disponibilidad.ejemplaresDeLibro(id)) {
			porSede.computeIfAbsent(fila.sede(), s -> new ArrayList<>()).add(fila.ejemplar());
		}

		List<LibroDetalleRespuesta.Disponibilidad> porSedeCalculada = porSede.entrySet().stream()
				.map(e -> {
					DisponibilidadSede.Resultado r = DisponibilidadSede.calcular(e.getValue());
					return new LibroDetalleRespuesta.Disponibilidad(e.getKey(), r.estado(), r.fechaDevolucion());
				})
				.toList();

		return new LibroDetalleRespuesta(libro.getId(), libro.getTitulo(), libro.getAutor(), libro.getGenero(),
				libro.getAnio(), libro.getPaginas(), libro.getSinopsis(), porSedeCalculada);
	}

	// ---------- API para el módulo de reservas ----------

	/** Lanza {@link NoEncontradoException} si el libro o la sede no existen. */
	public void verificarLibroYSede(Long libroId, Long sedeId) {
		if (!libros.existsById(libroId)) {
			throw new NoEncontradoException("El libro no existe.");
		}
		if (!sedes.existsById(sedeId)) {
			throw new NoEncontradoException("La sede no existe.");
		}
	}

	/** Un ejemplar del libro en la sede que esté disponible y sin reserva activa. */
	public Optional<Long> buscarEjemplarReservable(Long libroId, Long sedeId) {
		return disponibilidad.ejemplarReservable(libroId, sedeId);
	}

	/** Libro y sede de cada ejemplar, indexados por id de ejemplar. */
	public Map<Long, EjemplarResumen> resumenEjemplares(Collection<Long> ejemplarIds) {
		if (ejemplarIds.isEmpty()) {
			return Map.of();
		}
		return disponibilidad.resumenEjemplares(ejemplarIds).stream()
				.collect(Collectors.toMap(EjemplarResumen::ejemplarId, Function.identity()));
	}

	public List<SedeRespuesta> listarSedes() {
		return sedes.findAllByOrderByNombreAscIdAsc().stream().map(SedeRespuesta::de).toList();
	}

}
