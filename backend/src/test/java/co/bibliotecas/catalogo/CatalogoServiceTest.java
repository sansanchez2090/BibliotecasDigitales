package co.bibliotecas.catalogo;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import co.bibliotecas.common.NoEncontradoException;

@ExtendWith(MockitoExtension.class)
class CatalogoServiceTest {

	@Mock
	LibroRepository libros;
	@Mock
	SedeRepository sedes;
	@Mock
	DisponibilidadConsultas disponibilidad;
	@InjectMocks
	CatalogoService catalogo;

	@ParameterizedTest
	@NullAndEmptySource
	@ValueSource(strings = { "   " })
	void sinTextoDevuelveTodoElCatalogo(String q) {
		when(disponibilidad.listar()).thenReturn(List.of());

		catalogo.buscarLibros(q);

		verify(disponibilidad).listar();
		verify(disponibilidad, never()).buscar(org.mockito.ArgumentMatchers.anyString());
	}

	@Test
	void conTextoBuscaSinEspaciosSobrantes() {
		catalogo.buscarLibros("  garcia marquez ");

		verify(disponibilidad).buscar("garcia marquez");
	}

	@Test
	void detalleDeLibroInexistenteLanzaNoEncontrado() {
		when(libros.findById(999L)).thenReturn(Optional.empty());

		assertThatThrownBy(() -> catalogo.detalleLibro(999L)).isInstanceOf(NoEncontradoException.class);
	}

	@Test
	void escaparLikeTrataLosComodinesComoTexto() {
		assertThat(DisponibilidadConsultas.escaparLike("50%_a\\b")).isEqualTo("50\\%\\_a\\\\b");
	}

}
