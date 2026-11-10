package cl.duoc.msproductos.mapper;

import cl.duoc.msproductos.dto.ProductoInputDTO;
import cl.duoc.msproductos.dto.ProductoResponseDTO;
import cl.duoc.msproductos.models.CategoriaProducto;
import cl.duoc.msproductos.models.Producto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.format.DateTimeFormatter;

@Slf4j
@Component
public class ProductoMapper {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    // Transformación Entidad -> ResponseDTO (Salida)
    public ProductoResponseDTO toResponseDTO(Producto producto) {
        if (producto == null) {
            return null;
        }

        log.debug("Mapeando entidad Producto a ResponseDTO (ID: {})", producto.getIdProducto());

        ProductoResponseDTO dto = new ProductoResponseDTO();
        dto.setId(producto.getIdProducto());
        dto.setNombre(producto.getNombre());
        dto.setDescripcion(producto.getDescripcion());
        dto.setCaracteristicas(producto.getCaracteristicas());
        dto.setPrecio(producto.getPrecio());
        dto.setStock(producto.getStock());
        dto.setImagenUri(producto.getImagenUri());
        dto.setActivo(Boolean.TRUE.equals(producto.getActivo()) ? "Disponible" : "No disponible");

        if (producto.getFechaCreacion() != null) {
            dto.setFechaCreacion(producto.getFechaCreacion().format(FORMATTER));
        }

        if (producto.getCategoriaProducto() != null) {
            dto.setCategoriaProducto(producto.getCategoriaProducto().getNombreCategoriaProd());
        }

        return dto;
    }

    // Transformación InputDTO -> Entidad (Creación)
    public Producto toEntity(ProductoInputDTO dto, CategoriaProducto categoria) {
        if (dto == null) {
            return null;
        }

        log.debug("Mapeando ProductoInputDTO a entidad JPA (Categoría ID: {})",
                categoria != null ? categoria.getIdCategoriaProd() : "null");

        return Producto.builder()
                .nombre(dto.getNombre())
                .descripcion(dto.getDescripcion())
                .caracteristicas(dto.getCaracteristicas())
                .precio(dto.getPrecio())
                .stock(dto.getStock())
                .imagenUri(dto.getImagenUri())
                .activo(dto.getActivo())
                .categoriaProducto(categoria)
                .build();
    }
}