package co.bibliotecas.common;

import java.util.LinkedHashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

/** Traduce las excepciones al formato de error del contrato (docs/api.md). */
@RestControllerAdvice
public class GlobalExceptionHandler {

	private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

	@ExceptionHandler(NegocioException.class)
	ResponseEntity<RespuestaError> negocio(NegocioException ex) {
		return ResponseEntity.status(ex.getStatus()).body(new RespuestaError(ex.getCodigo(), ex.getMessage()));
	}

	@ExceptionHandler(MethodArgumentNotValidException.class)
	ResponseEntity<RespuestaError> validacion(MethodArgumentNotValidException ex) {
		Map<String, String> campos = new LinkedHashMap<>();
		// Un mensaje por campo: el primero que falle.
		ex.getBindingResult().getFieldErrors().forEach(e -> campos.putIfAbsent(e.getField(), e.getDefaultMessage()));
		return ResponseEntity.badRequest()
				.body(new RespuestaError("VALIDACION", "Revisa los datos ingresados.", campos));
	}

	@ExceptionHandler(HttpMessageNotReadableException.class)
	ResponseEntity<RespuestaError> cuerpoIlegible(HttpMessageNotReadableException ex) {
		return ResponseEntity.badRequest()
				.body(new RespuestaError("VALIDACION", "El cuerpo de la petición no es válido."));
	}

	@ExceptionHandler(MethodArgumentTypeMismatchException.class)
	ResponseEntity<RespuestaError> tipoInvalido(MethodArgumentTypeMismatchException ex) {
		return ResponseEntity.badRequest()
				.body(new RespuestaError("VALIDACION", "El parámetro '" + ex.getName() + "' no es válido."));
	}

	@ExceptionHandler(NoResourceFoundException.class)
	ResponseEntity<RespuestaError> rutaInexistente(NoResourceFoundException ex) {
		return ResponseEntity.status(HttpStatus.NOT_FOUND)
				.body(new RespuestaError("NO_ENCONTRADO", "El recurso solicitado no existe."));
	}

	@ExceptionHandler(HttpRequestMethodNotSupportedException.class)
	ResponseEntity<RespuestaError> metodoNoPermitido(HttpRequestMethodNotSupportedException ex) {
		return ResponseEntity.status(HttpStatus.METHOD_NOT_ALLOWED)
				.body(new RespuestaError("METODO_NO_PERMITIDO", "Método HTTP no permitido para esta ruta."));
	}

	@ExceptionHandler(Exception.class)
	ResponseEntity<RespuestaError> inesperado(Exception ex) {
		log.error("Error no controlado", ex);
		return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
				.body(new RespuestaError("ERROR_INTERNO", "Ocurrió un error inesperado. Intenta de nuevo más tarde."));
	}

}
