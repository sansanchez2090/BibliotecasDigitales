package co.bibliotecas.auth;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

	@Mock
	UsuarioRepository usuarios;
	@Mock
	PasswordEncoder passwordEncoder;
	@Mock
	JwtService jwtService;

	AuthService authService;

	@BeforeEach
	void setUp() {
		authService = new AuthService(usuarios, passwordEncoder, jwtService);
	}

	@Test
	void registrarGuardaEmailNormalizadoYPasswordCifradaYDevuelveToken() {
		when(usuarios.existsByEmail("ana@correo.com")).thenReturn(false);
		when(passwordEncoder.encode("secreta123")).thenReturn("hash");
		when(usuarios.saveAndFlush(any(Usuario.class))).thenAnswer(inv -> inv.getArgument(0));
		when(jwtService.emitir(any())).thenReturn("token");

		SesionRespuesta sesion = authService.registrar(new RegistroSolicitud(" Ana Pérez ", " Ana@Correo.COM ", "secreta123"));

		ArgumentCaptor<Usuario> guardado = ArgumentCaptor.forClass(Usuario.class);
		verify(usuarios).saveAndFlush(guardado.capture());
		assertThat(guardado.getValue().getEmail()).isEqualTo("ana@correo.com");
		assertThat(guardado.getValue().getNombre()).isEqualTo("Ana Pérez");
		assertThat(guardado.getValue().getPasswordHash()).isEqualTo("hash");
		assertThat(sesion.token()).isEqualTo("token");
		assertThat(sesion.usuario().email()).isEqualTo("ana@correo.com");
	}

	@Test
	void registrarConEmailExistenteLanzaEmailEnUso() {
		when(usuarios.existsByEmail("ana@correo.com")).thenReturn(true);

		assertThatThrownBy(() -> authService.registrar(new RegistroSolicitud("Ana", "ANA@correo.com", "secreta123")))
				.isInstanceOf(EmailEnUsoException.class);
		verify(usuarios, never()).saveAndFlush(any());
	}

	@Test
	void registrarSimultaneoQueChocaConElIndiceUnicoLanzaEmailEnUso() {
		when(usuarios.existsByEmail("ana@correo.com")).thenReturn(false);
		when(usuarios.saveAndFlush(any(Usuario.class))).thenThrow(new DataIntegrityViolationException("ux_usuarios_email"));

		assertThatThrownBy(() -> authService.registrar(new RegistroSolicitud("Ana", "ana@correo.com", "secreta123")))
				.isInstanceOf(EmailEnUsoException.class);
	}

	@Test
	void loginCorrectoDevuelveSesion() {
		Usuario ana = new Usuario("Ana", "ana@correo.com", "hash");
		when(usuarios.findByEmail("ana@correo.com")).thenReturn(Optional.of(ana));
		when(passwordEncoder.matches("secreta123", "hash")).thenReturn(true);
		when(jwtService.emitir(ana)).thenReturn("token");

		SesionRespuesta sesion = authService.login(new LoginSolicitud("Ana@Correo.com", "secreta123"));

		assertThat(sesion.token()).isEqualTo("token");
		assertThat(sesion.usuario().nombre()).isEqualTo("Ana");
	}

	@Test
	void loginConPasswordIncorrectaLanzaCredencialesInvalidas() {
		when(usuarios.findByEmail("ana@correo.com")).thenReturn(Optional.of(new Usuario("Ana", "ana@correo.com", "hash")));
		when(passwordEncoder.matches("otra-clave", "hash")).thenReturn(false);

		assertThatThrownBy(() -> authService.login(new LoginSolicitud("ana@correo.com", "otra-clave")))
				.isInstanceOf(CredencialesInvalidasException.class);
	}

	@Test
	void loginConEmailInexistenteLanzaLaMismaExcepcionYAunAsiComparaUnHash() {
		when(usuarios.findByEmail("nadie@correo.com")).thenReturn(Optional.empty());

		assertThatThrownBy(() -> authService.login(new LoginSolicitud("nadie@correo.com", "secreta123")))
				.isInstanceOf(CredencialesInvalidasException.class);
		verify(passwordEncoder).matches(eq("secreta123"), any());
		verify(jwtService, never()).emitir(any());
	}

}
