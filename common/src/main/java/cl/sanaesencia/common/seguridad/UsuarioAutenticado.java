package cl.sanaesencia.common.seguridad;

import java.util.UUID;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

/**
 * Acceso rápido al paciente autenticado desde cualquier servicio.
 */
public final class UsuarioAutenticado {

    private UsuarioAutenticado() {
    }

    /**
     * Id del paciente del token JWT vigente.
     * Lanza IllegalStateException si no hay sesión.
     */
    public static UUID pacienteId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getPrincipal() == null) {
            throw new IllegalStateException("No hay paciente autenticado");
        }
        return UUID.fromString(auth.getPrincipal().toString());
    }
}
