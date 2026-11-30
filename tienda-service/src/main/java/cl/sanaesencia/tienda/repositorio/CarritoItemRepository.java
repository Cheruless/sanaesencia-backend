package cl.sanaesencia.tienda.repositorio;

import cl.sanaesencia.tienda.dominio.CarritoItem;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CarritoItemRepository extends JpaRepository<CarritoItem, UUID> {

    List<CarritoItem> findByCarritoId(UUID carritoId);

    Optional<CarritoItem> findByIdAndCarritoPacienteId(UUID itemId, UUID pacienteId);

    Optional<CarritoItem> findByCarritoIdAndProductoId(UUID carritoId, UUID productoId);

    void deleteByCarritoId(UUID carritoId);
}
