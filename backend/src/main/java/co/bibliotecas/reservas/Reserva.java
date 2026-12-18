package co.bibliotecas.reservas;

import java.time.OffsetDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Reserva de un ejemplar por un usuario. Guarda los ids de usuario y ejemplar (no relaciones JPA)
 * para no acoplar este módulo a las entidades de auth y catálogo.
 */
@Entity
@Table(name = "reservas")
public class Reserva {

	/** Plazo para recoger el libro (ADR 0001). Se guarda calculado en {@code fecha_limite}. */
	static final int HORAS_PARA_RECOGER = 48;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "usuario_id", nullable = false, updatable = false)
	private Long usuarioId;

	@Column(name = "ejemplar_id", nullable = false, updatable = false)
	private Long ejemplarId;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private EstadoReserva estado;

	@Column(name = "creada_en", nullable = false, updatable = false)
	private OffsetDateTime creadaEn;

	@Column(name = "fecha_limite", nullable = false, updatable = false)
	private OffsetDateTime fechaLimite;

	@Column(name = "cancelada_en")
	private OffsetDateTime canceladaEn;

	protected Reserva() {
	}

	Reserva(Long usuarioId, Long ejemplarId, OffsetDateTime creadaEn) {
		this.usuarioId = usuarioId;
		this.ejemplarId = ejemplarId;
		this.estado = EstadoReserva.ACTIVA;
		this.creadaEn = creadaEn;
		this.fechaLimite = creadaEn.plusHours(HORAS_PARA_RECOGER);
	}

	boolean activa() {
		return estado == EstadoReserva.ACTIVA;
	}

	void cancelar(OffsetDateTime ahora) {
		this.estado = EstadoReserva.CANCELADA;
		this.canceladaEn = ahora;
	}

	public Long getId() {
		return id;
	}

	public Long getUsuarioId() {
		return usuarioId;
	}

	public Long getEjemplarId() {
		return ejemplarId;
	}

	public EstadoReserva getEstado() {
		return estado;
	}

	public OffsetDateTime getCreadaEn() {
		return creadaEn;
	}

	public OffsetDateTime getFechaLimite() {
		return fechaLimite;
	}

	public OffsetDateTime getCanceladaEn() {
		return canceladaEn;
	}

}
