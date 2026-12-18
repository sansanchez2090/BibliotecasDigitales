package co.bibliotecas.reservas;

import java.time.Clock;
import java.time.OffsetDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import co.bibliotecas.auth.UsuarioService;
import co.bibliotecas.catalogo.CatalogoService;
import co.bibliotecas.catalogo.EjemplarResumen;
import co.bibliotecas.common.NoEncontradoException;

/**
 * Reglas de reserva (ADR 0001). La concurrencia se resuelve con dos mecanismos de PostgreSQL:
 * <ul>
 * <li>bloqueo de la fila del usuario ({@code SELECT ... FOR UPDATE}): serializa las operaciones de un mismo
 * usuario, así que dos peticiones simultáneas no pueden saltarse el máximo de 3 ni duplicar un libro;</li>
 * <li>índice único parcial {@code ux_reservas_ejemplar_activa}: dos usuarios distintos no pueden tener
 * activo el mismo ejemplar; la segunda inserción falla y se traduce a SIN_EJEMPLAR_DISPONIBLE.</li>
 * </ul>
 */
@Service
public class ReservaService {

	static final int MAXIMO_ACTIVAS = 3;
	static final String INDICE_EJEMPLAR_ACTIVO = "ux_reservas_ejemplar_activa";

	private final ReservaRepository reservas;
	private final UsuarioService usuarios;
	private final CatalogoService catalogo;
	private final Clock reloj;

	ReservaService(ReservaRepository reservas, UsuarioService usuarios, CatalogoService catalogo, Clock reloj) {
		this.reservas = reservas;
		this.usuarios = usuarios;
		this.catalogo = catalogo;
		this.reloj = reloj;
	}

	@Transactional
	public ReservaRespuesta reservar(Long usuarioId, Long libroId, Long sedeId) {
		catalogo.verificarLibroYSede(libroId, sedeId);

		// 1. Bloquear al usuario hasta el final de la transacción. Lo que se lee después ya incluye
		//    cualquier reserva que otra petición del mismo usuario haya confirmado mientras esperábamos.
		usuarios.bloquear(usuarioId);

		// 2. Reglas, en el orden del contrato.
		List<Reserva> activas = reservas.findByUsuarioIdAndEstado(usuarioId, EstadoReserva.ACTIVA);
		if (activas.size() >= MAXIMO_ACTIVAS) {
			throw new LimiteReservasException();
		}
		boolean yaTieneElLibro = catalogo.resumenEjemplares(activas.stream().map(Reserva::getEjemplarId).toList())
				.values().stream()
				.anyMatch(e -> Objects.equals(e.libro().id(), libroId));
		if (yaTieneElLibro) {
			throw new ReservaDuplicadaException();
		}
		Long ejemplarId = catalogo.buscarEjemplarReservable(libroId, sedeId)
				.orElseThrow(SinEjemplarDisponibleException::new);

		// 3. Insertar. Si otro usuario reservó el mismo ejemplar entre la consulta y la inserción,
		//    el índice único parcial lo impide.
		Reserva reserva = new Reserva(usuarioId, ejemplarId, ahora());
		try {
			reserva = reservas.saveAndFlush(reserva);
		} catch (DataIntegrityViolationException e) {
			if (violaIndice(e, INDICE_EJEMPLAR_ACTIVO)) {
				throw new SinEjemplarDisponibleException();
			}
			throw e;
		}
		return ReservaRespuesta.de(reserva, catalogo.resumenEjemplares(List.of(ejemplarId)).get(ejemplarId));
	}

	/** Reservas activas del usuario, por fecha límite ascendente. */
	@Transactional(readOnly = true)
	public List<ReservaRespuesta> listarActivas(Long usuarioId) {
		List<Reserva> activas = reservas.findByUsuarioIdAndEstadoOrderByFechaLimiteAscIdAsc(usuarioId,
				EstadoReserva.ACTIVA);
		Map<Long, EjemplarResumen> ejemplares = catalogo
				.resumenEjemplares(activas.stream().map(Reserva::getEjemplarId).toList());
		return activas.stream().map(r -> ReservaRespuesta.de(r, ejemplares.get(r.getEjemplarId()))).toList();
	}

	/**
	 * Cancela una reserva propia. El ejemplar vuelve a estar disponible porque la disponibilidad se deriva
	 * de las reservas activas. Usa el mismo bloqueo del usuario, para que dos cancelaciones simultáneas
	 * de la misma reserva no respondan ambas 204.
	 */
	@Transactional
	public void cancelar(Long usuarioId, Long reservaId) {
		usuarios.bloquear(usuarioId);
		Reserva reserva = reservas.findByIdAndUsuarioId(reservaId, usuarioId)
				.orElseThrow(() -> new NoEncontradoException("La reserva no existe."));
		if (!reserva.activa()) {
			throw new ReservaNoActivaException();
		}
		reserva.cancelar(ahora());
	}

	/** Segundos exactos, como en el contrato ({@code 2026-12-18T10:30:00-05:00}). */
	private OffsetDateTime ahora() {
		return OffsetDateTime.now(reloj).truncatedTo(ChronoUnit.SECONDS);
	}

	private static boolean violaIndice(Throwable e, String indice) {
		for (Throwable t = e; t != null; t = t.getCause()) {
			if (t instanceof ConstraintViolationException cve && indice.equals(cve.getConstraintName())) {
				return true;
			}
			if (t.getMessage() != null && t.getMessage().contains(indice)) {
				return true;
			}
		}
		return false;
	}

}
