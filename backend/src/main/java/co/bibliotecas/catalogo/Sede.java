package co.bibliotecas.catalogo;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "sedes")
public class Sede {

	@Id
	private Long id;
	private String nombre;
	private String direccion;
	private String horario;
	private Double latitud;
	private Double longitud;

	protected Sede() {
	}

	public Long getId() {
		return id;
	}

	public String getNombre() {
		return nombre;
	}

	public String getDireccion() {
		return direccion;
	}

	public String getHorario() {
		return horario;
	}

	public Double getLatitud() {
		return latitud;
	}

	public Double getLongitud() {
		return longitud;
	}

}
