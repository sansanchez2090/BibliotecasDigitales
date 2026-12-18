package co.bibliotecas.reservas;

import org.springframework.http.HttpStatus;

import co.bibliotecas.common.NegocioException;

public class ReservaDuplicadaException extends NegocioException {

	public ReservaDuplicadaException() {
		super("RESERVA_DUPLICADA", HttpStatus.CONFLICT, "Ya tienes una reserva activa de este libro.");
	}

}
