package cl.sanaesencia.auth.servicio;

import cl.sanaesencia.auth.dominio.Paciente;
import cl.sanaesencia.auth.dominio.RefreshToken;
import cl.sanaesencia.auth.dto.ActualizarPerfilRequest;
import cl.sanaesencia.auth.dto.AuthResponse;
import cl.sanaesencia.auth.dto.FotoResponse;
import cl.sanaesencia.auth.dto.LoginRequest;
import cl.sanaesencia.auth.dto.PacienteDto;
import cl.sanaesencia.auth.dto.RegistroRequest;
import cl.sanaesencia.auth.repositorio.PacienteRepository;
import cl.sanaesencia.auth.repositorio.RefreshTokenRepository;
import cl.sanaesencia.common.error.ConflictoException;
import cl.sanaesencia.common.error.DatosInvalidosException;
import cl.sanaesencia.common.error.NoAutorizadoException;
import cl.sanaesencia.common.error.RecursoNoEncontradoException;
import cl.sanaesencia.common.seguridad.JwtUtil;
import cl.sanaesencia.common.seguridad.RutUtil;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.UUID;
import java.util.regex.Pattern;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

/**
 * Reglas de negocio de autenticación, perfil y foto del paciente.
 */
@Service
public class AuthService {

    /** Formato de teléfono chileno móvil: +56 9 XXXX XXXX. */
    private static final Pattern TELEFONO = Pattern.compile("^\\+56 9 \\d{4} \\d{4}$");

    /** Tamaño máximo de la foto de perfil: 5 MB. */
    private static final long FOTO_MAX_BYTES = 5L * 1024 * 1024;

    private final PacienteRepository pacienteRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final BCryptPasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final SupabaseStorageService storageService;
    private final long refreshExpirationDias;

    public AuthService(PacienteRepository pacienteRepository,
                       RefreshTokenRepository refreshTokenRepository,
                       BCryptPasswordEncoder passwordEncoder,
                       JwtUtil jwtUtil,
                       SupabaseStorageService storageService,
                       @Value("${refresh.expiration-dias:30}") long refreshExpirationDias) {
        this.pacienteRepository = pacienteRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
        this.storageService = storageService;
        this.refreshExpirationDias = refreshExpirationDias;
    }

    // ----------------------------------------------------------------_registro

    /** Crea un paciente nuevo y devuelve sus tokens de sesión. */
    @Transactional
    public AuthResponse registrar(RegistroRequest request) {
        String runDv = normalizarDv(request.runDv());
        validarDv(request.runNumero(), runDv);
        validarPassword(request.password());
        validarTelefono(request.telefono());
        String email = request.email().toLowerCase();

        if (pacienteRepository.existsByRunNumeroAndRunDv(request.runNumero(), runDv)) {
            throw new ConflictoException("RECURSO_YA_EXISTE", "Ya existe un paciente con ese RUT");
        }
        if (pacienteRepository.existsByEmailIgnoreCase(email)) {
            throw new ConflictoException("RECURSO_YA_EXISTE", "Ya existe un paciente con ese email");
        }

        Paciente paciente = new Paciente();
        paciente.setRunNumero(request.runNumero());
        paciente.setRunDv(runDv);
        paciente.setPrimerNombre(request.primerNombre());
        paciente.setSegundoNombre(request.segundoNombre());
        paciente.setApellidoPaterno(request.apellidoPaterno());
        paciente.setApellidoMaterno(request.apellidoMaterno());
        paciente.setEmail(email);
        paciente.setTelefono(request.telefono());
        paciente.setFechaNacimiento(request.fechaNacimiento());
        paciente.setDireccion(request.direccion());
        paciente.setPasswordHash(passwordEncoder.encode(request.password()));
        paciente.setActivo(true);

        Paciente guardado = pacienteRepository.save(paciente);
        return armarAuthResponse(guardado);
    }

    // --------------------------------------------------------------------login

