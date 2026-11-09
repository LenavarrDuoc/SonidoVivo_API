package cl.duoc.msusuarios.mappers;

import cl.duoc.msusuarios.dtos.RolInputDTO;
import cl.duoc.msusuarios.dtos.RolResponseDTO;
import cl.duoc.msusuarios.models.Rol;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class RolMapper {

    public RolResponseDTO toResponseDTO(Rol rol) {
        if (rol == null) {
            return null;
        }

        log.debug("Mapeando entidad Rol a ResponseDTO (ID: {})", rol.getIdRol());

        return RolResponseDTO.builder()
                .idRol(rol.getIdRol())
                .nombreRol(rol.getNombreRol())
                .build();
    }

    public Rol toEntity(RolInputDTO dto) {
        if (dto == null) {
            return null;
        }

        log.debug("Mapeando RolInputDTO a entidad JPA");

        return Rol.builder()
                .nombreRol(dto.getNombreRol())
                .build();
    }
}