package cl.sanaesencia.clinica.web;

import cl.sanaesencia.clinica.dto.EspecialidadDto;
import cl.sanaesencia.clinica.servicio.EspecialidadService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Catálogo de especialidades médicas.
 */
@RestController
@RequestMapping("/especialidades")
public class EspecialidadController {

    private final EspecialidadService especialidadService;

    public EspecialidadController(EspecialidadService especialidadService) {
        this.especialidadService = especialidadService;
    }

    @GetMapping
    public List<EspecialidadDto> listar() {
        return especialidadService.listar();
    }
}
