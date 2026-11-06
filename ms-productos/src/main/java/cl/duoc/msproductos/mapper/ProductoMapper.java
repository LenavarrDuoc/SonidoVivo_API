package cl.duoc.msproductos.mapper;

import cl.duoc.msproductos.dto.ProductoDTO;
import cl.duoc.msproductos.models.Producto;
import org.springframework.stereotype.Component;

import java.time.format.DateTimeFormatter;

@Component
public class ProductoMapper {

    public ProductoDTO toDTO(Producto producto) {

        if(producto == null) {
            return null;
        }

        ProductoDTO productoDTO = new ProductoDTO();

        productoDTO.setId(producto.getIdProducto());
        productoDTO.setNombre(producto.getNombre());
        productoDTO.setDescripcion(producto.getDescripcion());
        productoDTO.setCaracteristicas(producto.getCaracteristicas());
        productoDTO.setPrecio(producto.getPrecio());
        productoDTO.setStock(producto.getStock());
        productoDTO.setImagenUri(producto.getImagenUri());

        String estado;
        if (producto.getActivo() == true) {
            estado = "Disponible";
        } else {
            estado = "No disponible";
        }
        productoDTO.setActivo(estado);


        DateTimeFormatter formateador = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
        String fechaCreacion = producto.getFechaCreacion().format(formateador);
        productoDTO.setFechaCreacion(fechaCreacion);

        productoDTO.setCategoriaProducto(producto.getCategoriaProducto().getNombreCategoriaProd());

        return productoDTO;
    }

}
