package cl.duoc.msusuarios.mappers;

import cl.duoc.msusuarios.dtos.CategoriaInstrumentoInputDTO;
import cl.duoc.msusuarios.dtos.CategoriaInstrumentoResponseDTO;
import cl.duoc.msusuarios.models.CategoriaInstrumento;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class CategoriaInstrumentoMapper {

    public CategoriaInstrumentoResponseDTO toResponseDTO(CategoriaInstrumento categoria) {
        if (categoria == null) {
            return null;
        }

        log.debug("Mapeando entidad CategoriaInstrumento a ResponseDTO (ID: {})", categoria.getIdCategoriaInst());

        return CategoriaInstrumentoResponseDTO.builder()
                .idCategoriaInst(categoria.getIdCategoriaInst())
                .nombreCategoriaInst(categoria.getNombreCategoriaInst())
                .build();
    }

    public CategoriaInstrumento toEntity(CategoriaInstrumentoInputDTO dto) {
        if (dto == null) {
            return null;
        }

        log.debug("Mapeando CategoriaInstrumentoInputDTO a entidad JPA");

        return CategoriaInstrumento.builder()
                .nombreCategoriaInst(dto.getNombreCategoriaInst())
                .build();
    }
}