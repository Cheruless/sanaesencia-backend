package cl.sanaesencia.common.seguridad;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.UUID;
import javax.crypto.SecretKey;

/**
 * Crea y valida tokens JWT HS256. El claim "sub" es el id del paciente.
 * El secreto se inyecta desde la configuración (JWT_SECRET).
 */
public class JwtUtil {

    private final SecretKey clave;
    private final long expiracionMinutos;

    public JwtUtil(String secreto, long expiracionMinutos) {
        this.clave = Keys.hmacShaKeyFor(secreto.getBytes(StandardCharsets.UTF_8));
        this.expiracionMinutos = expiracionMinutos;
    }

    /** Genera un access token con el id del paciente y su email. */
    public String crearToken(UUID pacienteId, String email) {
        Date ahora = new Date();
        Date expira = new Date(ahora.getTime() + expiracionMinutos * 60_000);
        return Jwts.builder()
                .subject(pacienteId.toString())
                .claim("email", email)
                .issuedAt(ahora)
                .expiration(expira)
                .signWith(clave)
                .compact();
    }

    /** Devuelve el id del paciente contenido en el token. */
    public UUID obtenerPacienteId(String token) {
        return UUID.fromString(parsear(token).getSubject());
    }

    /** Devuelve el email contenido en el token. */
    public String obtenerEmail(String token) {
        return parsear(token).get("email", String.class);
    }

    private Claims parsear(String token) {
        return Jwts.parser().verifyWith(clave).build()
                .parseSignedClaims(token).getPayload();
    }
}
