package cl.sanaesencia.clinica.repositorio;

import cl.sanaesencia.clinica.dominio.Especialista;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Acceso a datos de los especialistas.
 */
public interface EspecialistaRepository extends JpaRepository<Especialista, UUID> {

    List<Especialista> findByActivoTrue();
}
