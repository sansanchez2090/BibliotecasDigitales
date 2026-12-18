package co.bibliotecas;

import java.util.TimeZone;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class BibliotecasApplication {

	/** Zona de negocio: todas las fechas se calculan y se muestran en hora de Bogotá. */
	public static final String ZONA = "America/Bogota";

	public static void main(String[] args) {
		TimeZone.setDefault(TimeZone.getTimeZone(ZONA));
		SpringApplication.run(BibliotecasApplication.class, args);
	}

}