    /** Valida credenciales y devuelve los tokens de sesión. */
    @Transactional
    public AuthResponse login(LoginRequest request) {
        String runDv = normalizarDv(request.runDv());
        validarDv(request.runNumero(), runDv);

        Paciente paciente = pacienteRepository.findByRunNumeroAndRunDv(request.runNumero(), runDv)
                .orElseThrow(() -> new NoAutorizadoException("Credenciales inválidas"));

        if (!passwordEncoder.matches(request.password(), paciente.getPasswordHash())) {
            throw new NoAutorizadoException("Credenciales inválidas");
        }

        return armarAuthResponse(paciente);
    }

    // ------------------------------------------------------------------refresh

    /** Rota el refresh token: revoca el actual y emite uno nuevo. */
    @Transactional
    public AuthResponse refrescar(String refreshToken) {
        RefreshToken token = buscarTokenValido(refreshToken);
        token.setRevocado(true);
        refreshTokenRepository.save(token);

        Paciente paciente = pacienteRepository.findById(token.getPacienteId())
                .orElseThrow(() -> new NoAutorizadoException("Paciente del token no existe"));
        return armarAuthResponse(paciente);
    }

    /** Marca el refresh token como revocado. */
    @Transactional
    public void logout(String refreshToken) {
        RefreshToken token = refreshTokenRepository.findByTokenHash(hashSha256(refreshToken))
                .orElseThrow(() -> new NoAutorizadoException("Refresh token inválido"));
        token.setRevocado(true);
        refreshTokenRepository.save(token);
    }

    // -------------------------------------------------------------------perfil

    /** Devuelve el perfil del paciente autenticado. */
    public PacienteDto verPerfil(UUID id) {
        return PacienteDto.desde(buscarPaciente(id));
    }

    /** Actualiza los campos no nulos del perfil del paciente autenticado. */
    @Transactional
    public PacienteDto actualizarPerfil(UUID id, ActualizarPerfilRequest request) {
        Paciente paciente = buscarPaciente(id);

        if (request.primerNombre() != null) {
            paciente.setPrimerNombre(request.primerNombre());
        }
        if (request.segundoNombre() != null) {
            paciente.setSegundoNombre(request.segundoNombre());
        }
        if (request.apellidoPaterno() != null) {
            paciente.setApellidoPaterno(request.apellidoPaterno());
        }
        if (request.apellidoMaterno() != null) {
            paciente.setApellidoMaterno(request.apellidoMaterno());
        }
        if (request.email() != null) {
            String email = request.email().toLowerCase();
            if (!email.equals(paciente.getEmail()) && pacienteRepository.existsByEmailIgnoreCase(email)) {
                throw new ConflictoException("RECURSO_YA_EXISTE", "Ya existe un paciente con ese email");
            }
            paciente.setEmail(email);
        }
        if (request.telefono() != null) {
            validarTelefono(request.telefono());
            paciente.setTelefono(request.telefono());
        }
        if (request.fechaNacimiento() != null) {
            paciente.setFechaNacimiento(request.fechaNacimiento());
        }
        if (request.direccion() != null) {
            paciente.setDireccion(request.direccion());
        }

        return PacienteDto.desde(pacienteRepository.save(paciente));
    }

    // ---------------------------------------------------------------------foto

    /** Sube la foto de perfil a Supabase y guarda su URL pública. */
    @Transactional
    public FotoResponse subirFoto(UUID id, MultipartFile archivo) {
        Paciente paciente = buscarPaciente(id);

        String extension = extensionDe(archivo.getContentType());
        if (archivo.getSize() > FOTO_MAX_BYTES) {
            throw new DatosInvalidosException("FOTO_MUY_GRANDE", "La foto no puede superar los 5 MB");
        }

        // Nombre fijo por paciente: al subir una foto nueva se reemplaza la anterior.
        String nombreArchivo = id + "." + extension;
        String url = storageService.subir(nombreArchivo, leerBytes(archivo), archivo.getContentType());

        paciente.setFotoUrl(url);
        pacienteRepository.save(paciente);
        return new FotoResponse(url);
    }

