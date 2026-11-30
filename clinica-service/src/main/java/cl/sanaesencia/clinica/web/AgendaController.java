package cl.sanaesencia.clinica.web;

import cl.sanaesencia.clinica.dto.DisponibilidadDto;
import cl.sanaesencia.clinica.servicio.DisponibilidadService;
import java.time.LocalDate;
import java.util.UUID;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Agenda: bloques disponibles de un especialista para una fecha.
 */
@RestController
@RequestMapping("/agenda")
public class AgendaController {

    private final DisponibilidadService disponibilidadService;

    public AgendaController(DisponibilidadService disponibilidadService) {
        this.disponibilidadService = disponibilidadService;
    }

    @GetMapping("/disponibilidad")
    public DisponibilidadDto disponibilidad(@RequestParam UUID especialistaId,
                                            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
                                            LocalDate fecha,
                                            @RequestParam Long especialidadId) {
        return disponibilidadService.calcular(especialistaId, fecha, especialidadId);
    }
}
