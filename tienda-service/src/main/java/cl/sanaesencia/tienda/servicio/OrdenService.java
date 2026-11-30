package cl.sanaesencia.tienda.servicio;

import cl.sanaesencia.common.error.ConflictoException;
import cl.sanaesencia.common.error.DatosInvalidosException;
import cl.sanaesencia.common.error.RecursoNoEncontradoException;
import cl.sanaesencia.tienda.dto.OrdenDto;
import cl.sanaesencia.tienda.dominio.Carrito;
import cl.sanaesencia.tienda.dominio.CarritoItem;
import cl.sanaesencia.tienda.dominio.EstadoOrden;
import cl.sanaesencia.tienda.dominio.Orden;
import cl.sanaesencia.tienda.dominio.OrdenItem;
import cl.sanaesencia.tienda.dominio.Producto;
import cl.sanaesencia.tienda.repositorio.CarritoItemRepository;
import cl.sanaesencia.tienda.repositorio.CarritoRepository;
import cl.sanaesencia.tienda.repositorio.OrdenRepository;
import cl.sanaesencia.tienda.repositorio.ProductoRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Órdenes de compra. El checkout crea una orden PENDIENTE desde el carrito
 * y el pago simulado la marca como PAGADA. Cada paciente solo ve sus órdenes.
 */
@Service
public class OrdenService {

    private static final String STOCK_INSUFICIENTE = "STOCK_INSUFICIENTE";

    private final OrdenRepository ordenRepository;
    private final CarritoRepository carritoRepository;
    private final CarritoItemRepository carritoItemRepository;
    private final ProductoRepository productoRepository;

    public OrdenService(OrdenRepository ordenRepository,
                        CarritoRepository carritoRepository,
                        CarritoItemRepository carritoItemRepository,
                        ProductoRepository productoRepository) {
        this.ordenRepository = ordenRepository;
        this.carritoRepository = carritoRepository;
        this.carritoItemRepository = carritoItemRepository;
        this.productoRepository = productoRepository;
    }

    /**
     * Convierte el carrito en una orden PENDIENTE: descuenta stock de forma
     * atómica, congela los datos de cada producto y vacía el carrito.
     * El total se recalcula siempre con los precios del servidor.
     */
    @Transactional
    public OrdenDto checkout(UUID pacienteId) {
        Carrito carrito = carritoRepository.findByPacienteId(pacienteId)
                .orElseThrow(() -> new DatosInvalidosException("El carrito está vacío"));

        List<CarritoItem> items = carritoItemRepository.findByCarritoId(carrito.getId());
        if (items.isEmpty()) {
            throw new DatosInvalidosException("El carrito está vacío");
        }

        Orden orden = new Orden();
        orden.setPacienteId(pacienteId);
        orden.setEstado(EstadoOrden.PENDIENTE);
        orden.setCreadoEn(LocalDateTime.now());

        long total = 0L;
        for (CarritoItem itemCarrito : items) {
            Producto producto = itemCarrito.getProducto();

            int descontadas = productoRepository.descontarStock(producto.getId(), itemCarrito.getCantidad());
            if (descontadas == 0) {
                throw new ConflictoException(STOCK_INSUFICIENTE,
                        "Stock insuficiente para " + producto.getNombre());
            }

            OrdenItem itemOrden = new OrdenItem();
            itemOrden.setOrden(orden);
            itemOrden.setProductoId(producto.getId());
            itemOrden.setProductoNombre(producto.getNombre());
            itemOrden.setCantidad(itemCarrito.getCantidad());
            itemOrden.setPrecioUnitario(itemCarrito.getPrecioUnitario());
            orden.getItems().add(itemOrden);

            total += itemCarrito.getPrecioUnitario() * itemCarrito.getCantidad();
        }
        orden.setTotal(total);

        Orden guardada = ordenRepository.save(orden);
        carritoItemRepository.deleteByCarritoId(carrito.getId());

        return OrdenDto.desde(guardada);
    }

    /**
     * Pago simulado de una orden PENDIENTE: pasa a PAGADA registrando
     * la referencia de la pasarela ficticia.
     */
    @Transactional
    public OrdenDto pagar(UUID pacienteId, UUID ordenId) {
        Orden orden = ordenRepository.findByIdAndPacienteId(ordenId, pacienteId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Orden no encontrada"));

        if (orden.getEstado() != EstadoOrden.PENDIENTE) {
            throw new DatosInvalidosException("Solo se pueden pagar órdenes en estado PENDIENTE");
        }

        orden.setEstado(EstadoOrden.PAGADA);
        orden.setPasarela("SIMULADA");
        orden.setPasarelaRef(UUID.randomUUID().toString());
        orden.setPagadaEn(LocalDateTime.now());
        ordenRepository.save(orden);

        return OrdenDto.desde(orden);
    }

    @Transactional(readOnly = true)
    public List<OrdenDto> listar(UUID pacienteId) {
        return ordenRepository.findByPacienteIdOrderByCreadoEnDesc(pacienteId)
                .stream()
                .map(OrdenDto::desde)
                .toList();
    }

    @Transactional(readOnly = true)
    public OrdenDto detalle(UUID pacienteId, UUID ordenId) {
        Orden orden = ordenRepository.findByIdAndPacienteId(ordenId, pacienteId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Orden no encontrada"));
        return OrdenDto.desde(orden);
    }
}
