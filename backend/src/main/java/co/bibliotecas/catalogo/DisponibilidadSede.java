package co.bibliotecas.catalogo;

import java.time.LocalDate;
import java.util.Collection;
import java.util.Comparator;
import java.util.Objects;

/** Regla del estado de un libro en una sede (docs/api.md, «GET /api/libros/{id}»). Sin dependencias: se prueba aislada. */
final class DisponibilidadSede {

	enum Estado {
		DISPONIBLE, PRESTADO, RESERVADO
	}

	record EjemplarEstado(String estado, LocalDate fechaDevolucion, boolean reservado) {

		boolean reservable() {
			return Ejemplar.DISPONIBLE.equals(estado) && !reservado;
		}

		boolean prestado() {
			return Ejemplar.PRESTADO.equals(estado);
		}

	}

	record Resultado(Estado estado, LocalDate fechaDevolucion) {
	}

	private DisponibilidadSede() {
	}

	/**
	 * 1. DISPONIBLE si algún ejemplar está disponible y sin reserva activa.
	 * 2. Si no, PRESTADO si alguno está prestado, con la fecha de devolución más próxima.
	 * 3. Si no, RESERVADO (todos tienen una reserva activa).
	 */
	static Resultado calcular(Collection<EjemplarEstado> ejemplares) {
		if (ejemplares.isEmpty()) {
			throw new IllegalArgumentException("Una sede sin ejemplares del libro no tiene estado");
		}
		if (ejemplares.stream().anyMatch(EjemplarEstado::reservable)) {
			return new Resultado(Estado.DISPONIBLE, null);
		}
		if (ejemplares.stream().anyMatch(EjemplarEstado::prestado)) {
			LocalDate masProxima = ejemplares.stream()
					.filter(EjemplarEstado::prestado)
					.map(EjemplarEstado::fechaDevolucion)
					.filter(Objects::nonNull)
					.min(Comparator.naturalOrder())
					.orElse(null);
			return new Resultado(Estado.PRESTADO, masProxima);
		}
		return new Resultado(Estado.RESERVADO, null);
	}

}
