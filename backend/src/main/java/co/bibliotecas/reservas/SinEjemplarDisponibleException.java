package co.bibliotecas.reservas;

import org.springframework.http.HttpStatus;

import co.bibliotecas.common.NegocioException;

public class SinEjemplarDisponibleException extends NegocioException {

	public SinEjemplarDisponibleException() {
		super("SIN_EJEMPLAR_DISPONIBLE", HttpStatus.CONFLICT, "Esta sede ya no tiene ejemplares disponibles de este libro. Prueba en otra sede.");
	}

}
