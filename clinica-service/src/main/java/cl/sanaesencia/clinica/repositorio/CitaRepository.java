package cl.sanaesencia.clinica.repositorio;

import cl.sanaesencia.clinica.dominio.Cita;
import cl.sanaesencia.clinica.dominio.EstadoCita;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Acceso a datos de las citas.
 */
public interface CitaRepository extends JpaRepository<Cita, UUID> {

    List<Cita> findByPacienteIdOrderByInicioDesc(UUID pacienteId);

    List<Cita> findByPacienteIdAndEstadoOrderByInicioDesc(UUID pacienteId, EstadoCita estado);

    List<Cita> findByEspecialistaIdAndInicioBetween(UUID especialistaId, LocalDateTime desde, LocalDateTime hasta);
}
