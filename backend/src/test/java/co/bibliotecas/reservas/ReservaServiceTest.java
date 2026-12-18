package co.bibliotecas.reservas;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.sql.SQLException;
import java.time.Clock;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.util.ReflectionTestUtils;

import co.bibliotecas.auth.UsuarioService;
import co.bibliotecas.catalogo.CatalogoService;
import co.bibliotecas.catalogo.EjemplarResumen;
import co.bibliotecas.catalogo.LibroBreveRespuesta;
import co.bibliotecas.catalogo.SedeResumenRespuesta;
import co.bibliotecas.common.NoEncontradoException;

@ExtendWith(MockitoExtension.class)
class ReservaServiceTest {

	static final Long ANA = 1L;
	static final Long LIBRO = 2L;
	static final Long SEDE = 5L;
	static final Long EJEMPLAR = 8L;
	/** 2026-12-18 10:30:00.123 en Bogotá (15:30 UTC). */
	static final Clock RELOJ = Clock.fixed(Instant.parse("2026-12-18T15:30:00.123Z"), ZoneId.of("America/Bogota"));

	@Mock
	ReservaRepository reservas;
	@Mock
	UsuarioService usuarios;
	@Mock
	CatalogoService catalogo;

	ReservaService servicio;

	@BeforeEach
	void setUp() {
		servicio = new ReservaService(reservas, usuarios, catalogo, RELOJ);
	}

	// ---------- reservar ----------

	@Test
	void reservaActivaConFechaLimite48HorasDespuesEnHoraDeBogota() {
		sinReservasActivas();
		when(catalogo.buscarEjemplarReservable(LIBRO, SEDE)).thenReturn(Optional.of(EJEMPLAR));
		when(reservas.saveAndFlush(any(Reserva.class))).thenAnswer(inv -> conId(inv.getArgument(0), 10L));
		when(catalogo.resumenEjemplares(List.of(EJEMPLAR))).thenReturn(Map.of(EJEMPLAR, resumen(EJEMPLAR, LIBRO)));

		ReservaRespuesta r = servicio.reservar(ANA, LIBRO, SEDE);

		assertThat(r.id()).isEqualTo(10L);
		assertThat(r.estado()).isEqualTo(EstadoReserva.ACTIVA);
		assertThat(r.libro().id()).isEqualTo(LIBRO);
		assertThat(r.sede().id()).isEqualTo(SEDE);
		assertThat(r.creadaEn()).isEqualTo(OffsetDateTime.parse("2026-12-18T10:30:00-05:00"));
		assertThat(r.fechaLimite()).isEqualTo(OffsetDateTime.parse("2026-12-20T10:30:00-05:00"));
	}

	@Test
	void bloqueaAlUsuarioAntesDeContarSusReservas() {
		sinReservasActivas();
		when(catalogo.buscarEjemplarReservable(LIBRO, SEDE)).thenReturn(Optional.of(EJEMPLAR));
		when(reservas.saveAndFlush(any(Reserva.class))).thenAnswer(inv -> conId(inv.getArgument(0), 10L));
		when(catalogo.resumenEjemplares(List.of(EJEMPLAR))).thenReturn(Map.of(EJEMPLAR, resumen(EJEMPLAR, LIBRO)));

		servicio.reservar(ANA, LIBRO, SEDE);

		InOrder orden = inOrder(catalogo, usuarios, reservas);
		orden.verify(catalogo).verificarLibroYSede(LIBRO, SEDE);
		orden.verify(usuarios).bloquear(ANA);
		orden.verify(reservas).findByUsuarioIdAndEstado(ANA, EstadoReserva.ACTIVA);
		orden.verify(reservas).saveAndFlush(any());
	}

