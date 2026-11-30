package cl.sanaesencia.tienda.servicio;

import cl.sanaesencia.common.error.RecursoNoEncontradoException;
import cl.sanaesencia.tienda.dto.ProductoDto;
import cl.sanaesencia.tienda.dominio.Producto;
import cl.sanaesencia.tienda.repositorio.ProductoRepository;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Consulta del catálogo de productos activos.
 */
@Service
public class ProductoService {

    private final ProductoRepository productoRepository;

    public ProductoService(ProductoRepository productoRepository) {
        this.productoRepository = productoRepository;
    }

    @Transactional(readOnly = true)
    public List<ProductoDto> listar(String categoria) {
        List<Producto> productos;
        if (categoria == null || categoria.isBlank()) {
            productos = productoRepository.findByActivoTrue();
        } else {
            productos = productoRepository.findByActivoTrueAndCategoriaEspecialidadIgnoreCase(categoria);
        }
        return productos.stream().map(ProductoDto::desde).toList();
    }

    @Transactional(readOnly = true)
    public ProductoDto detalle(UUID id) {
        Producto producto = productoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Producto no encontrado"));
        return ProductoDto.desde(producto);
    }
}
