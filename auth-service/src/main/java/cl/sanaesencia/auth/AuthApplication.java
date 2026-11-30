package cl.sanaesencia.auth;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Servicio de autenticación, perfil de paciente y foto de perfil.
 * Escanea todo el paquete cl.sanaesencia para incluir los beans de common
 * (manejador de errores, etc.).
 */
@SpringBootApplication(scanBasePackages = "cl.sanaesencia")
public class AuthApplication {

    public static void main(String[] args) {
        SpringApplication.run(AuthApplication.class, args);
    }
}
