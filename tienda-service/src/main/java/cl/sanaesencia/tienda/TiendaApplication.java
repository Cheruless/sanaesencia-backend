package cl.sanaesencia.tienda;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Servicio de tienda: productos, carrito de compras y órdenes.
 * Escanea todo cl.sanaesencia para reutilizar el manejo de errores y la seguridad de common.
 */
@SpringBootApplication(scanBasePackages = "cl.sanaesencia")
public class TiendaApplication {

    public static void main(String[] args) {
        SpringApplication.run(TiendaApplication.class, args);
    }
}
