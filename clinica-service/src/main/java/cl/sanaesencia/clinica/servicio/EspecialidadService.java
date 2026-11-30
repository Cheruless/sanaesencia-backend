package cl.sanaesencia.clinica.servicio;

import cl.sanaesencia.clinica.dominio.Especialidad;
import cl.sanaesencia.clinica.dto.EspecialidadDto;
import cl.sanaesencia.clinica.repositorio.EspecialidadRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Consultas sobre el catálogo de especialidades.
 */
@Service
public class EspecialidadService {

    private final EspecialidadRepository especialidadRepository;

    public EspecialidadService(EspecialidadRepository especialidadRepository) {
        this.especialidadRepository = especialidadRepository;
    }

    @Transactional(readOnly = true)
    public List<EspecialidadDto> listar() {
        return especialidadRepository.findAll().stream()
                .map(this::aDto)
                .toList();
    }

    private EspecialidadDto aDto(Especialidad e) {
        return new EspecialidadDto(
                e.getId(),
                e.getCodigo(),
                e.getNombre(),
                e.getDescripcion(),
                e.getPrecioBase(),
                e.getBloquesPorSesion(),
                e.getDuracionBloqueMin());
    }
}