    /** Elimina la foto de perfil de Supabase y del paciente. */
    @Transactional
    public void eliminarFoto(UUID id) {
        Paciente paciente = buscarPaciente(id);
        if (paciente.getFotoUrl() == null) {
            return;
        }
        String nombreArchivo = paciente.getFotoUrl()
                .substring(paciente.getFotoUrl().lastIndexOf('/') + 1);
        storageService.eliminar(nombreArchivo);
        paciente.setFotoUrl(null);
        pacienteRepository.save(paciente);
    }

    // -----------------------------------------------------------------interno

    /** Datos básicos del paciente para uso inter-servicios. */
    public PacienteDto verificarPaciente(UUID id) {
        return PacienteDto.desde(buscarPaciente(id));
    }

    // ---------------------------------------------------------------auxiliares

    private AuthResponse armarAuthResponse(Paciente paciente) {
        String accessToken = jwtUtil.crearToken(paciente.getId(), paciente.getEmail());
        String refreshToken = generarRefreshToken();

        RefreshToken entidad = new RefreshToken();
        entidad.setPacienteId(paciente.getId());
        entidad.setTokenHash(hashSha256(refreshToken));
        entidad.setCreadoEn(LocalDateTime.now());
        entidad.setExpiraEn(LocalDateTime.now().plusDays(refreshExpirationDias));
        entidad.setRevocado(false);
        refreshTokenRepository.save(entidad);

        return new AuthResponse(accessToken, refreshToken, PacienteDto.desde(paciente));
    }

    private RefreshToken buscarTokenValido(String refreshToken) {
        RefreshToken token = refreshTokenRepository.findByTokenHash(hashSha256(refreshToken))
                .orElseThrow(() -> new NoAutorizadoException("Refresh token inválido"));
        if (token.isRevocado()) {
            throw new NoAutorizadoException("Refresh token revocado");
        }
        if (token.getExpiraEn().isBefore(LocalDateTime.now())) {
            throw new NoAutorizadoException("Refresh token expirado");
        }
        return token;
    }

    private Paciente buscarPaciente(UUID id) {
        return pacienteRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Paciente no encontrado"));
    }

    private void validarDv(long runNumero, String runDv) {
        if (!RutUtil.validarDv(runNumero, runDv)) {
            throw new DatosInvalidosException("DV_INVALIDO", "El dígito verificador del RUT no corresponde");
        }
    }

    private void validarPassword(String password) {
        if (password == null || password.length() < 4) {
            throw new DatosInvalidosException("PASSWORD_CORTA", "La contraseña debe tener al menos 4 caracteres");
        }
    }

    private void validarTelefono(String telefono) {
        if (telefono == null || !TELEFONO.matcher(telefono).matches()) {
            throw new DatosInvalidosException("TELEFONO_INVALIDO",
                    "El teléfono debe tener el formato +56 9 XXXX XXXX");
        }
    }

    private String normalizarDv(String runDv) {
        return runDv == null ? null : runDv.trim().toUpperCase();
    }

    private String extensionDe(String contentType) {
        if ("image/jpeg".equalsIgnoreCase(contentType)) {
            return "jpg";
        }
        if ("image/png".equalsIgnoreCase(contentType)) {
            return "png";
        }
        throw new DatosInvalidosException("FOTO_FORMATO_INVALIDO", "Solo se aceptan imágenes JPG o PNG");
    }

    private byte[] leerBytes(MultipartFile archivo) {
        try {
            return archivo.getBytes();
        } catch (Exception ex) {
            throw new DatosInvalidosException("FOTO_ILEGIBLE", "No se pudo leer la imagen");
        }
    }

    /** Genera un refresh token aleatorio de 32 bytes en Base64 URL. */
    private String generarRefreshToken() {
        byte[] bytes = new byte[32];
        new SecureRandom().nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    /** Hash SHA-256 en hexadecimal: así se guarda el refresh token en la base. */
    private String hashSha256(String texto) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(texto.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder();
            for (byte b : hash) {
                hex.append(String.format("%02x", b));
            }
            return hex.toString();
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 no disponible en la JVM", ex);
        }
    }
}
