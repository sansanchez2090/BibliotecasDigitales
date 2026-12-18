package co.bibliotecas.auth;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import co.bibliotecas.common.NoAutenticadoException;

/** Punto de entrada del módulo auth para los demás módulos (nunca su repositorio). */
@Service
public class UsuarioService {

	private final UsuarioRepository usuarios;

	public UsuarioService(UsuarioRepository usuarios) {
		this.usuarios = usuarios;
	}

	@Transactional(readOnly = true)
	public UsuarioRespuesta buscar(Long id) {
		return usuarios.findById(id).map(UsuarioRespuesta::de).orElseThrow(NoAutenticadoException::new);
	}

	/**
	 * Bloquea la fila del usuario hasta que termine la transacción en curso
	 * ({@code SELECT ... FOR UPDATE}). Debe llamarse dentro de una transacción existente.
	 */
	@Transactional(propagation = Propagation.MANDATORY)
	public void bloquear(Long id) {
		usuarios.findByIdForUpdate(id).orElseThrow(NoAutenticadoException::new);
	}

}
