package co.bibliotecas.common;

import java.time.Clock;
import java.time.ZoneId;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import co.bibliotecas.BibliotecasApplication;

/** Reloj de la aplicación en hora de Bogotá; las pruebas lo reemplazan por uno fijo. */
@Configuration
class RelojConfig {

	@Bean
	Clock reloj() {
		return Clock.system(ZoneId.of(BibliotecasApplication.ZONA));
	}

}