	@Test
	void conTresActivasLanzaLimiteAunqueTambienFueraDuplicadaYSinEjemplar() {
		// Las tres activas incluyen el mismo libro: aun así gana LIMITE_RESERVAS (orden del contrato).
		when(reservas.findByUsuarioIdAndEstado(ANA, EstadoReserva.ACTIVA))
				.thenReturn(List.of(activa(EJEMPLAR), activa(20L), activa(30L)));

		assertThatThrownBy(() -> servicio.reservar(ANA, LIBRO, SEDE)).isInstanceOf(LimiteReservasException.class);
		verify(catalogo, never()).buscarEjemplarReservable(anyLong(), anyLong());
		verify(reservas, never()).saveAndFlush(any());
	}

	@Test
	void conUnaActivaDelMismoLibroEnOtraSedeLanzaDuplicadaAntesDeBuscarEjemplar() {
		Long ejemplarEnOtraSede = 9L;
		when(reservas.findByUsuarioIdAndEstado(ANA, EstadoReserva.ACTIVA)).thenReturn(List.of(activa(ejemplarEnOtraSede)));
		when(catalogo.resumenEjemplares(List.of(ejemplarEnOtraSede)))
				.thenReturn(Map.of(ejemplarEnOtraSede, resumen(ejemplarEnOtraSede, LIBRO)));

		assertThatThrownBy(() -> servicio.reservar(ANA, LIBRO, SEDE)).isInstanceOf(ReservaDuplicadaException.class);
		verify(catalogo, never()).buscarEjemplarReservable(anyLong(), anyLong());
	}

	@Test
	void dosActivasDeOtrosLibrosNoImpidenReservar() {
		when(reservas.findByUsuarioIdAndEstado(ANA, EstadoReserva.ACTIVA)).thenReturn(List.of(activa(1L), activa(10L)));
		when(catalogo.resumenEjemplares(List.of(1L, 10L)))
				.thenReturn(Map.of(1L, resumen(1L, 1L), 10L, resumen(10L, 3L)));
		when(catalogo.buscarEjemplarReservable(LIBRO, SEDE)).thenReturn(Optional.of(EJEMPLAR));
		when(reservas.saveAndFlush(any(Reserva.class))).thenAnswer(inv -> conId(inv.getArgument(0), 10L));
		when(catalogo.resumenEjemplares(List.of(EJEMPLAR))).thenReturn(Map.of(EJEMPLAR, resumen(EJEMPLAR, LIBRO)));

		assertThat(servicio.reservar(ANA, LIBRO, SEDE).estado()).isEqualTo(EstadoReserva.ACTIVA);
	}

	@Test
	void sinEjemplarReservableEnLaSedeLanzaSinEjemplarDisponible() {
		sinReservasActivas();
		when(catalogo.buscarEjemplarReservable(LIBRO, SEDE)).thenReturn(Optional.empty());

		assertThatThrownBy(() -> servicio.reservar(ANA, LIBRO, SEDE))
				.isInstanceOf(SinEjemplarDisponibleException.class);
		verify(reservas, never()).saveAndFlush(any());
	}

	@Test
	void siElIndiceParcialRechazaLaInsercionLanzaSinEjemplarDisponible() {
		sinReservasActivas();
		when(catalogo.buscarEjemplarReservable(LIBRO, SEDE)).thenReturn(Optional.of(EJEMPLAR));
		when(reservas.saveAndFlush(any(Reserva.class))).thenThrow(violacion("ux_reservas_ejemplar_activa"));

		assertThatThrownBy(() -> servicio.reservar(ANA, LIBRO, SEDE))
				.isInstanceOf(SinEjemplarDisponibleException.class);
	}

	@Test
	void otraViolacionDeIntegridadNoSeDisfrazaDeSinEjemplar() {
		sinReservasActivas();
		when(catalogo.buscarEjemplarReservable(LIBRO, SEDE)).thenReturn(Optional.of(EJEMPLAR));
		DataIntegrityViolationException otra = violacion("reservas_usuario_id_fkey");
		when(reservas.saveAndFlush(any(Reserva.class))).thenThrow(otra);

		assertThatThrownBy(() -> servicio.reservar(ANA, LIBRO, SEDE)).isSameAs(otra);
	}

