package co.bibliotecas.catalogo;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Catálogo de solo lectura: se carga desde los CSV (migración V2). */
@Entity
@Table(name = "libros")
public class Libro {

	@Id
	private Long id;
	private String titulo;
	private String autor;
	private String genero;
	private Integer anio;
	private Integer paginas;
	private String sinopsis;

	protected Libro() {
	}

	public Long getId() {
		return id;
	}

	public String getTitulo() {
		return titulo;
	}

	public String getAutor() {
		return autor;
	}

	public String getGenero() {
		return genero;
	}

	public Integer getAnio() {
		return anio;
	}

	public Integer getPaginas() {
		return paginas;
	}

	public String getSinopsis() {
		return sinopsis;
	}

}
