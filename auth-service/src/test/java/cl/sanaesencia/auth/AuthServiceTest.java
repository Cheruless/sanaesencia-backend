package cl.sanaesencia.auth;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

import cl.sanaesencia.auth.dominio.Paciente;
import cl.sanaesencia.auth.dto.LoginRequest;
import cl.sanaesencia.auth.dto.RegistroRequest;
import cl.sanaesencia.auth.repositorio.PacienteRepository;
import cl.sanaesencia.auth.repositorio.RefreshTokenRepository;
import cl.sanaesencia.auth.servicio.AuthService;
import cl.sanaesencia.auth.servicio.SupabaseStorageService;
import cl.sanaesencia.common.error.ConflictoException;
import cl.sanaesencia.common.error.DatosInvalidosException;
import cl.sanaesencia.common.error.NoAutorizadoException;
import cl.sanaesencia.common.seguridad.JwtUtil;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/**
 * Tests unitarios de AuthService con Mockito (no levanta Spring).
 */
@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private PacienteRepository pacienteRepository;

    @Mock
    private RefreshTokenRepository refreshTokenRepository;

    @Mock
    private BCryptPasswordEncoder passwordEncoder;

    @Mock
    private JwtUtil jwtUtil;

    @Mock
    private SupabaseStorageService storageService;

    private AuthService authService;

    @BeforeEach
    void preparar() {
        authService = new AuthService(pacienteRepository, refreshTokenRepository,
                passwordEncoder, jwtUtil, storageService, 30);
    }

    private RegistroRequest registroValido(long runNumero, String runDv, String email) {
        return new RegistroRequest(runNumero, runDv, email, "test1234",
                "Exequiel", "Raúl", "Pulgar", "Cerda",
                "+56 9 9876 1234", null, null);
    }

    @Test
    void registrarConDvIncorrectoLanzaDatosInvalidos() {
        // El DV real de 20781681 es '7'; con '1' debe rechazarse.
        RegistroRequest request = registroValido(20781681, "1", "nuevo@correo.cl");

        DatosInvalidosException ex = assertThrows(DatosInvalidosException.class,
                () -> authService.registrar(request));

        assertEquals("DV_INVALIDO", ex.getCodigo());
    }

    @Test
    void registrarConEmailDuplicadoLanzaConflicto() {
        RegistroRequest request = registroValido(20781681, "7", "exequiel.pulgar@gmail.com");

        when(pacienteRepository.existsByRunNumeroAndRunDv(anyLong(), anyString())).thenReturn(false);
        when(pacienteRepository.existsByEmailIgnoreCase(anyString())).thenReturn(true);

        ConflictoException ex = assertThrows(ConflictoException.class,
                () -> authService.registrar(request));

        assertEquals("RECURSO_YA_EXISTE", ex.getCodigo());
    }

    @Test
    void loginConPasswordIncorrectaLanzaNoAutorizado() {
        LoginRequest request = new LoginRequest(20781681, "7", "clave-mala");

        Paciente paciente = new Paciente();
        paciente.setPasswordHash("$2a$10$hash-de-ejemplo");
        when(pacienteRepository.findByRunNumeroAndRunDv(20781681, "7"))
                .thenReturn(Optional.of(paciente));
        when(passwordEncoder.matches("clave-mala", "$2a$10$hash-de-ejemplo")).thenReturn(false);

        NoAutorizadoException ex = assertThrows(NoAutorizadoException.class,
                () -> authService.login(request));

        assertEquals("NO_AUTORIZADO", ex.getCodigo());
    }

    @Test
    void loginConRutInexistenteLanzaNoAutorizado() {
        LoginRequest request = new LoginRequest(20781681, "7", "test1234");

        when(pacienteRepository.findByRunNumeroAndRunDv(20781681, "7"))
                .thenReturn(Optional.empty());

        NoAutorizadoException ex = assertThrows(NoAutorizadoException.class,
                () -> authService.login(request));

        assertEquals("NO_AUTORIZADO", ex.getCodigo());
    }
}
