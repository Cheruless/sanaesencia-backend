package cl.sanaesencia.clinica.web;

import cl.sanaesencia.clinica.dto.EspecialistaDto;
import cl.sanaesencia.clinica.servicio.EspecialistaService;
import java.util.List;
import java.util.UUID;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Consulta de especialistas con filtros opcionales.
 */
@RestController
@RequestMapping("/especialistas")
public class EspecialistaController {

    private final EspecialistaService especialistaService;

    public EspecialistaController(EspecialistaService especialistaService) {
        this.especialistaService = especialistaService;
    }

    @GetMapping
    public List<EspecialistaDto> listar(@RequestParam(required = false) String especialidad,
                                        @RequestParam(required = false) Integer dia) {
        return especialistaService.listar(especialidad, dia);
    }

    @GetMapping("/{id}")
    public EspecialistaDto detalle(@PathVariable UUID id) {
        return especialistaService.detalle(id);
    }
}
