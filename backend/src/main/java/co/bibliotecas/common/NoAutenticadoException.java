package co.bibliotecas.common;

import org.springframework.http.HttpStatus;

/** El token es válido pero ya no identifica a un usuario existente. */
public class NoAutenticadoException extends NegocioException {

	public static final String MENSAJE = "Debes iniciar sesión para continuar.";

	public NoAutenticadoException() {
		super("NO_AUTENTICADO", HttpStatus.UNAUTHORIZED, MENSAJE);
	}

}