	@Test
	void libroOSedeInexistenteLanzaNoEncontradoSinBloquearNiValidarReglas() {
		doThrow(new NoEncontradoException("El libro no existe.")).when(catalogo).verificarLibroYSede(999L, SEDE);

		assertThatThrownBy(() -> servicio.reservar(ANA, 999L, SEDE)).isInstanceOf(NoEncontradoException.class);
		verifyNoInteractions(usuarios, reservas);
	}

	// ---------- listar ----------

	@Test
	void listarDevuelveLasActivasConLibroYSede() {
		Reserva r = conId(activa(EJEMPLAR), 10L);
		when(reservas.findByUsuarioIdAndEstadoOrderByFechaLimiteAscIdAsc(ANA, EstadoReserva.ACTIVA)).thenReturn(List.of(r));
		when(catalogo.resumenEjemplares(List.of(EJEMPLAR))).thenReturn(Map.of(EJEMPLAR, resumen(EJEMPLAR, LIBRO)));

		List<ReservaRespuesta> lista = servicio.listarActivas(ANA);

		assertThat(lista).singleElement().satisfies(x -> {
			assertThat(x.id()).isEqualTo(10L);
			assertThat(x.libro().titulo()).isEqualTo("Libro " + LIBRO);
			assertThat(x.sede().nombre()).isEqualTo("Sede Teusaquillo");
		});
	}

	// ---------- cancelar ----------

	@Test
	void cancelarMarcaCanceladaConFechaDeCancelacion() {
		Reserva r = activa(EJEMPLAR);
		when(reservas.findByIdAndUsuarioId(10L, ANA)).thenReturn(Optional.of(r));

		servicio.cancelar(ANA, 10L);

		assertThat(r.getEstado()).isEqualTo(EstadoReserva.CANCELADA);
		assertThat(r.getCanceladaEn()).isEqualTo(OffsetDateTime.parse("2026-12-18T10:30:00-05:00"));
		InOrder orden = inOrder(usuarios, reservas);
		orden.verify(usuarios).bloquear(ANA);
		orden.verify(reservas).findByIdAndUsuarioId(10L, ANA);
	}

	@Test
	void cancelarUnaReservaInexistenteODeOtroUsuarioLanzaNoEncontrado() {
		when(reservas.findByIdAndUsuarioId(10L, ANA)).thenReturn(Optional.empty());

		assertThatThrownBy(() -> servicio.cancelar(ANA, 10L)).isInstanceOf(NoEncontradoException.class);
	}

	@Test
	void cancelarUnaReservaYaCanceladaLanzaReservaNoActiva() {
		Reserva r = activa(EJEMPLAR);
		r.cancelar(OffsetDateTime.now(RELOJ));
		when(reservas.findByIdAndUsuarioId(10L, ANA)).thenReturn(Optional.of(r));

		assertThatThrownBy(() -> servicio.cancelar(ANA, 10L)).isInstanceOf(ReservaNoActivaException.class);
	}

	// ---------- utilidades ----------

	private void sinReservasActivas() {
		when(reservas.findByUsuarioIdAndEstado(ANA, EstadoReserva.ACTIVA)).thenReturn(List.of());
		when(catalogo.resumenEjemplares(List.<Long>of())).thenReturn(Map.of());
	}

	private static Reserva activa(Long ejemplarId) {
		return new Reserva(ANA, ejemplarId, OffsetDateTime.now(RELOJ));
	}

	private static Reserva conId(Reserva r, Long id) {
		ReflectionTestUtils.setField(r, "id", id);
		return r;
	}

	private static EjemplarResumen resumen(Long ejemplarId, Long libroId) {
		return new EjemplarResumen(ejemplarId, new LibroBreveRespuesta(libroId, "Libro " + libroId, "Autor"),
				new SedeResumenRespuesta(SEDE, "Sede Teusaquillo", "Carrera 24 # 40-55", "Lun a Sáb 8:00-20:00"));
	}

	private static DataIntegrityViolationException violacion(String restriccion) {
		return new DataIntegrityViolationException("could not execute statement",
				new org.hibernate.exception.ConstraintViolationException("duplicate key value violates \"" + restriccion
						+ "\"", new SQLException(), restriccion));
	}

}
