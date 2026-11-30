package cl.sanaesencia.tienda;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cl.sanaesencia.common.error.ConflictoException;
import cl.sanaesencia.common.error.DatosInvalidosException;
import cl.sanaesencia.tienda.dominio.Carrito;
import cl.sanaesencia.tienda.dominio.CarritoItem;
import cl.sanaesencia.tienda.dominio.EstadoOrden;
import cl.sanaesencia.tienda.dominio.Orden;
import cl.sanaesencia.tienda.dominio.Producto;
import cl.sanaesencia.tienda.dto.OrdenDto;
import cl.sanaesencia.tienda.repositorio.CarritoItemRepository;
import cl.sanaesencia.tienda.repositorio.CarritoRepository;
import cl.sanaesencia.tienda.repositorio.OrdenRepository;
import cl.sanaesencia.tienda.repositorio.ProductoRepository;
import cl.sanaesencia.tienda.servicio.OrdenService;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Tests unitarios del checkout y el pago simulado, sin levantar Spring.
 */
@ExtendWith(MockitoExtension.class)
class OrdenServiceTest {

    @Mock
    private OrdenRepository ordenRepository;

    @Mock
    private CarritoRepository carritoRepository;

    @Mock
    private CarritoItemRepository carritoItemRepository;

    @Mock
    private ProductoRepository productoRepository;

    @InjectMocks
    private OrdenService ordenService;

    private final UUID pacienteId = UUID.randomUUID();

    @Test
    void checkoutConCarritoVacioLanzaDatosInvalidos() {
        when(carritoRepository.findByPacienteId(pacienteId)).thenReturn(Optional.empty());

        assertThrows(DatosInvalidosException.class, () -> ordenService.checkout(pacienteId));
    }

    @Test
    void checkoutConStockInsuficienteLanzaConflicto() {
        Carrito carrito = nuevoCarrito();
        CarritoItem item = nuevoItem("Aceite", 12990L, 2, 5);

        when(carritoRepository.findByPacienteId(pacienteId)).thenReturn(Optional.of(carrito));
        when(carritoItemRepository.findByCarritoId(carrito.getId())).thenReturn(List.of(item));
        when(productoRepository.descontarStock(any(UUID.class), anyInt())).thenReturn(0);

        ConflictoException ex = assertThrows(ConflictoException.class,
                () -> ordenService.checkout(pacienteId));

        assertEquals("STOCK_INSUFICIENTE", ex.getCodigo());
    }

    @Test
    void checkoutExitosoCreaOrdenPendienteConTotalCorrectoYVaciaElCarrito() {
        Carrito carrito = nuevoCarrito();
        CarritoItem item1 = nuevoItem("Aceite", 12990L, 10, 2);
        CarritoItem item2 = nuevoItem("Crema", 14500L, 10, 1);

        when(carritoRepository.findByPacienteId(pacienteId)).thenReturn(Optional.of(carrito));
        when(carritoItemRepository.findByCarritoId(carrito.getId())).thenReturn(List.of(item1, item2));
        when(productoRepository.descontarStock(any(UUID.class), anyInt())).thenReturn(1);
        when(ordenRepository.save(any(Orden.class))).thenAnswer(inv -> inv.getArgument(0));

        OrdenDto resultado = ordenService.checkout(pacienteId);

        ArgumentCaptor<Orden> captor = ArgumentCaptor.forClass(Orden.class);
        verify(ordenRepository).save(captor.capture());
        Orden guardada = captor.getValue();

        assertEquals(EstadoOrden.PENDIENTE, guardada.getEstado());
        assertEquals(pacienteId, guardada.getPacienteId());
        assertEquals(12990L * 2 + 14500L, (long) guardada.getTotal());
        assertEquals(2, guardada.getItems().size());
        assertEquals("Aceite", guardada.getItems().get(0).getProductoNombre());
        assertEquals(2, guardada.getItems().get(0).getCantidad());

        verify(carritoItemRepository).deleteByCarritoId(carrito.getId());

        assertEquals(EstadoOrden.PENDIENTE, resultado.estado());
        assertEquals(12990L * 2 + 14500L, (long) resultado.total());
        assertEquals(2, resultado.items().size());
    }

    @Test
    void pagarOrdenYaPagadaLanzaDatosInvalidos() {
        Orden orden = new Orden();
        orden.setId(UUID.randomUUID());
        orden.setPacienteId(pacienteId);
        orden.setEstado(EstadoOrden.PAGADA);

        when(ordenRepository.findByIdAndPacienteId(orden.getId(), pacienteId))
                .thenReturn(Optional.of(orden));

        assertThrows(DatosInvalidosException.class,
                () -> ordenService.pagar(pacienteId, orden.getId()));
    }

    // --- helpers de datos de prueba ---

    private Carrito nuevoCarrito() {
        Carrito carrito = new Carrito();
        carrito.setId(UUID.randomUUID());
        carrito.setPacienteId(pacienteId);
        return carrito;
    }

    private CarritoItem nuevoItem(String nombre, long precio, int stock, int cantidad) {
        Producto producto = new Producto();
        producto.setId(UUID.randomUUID());
        producto.setNombre(nombre);
        producto.setDescripcion("descripcion");
        producto.setPrecio(precio);
        producto.setCategoriaEspecialidad("Aromaterapia");
        producto.setStock(stock);
        producto.setActivo(true);

        CarritoItem item = new CarritoItem();
        item.setId(UUID.randomUUID());
        item.setProducto(producto);
        item.setCantidad(cantidad);
        item.setPrecioUnitario(precio);
        return item;
    }
}
