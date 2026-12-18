package co.bibliotecas.auth;

import java.io.IOException;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.http.MediaType;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import co.bibliotecas.common.NoAutenticadoException;
import co.bibliotecas.common.RespuestaError;
import tools.jackson.databind.json.JsonMapper;

/** Falta el token, es inválido o expiró: 401 NO_AUTENTICADO con el formato de error del contrato. */
@Component
class NoAutenticadoEntryPoint implements AuthenticationEntryPoint {

	private final JsonMapper jsonMapper;

	NoAutenticadoEntryPoint(JsonMapper jsonMapper) {
		this.jsonMapper = jsonMapper;
	}

	@Override
	public void commence(HttpServletRequest request, HttpServletResponse response, AuthenticationException ex)
			throws IOException {
		response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
		response.setContentType(MediaType.APPLICATION_JSON_VALUE);
		response.setCharacterEncoding("UTF-8");
		jsonMapper.writeValue(response.getOutputStream(),
				new RespuestaError("NO_AUTENTICADO", NoAutenticadoException.MENSAJE));
	}

}
