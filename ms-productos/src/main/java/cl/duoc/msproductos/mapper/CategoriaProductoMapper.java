package cl.duoc.msproductos.mapper;

import cl.duoc.msproductos.dto.CategoriaProductoInputDTO;
import cl.duoc.msproductos.dto.CategoriaProductoResponseDTO;
import cl.duoc.msproductos.models.CategoriaProducto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class CategoriaProductoMapper {

    public CategoriaProductoResponseDTO toResponseDTO(CategoriaProducto categoria) {
        if (categoria == null) {
            return null;
        }

        log.debug("Mapeando entidad CategoriaProducto a ResponseDTO (ID: {})", categoria.getIdCategoriaProd());

        return CategoriaProductoResponseDTO.builder()
                .idCategoriaProd(categoria.getIdCategoriaProd())
                .nombreCategoriaProd(categoria.getNombreCategoriaProd())
                .build();
    }

    public CategoriaProducto toEntity(CategoriaProductoInputDTO dto) {
        if (dto == null) {
            return null;
        }

        log.debug("Mapeando CategoriaProductoInputDTO a entidad JPA");

        return CategoriaProducto.builder()
                .nombreCategoriaProd(dto.getNombreCategoriaProd())
                .build();
    }
}