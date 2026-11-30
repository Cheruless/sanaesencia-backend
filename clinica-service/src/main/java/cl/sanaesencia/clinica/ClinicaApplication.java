package cl.sanaesencia.clinica;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Servicio de clínica: catálogo médico (especialidades, especialistas) y agenda de citas.
 * Escanea cl.sanaesencia para usar también las clases compartidas de common.
 */
@SpringBootApplication(scanBasePackages = "cl.sanaesencia")
public class ClinicaApplication {

    public static void main(String[] args) {
        SpringApplication.run(ClinicaApplication.class, args);
    }
}
