package co.bibliotecas.catalogo;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;

import co.bibliotecas.catalogo.DisponibilidadSede.EjemplarEstado;
import co.bibliotecas.catalogo.DisponibilidadSede.Estado;
import co.bibliotecas.catalogo.DisponibilidadSede.Resultado;

class DisponibilidadSedeTest {

	static final LocalDate ENE_09 = LocalDate.of(2027, 1, 9);
	static final LocalDate ENE_20 = LocalDate.of(2027, 1, 20);

	@Test
	void disponibleSiHayUnEjemplarDisponibleSinReservaAunqueOtrosEstenPrestados() {
		Resultado r = DisponibilidadSede.calcular(List.of(prestado(ENE_09), disponible()));

		assertThat(r).isEqualTo(new Resultado(Estado.DISPONIBLE, null));
	}

	@Test
	void prestadoConLaFechaDeDevolucionMasProxima() {
		Resultado r = DisponibilidadSede.calcular(List.of(prestado(ENE_20), prestado(ENE_09)));

		assertThat(r).isEqualTo(new Resultado(Estado.PRESTADO, ENE_09));
	}

	@Test
	void prestadoGanaSobreReservadoCuandoNingunoEsReservable() {
		Resultado r = DisponibilidadSede.calcular(List.of(reservado(), prestado(ENE_20)));

		assertThat(r).isEqualTo(new Resultado(Estado.PRESTADO, ENE_20));
	}

	@Test
	void reservadoSiTodosTienenUnaReservaActiva() {
		Resultado r = DisponibilidadSede.calcular(List.of(reservado(), reservado()));

		assertThat(r).isEqualTo(new Resultado(Estado.RESERVADO, null));
	}

	@Test
	void prestadoSinFechaConocidaDevuelveFechaNula() {
		Resultado r = DisponibilidadSede.calcular(List.of(prestado(null)));

		assertThat(r).isEqualTo(new Resultado(Estado.PRESTADO, null));
	}

	@Test
	void sinEjemplaresEsUnErrorDeProgramacion() {
		assertThatThrownBy(() -> DisponibilidadSede.calcular(List.of())).isInstanceOf(IllegalArgumentException.class);
	}

	private static EjemplarEstado disponible() {
		return new EjemplarEstado("disponible", null, false);
	}

	private static EjemplarEstado reservado() {
		return new EjemplarEstado("disponible", null, true);
	}

	private static EjemplarEstado prestado(LocalDate devolucion) {
		return new EjemplarEstado("prestado", devolucion, false);
	}

}
