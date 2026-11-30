package cl.sanaesencia.tienda.repositorio;

import cl.sanaesencia.tienda.dominio.Orden;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrdenRepository extends JpaRepository<Orden, UUID> {

    List<Orden> findByPacienteIdOrderByCreadoEnDesc(UUID pacienteId);

    Optional<Orden> findByIdAndPacienteId(UUID id, UUID pacienteId);
}
