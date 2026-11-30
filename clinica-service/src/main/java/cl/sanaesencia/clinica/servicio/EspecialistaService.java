package cl.sanaesencia.clinica.servicio;

import cl.sanaesencia.clinica.dominio.Especialidad;
import cl.sanaesencia.clinica.dominio.Especialista;
import cl.sanaesencia.clinica.dto.EspecialidadDto;
import cl.sanaesencia.clinica.dto.EspecialistaDto;
import cl.sanaesencia.clinica.repositorio.EspecialistaRepository;
import cl.sanaesencia.common.error.RecursoNoEncontradoException;
import java.util.List;
import java.util.TreeSet;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Consultas sobre los especialistas (con filtros opcionales por especialidad y día).
 */
@Service
public class EspecialistaService {

    private final EspecialistaRepository especialistaRepository;

    public EspecialistaService(EspecialistaRepository especialistaRepository) {
        this.especialistaRepository = especialistaRepository;
    }

    /**
     * Lista los especialistas activos. Los filtros son opcionales:
     * especialidadCodigo por código de especialidad y dia ISO (1=lunes..7=domingo).
     */
    @Transactional(readOnly = true)
    public List<EspecialistaDto> listar(String especialidadCodigo, Integer dia) {
        return especialistaRepository.findByActivoTrue().stream()
                .filter(e -> especialidadCodigo == null || e.getEspecialidades().stream()
                        .anyMatch(esp -> esp.getCodigo().equals(especialidadCodigo)))
                .filter(e -> dia == null || e.getDiasAtencion().contains(dia))
                .map(this::aDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public EspecialistaDto detalle(UUID id) {
        Especialista especialista = especialistaRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Especialista no existe"));
        return aDto(especialista);
    }

    private EspecialistaDto aDto(Especialista e) {
        List<EspecialidadDto> especialidades = e.getEspecialidades().stream()
                .map(this::aDtoEspecialidad)
                .toList();
        return new EspecialistaDto(
                e.getId(),
                e.getNombreCompleto(),
                e.getDescripcion(),
                e.getEmail(),
                e.getTelefono(),
                e.getImagenUrl(),
                new TreeSet<>(e.getDiasAtencion()),
                especialidades);
    }

    private EspecialidadDto aDtoEspecialidad(Especialidad e) {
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
