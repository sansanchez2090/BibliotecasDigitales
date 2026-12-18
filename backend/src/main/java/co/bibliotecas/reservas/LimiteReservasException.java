package co.bibliotecas.reservas;

import org.springframework.http.HttpStatus;

import co.bibliotecas.common.NegocioException;

public class LimiteReservasException extends NegocioException {

	public LimiteReservasException() {
		super("LIMITE_RESERVAS", HttpStatus.CONFLICT, "Ya tienes 3 reservas activas. Cancela una para poder reservar otro libro.");
	}

}
