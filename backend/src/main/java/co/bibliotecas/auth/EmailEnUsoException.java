package co.bibliotecas.auth;

import org.springframework.http.HttpStatus;

import co.bibliotecas.common.NegocioException;

public class EmailEnUsoException extends NegocioException {

	public EmailEnUsoException() {
		super("EMAIL_EN_USO", HttpStatus.CONFLICT, "Ya existe una cuenta con ese correo. Inicia sesión o usa otro correo.");
	}

}
