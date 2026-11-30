package cl.sanaesencia.auth.repositorio;

import cl.sanaesencia.auth.dominio.Paciente;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Acceso a datos de los pacientes.
 */
public interface PacienteRepository extends JpaRepository<Paciente, UUID> {

    Optional<Paciente> findByRunNumeroAndRunDv(long runNumero, String runDv);

    boolean existsByRunNumeroAndRunDv(long runNumero, String runDv);

    boolean existsByEmailIgnoreCase(String email);
}
