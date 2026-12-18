package co.bibliotecas.auth;

public record UsuarioRespuesta(Long id, String nombre, String email) {

	static UsuarioRespuesta de(Usuario u) {
		return new UsuarioRespuesta(u.getId(), u.getNombre(), u.getEmail());
	}

}
