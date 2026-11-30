package cl.sanaesencia.tienda.servicio;

import cl.sanaesencia.common.error.ConflictoException;
import cl.sanaesencia.common.error.DatosInvalidosException;
import cl.sanaesencia.common.error.RecursoNoEncontradoException;
import cl.sanaesencia.tienda.dto.AgregarItemRequest;
import cl.sanaesencia.tienda.dto.CarritoDto;
import cl.sanaesencia.tienda.dto.ItemCarritoDto;
import cl.sanaesencia.tienda.dominio.Carrito;
import cl.sanaesencia.tienda.dominio.CarritoItem;
import cl.sanaesencia.tienda.dominio.Producto;
import cl.sanaesencia.tienda.repositorio.CarritoItemRepository;
import cl.sanaesencia.tienda.repositorio.CarritoRepository;
import cl.sanaesencia.tienda.repositorio.ProductoRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Carrito de compras del paciente. Se crea vacío al primer item.
 * Cada paciente solo ve y modifica su propio carrito.
 */
@Service
public class CarritoService {

    private static final String STOCK_INSUFICIENTE = "STOCK_INSUFICIENTE";

    private final CarritoRepository carritoRepository;
    private final CarritoItemRepository carritoItemRepository;
    private final ProductoRepository productoRepository;

    public CarritoService(CarritoRepository carritoRepository,
                          CarritoItemRepository carritoItemRepository,
                          ProductoRepository productoRepository) {
        this.carritoRepository = carritoRepository;
        this.carritoItemRepository = carritoItemRepository;
        this.productoRepository = productoRepository;
    }

    /** Carrito del paciente con sus items y el total. Si no existe, se devuelve vacío. */
    @Transactional(readOnly = true)
    public CarritoDto ver(UUID pacienteId) {
        Optional<Carrito> carrito = carritoRepository.findByPacienteId(pacienteId);
        if (carrito.isEmpty()) {
            return new CarritoDto(List.of(), 0L);
        }
        List<ItemCarritoDto> items = carritoItemRepository.findByCarritoId(carrito.get().getId())
                .stream()
                .map(ItemCarritoDto::desde)
                .toList();
        long total = items.stream().mapToLong(ItemCarritoDto::subtotal).sum();
        return new CarritoDto(items, total);
    }

    /**
     * Agrega un producto al carrito (creándolo si no existe).
     * Si el producto ya está, incrementa la cantidad. El precio se congela al agregar.
     */
    @Transactional
    public CarritoDto agregar(UUID pacienteId, AgregarItemRequest request) {
        Producto producto = productoRepository.findById(request.productoId())
                .orElseThrow(() -> new RecursoNoEncontradoException("Producto no encontrado"));
        if (!producto.isActivo()) {
            throw new DatosInvalidosException("El producto no está disponible");
        }

        Carrito carrito = carritoRepository.findByPacienteId(pacienteId)
                .orElseGet(() -> carritoRepository.save(nuevoCarrito(pacienteId)));

        Optional<CarritoItem> existente =
                carritoItemRepository.findByCarritoIdAndProductoId(carrito.getId(), producto.getId());

        if (existente.isPresent()) {
            CarritoItem item = existente.get();
            int cantidadTotal = item.getCantidad() + request.cantidad();
            validarStock(producto, cantidadTotal);
            item.setCantidad(cantidadTotal);
            carritoItemRepository.save(item);
        } else {
            validarStock(producto, request.cantidad());
            CarritoItem item = new CarritoItem();
            item.setCarrito(carrito);
            item.setProducto(producto);
            item.setCantidad(request.cantidad());
            item.setPrecioUnitario(producto.getPrecio());
            carritoItemRepository.save(item);
        }
        return ver(pacienteId);
    }

    /**
     * Cambia la cantidad de un item. Si la cantidad es 0, el item se elimina.
     * Solo el dueño del carrito puede modificarlo.
     */
    @Transactional
    public CarritoDto cambiarCantidad(UUID pacienteId, UUID itemId, int cantidad) {
        CarritoItem item = carritoItemRepository.findByIdAndCarritoPacienteId(itemId, pacienteId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Item de carrito no encontrado"));

        if (cantidad == 0) {
            carritoItemRepository.delete(item);
            return ver(pacienteId);
        }

        validarStock(item.getProducto(), cantidad);
        item.setCantidad(cantidad);
        carritoItemRepository.save(item);
        return ver(pacienteId);
    }

    /** Elimina un item del carrito. Solo el dueño puede hacerlo. */
    @Transactional
    public void eliminar(UUID pacienteId, UUID itemId) {
        CarritoItem item = carritoItemRepository.findByIdAndCarritoPacienteId(itemId, pacienteId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Item de carrito no encontrado"));
        carritoItemRepository.delete(item);
    }

    private Carrito nuevoCarrito(UUID pacienteId) {
        Carrito carrito = new Carrito();
        carrito.setPacienteId(pacienteId);
        carrito.setCreadoEn(LocalDateTime.now());
        return carrito;
    }

    private void validarStock(Producto producto, int cantidad) {
        if (producto.getStock() < cantidad) {
            throw new ConflictoException(STOCK_INSUFICIENTE,
                    "Stock insuficiente para " + producto.getNombre());
        }
    }
}
