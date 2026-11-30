package cl.sanaesencia.tienda.repositorio;

import cl.sanaesencia.tienda.dominio.Producto;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProductoRepository extends JpaRepository<Producto, UUID> {

    List<Producto> findByActivoTrue();

    List<Producto> findByActivoTrueAndCategoriaEspecialidadIgnoreCase(String categoriaEspecialidad);

    /**
     * Descuenta stock de forma atómica solo si alcanza.
     * Devuelve la cantidad de filas afectadas (0 si no había stock suficiente).
     */
    @Modifying
    @Query("update Producto p set p.stock = p.stock - :cantidad where p.id = :id and p.stock >= :cantidad")
    int descontarStock(@Param("id") UUID id, @Param("cantidad") int cantidad);
}
