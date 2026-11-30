package cl.sanaesencia.auth.repositorio;

import cl.sanaesencia.auth.dominio.RefreshToken;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;

/**
 * Acceso a los refresh tokens (se guardan solo como hash).
 */
public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {

    Optional<RefreshToken> findByTokenHash(String tokenHash);

    @Transactional
    void deleteByPacienteId(UUID pacienteId);
}
