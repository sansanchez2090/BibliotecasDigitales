package co.bibliotecas.reservas;

import org.springframework.http.HttpStatus;

import co.bibliotecas.common.NegocioException;

public class ReservaNoActivaException extends NegocioException {

	public ReservaNoActivaException() {
		super("RESERVA_NO_ACTIVA", HttpStatus.CONFLICT, "Esta reserva ya estaba cancelada.");
	}

}
