package cl.sanaesencia.auth.web;

import cl.sanaesencia.auth.dto.ActualizarPerfilRequest;
import cl.sanaesencia.auth.dto.FotoResponse;
import cl.sanaesencia.auth.dto.PacienteDto;
import cl.sanaesencia.auth.servicio.AuthService;
import cl.sanaesencia.common.seguridad.UsuarioAutenticado;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/**
 * Perfil del paciente autenticado. El id siempre viene del token JWT,
 * nunca de la URL: cada paciente solo opera su propio perfil.
 */
@RestController
@RequestMapping("/pacientes/me")
public class PacienteController {

    private final AuthService authService;

    public PacienteController(AuthService authService) {
        this.authService = authService;
    }

    /** Devuelve el perfil del paciente autenticado. */
    @GetMapping
    public PacienteDto verPerfil() {
        return authService.verPerfil(UsuarioAutenticado.pacienteId());
    }

    /** Actualiza los datos editables del perfil. */
    @PutMapping
    public PacienteDto actualizarPerfil(@Valid @RequestBody ActualizarPerfilRequest request) {
        return authService.actualizarPerfil(UsuarioAutenticado.pacienteId(), request);
    }

    /** Sube o reemplaza la foto de perfil (JPG o PNG, máximo 5 MB). */
    @PostMapping(path = "/foto", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public FotoResponse subirFoto(@RequestParam("archivo") MultipartFile archivo) {
        return authService.subirFoto(UsuarioAutenticado.pacienteId(), archivo);
    }

    /** Elimina la foto de perfil. */
    @DeleteMapping("/foto")
    public ResponseEntity<Void> eliminarFoto() {
        authService.eliminarFoto(UsuarioAutenticado.pacienteId());
        return ResponseEntity.noContent().build();
    }
}
