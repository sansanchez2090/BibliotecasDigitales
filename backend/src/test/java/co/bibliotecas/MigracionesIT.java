package co.bibliotecas;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

/**
 * El contexto arranca con Flyway + ddl-auto=validate, y los datos de los CSV quedan cargados.
 */
@SpringBootTest
@Import(TestcontainersConfiguration.class)
@Transactional
class MigracionesIT {

	@Autowired
	JdbcTemplate jdbc;

	@Test
	void cargaLosDatosDeLosCsv() {
		assertThat(contar("libros")).isEqualTo(24);
		assertThat(contar("sedes")).isEqualTo(6);
		assertThat(contar("ejemplares")).isEqualTo(52);
	}

	@Test
	void unaccentEstaDisponible() {
		assertThat(jdbc.queryForObject("SELECT unaccent('García Márquez')", String.class))
				.isEqualTo("Garcia Marquez");
	}

	@Test
	void elIndiceParcialImpideDosReservasActivasDelMismoEjemplar() {
		Long usuario = jdbc.queryForObject(
				"INSERT INTO usuarios (nombre, email, password_hash) VALUES ('Prueba', 'idx@prueba.co', 'x') RETURNING id",
				Long.class);
		Long ejemplar = jdbc.queryForObject("SELECT min(id) FROM ejemplares", Long.class);
		String insertar = "INSERT INTO reservas (usuario_id, ejemplar_id, estado, creada_en, fecha_limite) "
				+ "VALUES (?, ?, 'ACTIVA', now(), now() + interval '48 hours')";

		jdbc.update(insertar, usuario, ejemplar);

		assertThatThrownBy(() -> jdbc.update(insertar, usuario, ejemplar))
				.isInstanceOf(DataIntegrityViolationException.class)
				.hasMessageContaining("ux_reservas_ejemplar_activa");
	}

	private int contar(String tabla) {
		return jdbc.queryForObject("SELECT count(*) FROM " + tabla, Integer.class);
	}

}
