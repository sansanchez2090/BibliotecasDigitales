package co.bibliotecas.auth;

import org.springframework.http.HttpStatus;

import co.bibliotecas.common.NegocioException;

/** No distingue entre email inexistente y contraseña incorrecta. */
public class CredencialesInvalidasException extends NegocioException {

	public CredencialesInvalidasException() {
		super("CREDENCIALES_INVALIDAS", HttpStatus.UNAUTHORIZED, "El correo o la contraseña no son correctos.");
	}

}
