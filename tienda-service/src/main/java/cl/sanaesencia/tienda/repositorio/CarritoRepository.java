package cl.sanaesencia.tienda.repositorio;

import cl.sanaesencia.tienda.dominio.Carrito;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CarritoRepository extends JpaRepository<Carrito, UUID> {

    Optional<Carrito> findByPacienteId(UUID pacienteId);
}
