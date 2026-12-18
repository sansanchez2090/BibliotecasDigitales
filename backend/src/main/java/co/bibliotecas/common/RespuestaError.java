package co.bibliotecas.common;

import java.util.Map;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * Cuerpo de toda respuesta de error (ver «Formato de error» en docs/api.md).
 *
 * @param codigo  constante estable para el frontend
 * @param mensaje texto en español listo para mostrar
 * @param campos  solo en errores de VALIDACION: campo → mensaje
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record RespuestaError(String codigo, String mensaje, Map<String, String> campos) {

	public RespuestaError(String codigo, String mensaje) {
		this(codigo, mensaje, null);
	}

}
