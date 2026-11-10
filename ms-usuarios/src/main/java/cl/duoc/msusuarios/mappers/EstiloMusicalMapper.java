package cl.duoc.msusuarios.mappers;

import cl.duoc.msusuarios.dtos.EstiloMusicalInputDTO;
import cl.duoc.msusuarios.dtos.EstiloMusicalResponseDTO;
import cl.duoc.msusuarios.models.EstiloMusical;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class EstiloMusicalMapper {

    public EstiloMusicalResponseDTO toResponseDTO(EstiloMusical estilo) {
        if (estilo == null) {
            return null;
        }

        log.debug("Mapeando entidad EstiloMusical a ResponseDTO (ID: {})", estilo.getIdEstilo());

        return EstiloMusicalResponseDTO.builder()
                .idEstilo(estilo.getIdEstilo())
                .nombreEstilo(estilo.getNombreEstilo())
                .build();
    }

    public EstiloMusical toEntity(EstiloMusicalInputDTO dto) {
        if (dto == null) {
            return null;
        }

        log.debug("Mapeando EstiloMusicalInputDTO a entidad JPA");

        return EstiloMusical.builder()
                .nombreEstilo(dto.getNombreEstilo())
                .build();
    }
}