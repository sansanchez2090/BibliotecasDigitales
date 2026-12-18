package co.bibliotecas.catalogo;

import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Copia física de un libro en una sede. {@code estado} conserva el valor del CSV
 * ({@code disponible} o {@code prestado}); que esté reservado se deriva de {@code reservas} (ADR 0001).
 */
@Entity
@Table(name = "ejemplares")
public class Ejemplar {

	public static final String DISPONIBLE = "disponible";
	public static final String PRESTADO = "prestado";

	@Id
	private Long id;

	@Column(name = "libro_id")
	private Long libroId;

	@Column(name = "sede_id")
	private Long sedeId;

	private String estado;

	@Column(name = "fecha_devolucion")
	private LocalDate fechaDevolucion;

	protected Ejemplar() {
	}

	public Long getId() {
		return id;
	}

	public Long getLibroId() {
		return libroId;
	}

	public Long getSedeId() {
		return sedeId;
	}

	public String getEstado() {
		return estado;
	}

	public LocalDate getFechaDevolucion() {
		return fechaDevolucion;
	}

}
