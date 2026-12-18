package co.bibliotecas.common;

import org.springframework.http.HttpStatus;

/**
 * Base de las excepciones de negocio. Cada subclase fija su código y estado HTTP del contrato,
 * y {@link GlobalExceptionHandler} las traduce a {@link RespuestaError}.
 */
public abstract class NegocioException extends RuntimeException {

	private final String codigo;
	private final HttpStatus status;

	protected NegocioException(String codigo, HttpStatus status, String mensaje) {
		super(mensaje);
		this.codigo = codigo;
		this.status = status;
	}

	public String getCodigo() {
		return codigo;
	}

	public HttpStatus getStatus() {
		return status;
	}

}
