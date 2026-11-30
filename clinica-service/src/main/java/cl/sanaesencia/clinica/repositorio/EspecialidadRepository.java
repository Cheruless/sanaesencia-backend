package cl.sanaesencia.clinica.repositorio;

import cl.sanaesencia.clinica.dominio.Especialidad;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Acceso a datos de las especialidades médicas.
 */
public interface EspecialidadRepository extends JpaRepository<Especialidad, Long> {
}
