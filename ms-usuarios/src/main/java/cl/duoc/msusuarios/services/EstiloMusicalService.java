package cl.duoc.msusuarios.services;

import cl.duoc.msusuarios.dtos.EstiloMusicalInputDTO;
import cl.duoc.msusuarios.dtos.EstiloMusicalResponseDTO;
import cl.duoc.msusuarios.dtos.EstiloMusicalUpdateDTO;
import cl.duoc.msusuarios.mappers.EstiloMusicalMapper;
import cl.duoc.msusuarios.models.EstiloMusical;
import cl.duoc.msusuarios.repositories.EstiloMusicalRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EstiloMusicalService {

    private final EstiloMusicalRepository estiloMusicalRepository;
    private final EstiloMusicalMapper mapper;

    public List<EstiloMusicalResponseDTO> obtenerTodos() {
        log.info("Obteniendo la lista completa de estilos musicales");
        return estiloMusicalRepository.findAll().stream()
                .map(mapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    public Optional<EstiloMusicalResponseDTO> obtenerPorId(Integer id) {
        log.info("Buscando estilo musical por ID: {}", id);
        return estiloMusicalRepository.findById(id)
                .map(mapper::toResponseDTO);
    }

    @Transactional(rollbackFor = Exception.class)
    public EstiloMusicalResponseDTO guardar(EstiloMusicalInputDTO inputDTO) {
        log.info("Iniciando persistencia de nuevo estilo musical");

        EstiloMusical estilo = mapper.toEntity(inputDTO);
        EstiloMusical estiloGuardado = estiloMusicalRepository.save(estilo);

        log.info("Estilo musical persistido exitosamente con ID: {}", estiloGuardado.getIdEstilo());
        return mapper.toResponseDTO(estiloGuardado);
    }

    @Transactional(rollbackFor = Exception.class)
    public Optional<EstiloMusicalResponseDTO> actualizar(Integer id, EstiloMusicalUpdateDTO updateDTO) {
        log.info("Buscando estilo musical ID: {} para actualizar", id);

        return estiloMusicalRepository.findById(id).map(estilo -> {
            estilo.setNombreEstilo(updateDTO.getNombreEstilo());
            EstiloMusical estiloActualizado = estiloMusicalRepository.save(estilo);

            log.info("Estilo musical ID: {} actualizado exitosamente", estiloActualizado.getIdEstilo());
            return mapper.toResponseDTO(estiloActualizado);
        });
    }

    @Transactional(rollbackFor = Exception.class)
    public boolean eliminar(Integer id) {
        log.info("Verificando existencia del estilo musical ID: {} para eliminación", id);

        if (estiloMusicalRepository.existsById(id)) {
            estiloMusicalRepository.deleteById(id);
            log.info("Estilo musical ID: {} eliminado exitosamente", id);
            return true;
        }

        log.warn("Imposible eliminar. El estilo musical ID: {} no existe", id);
        return false;
    }
}