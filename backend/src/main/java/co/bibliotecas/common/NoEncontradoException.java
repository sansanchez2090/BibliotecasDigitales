package co.bibliotecas.common;

import org.springframework.http.HttpStatus;

/** El recurso no existe o no pertenece al usuario (no se revela la diferencia). */
public class NoEncontradoException extends NegocioException {

	public NoEncontradoException(String mensaje) {
		super("NO_ENCONTRADO", HttpStatus.NOT_FOUND, mensaje);
	}

}
