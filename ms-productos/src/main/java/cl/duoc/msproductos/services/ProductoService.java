package cl.duoc.msproductos.services;

import cl.duoc.msproductos.dto.ProductoInputDTO;
import cl.duoc.msproductos.dto.ProductoResponseDTO;
import cl.duoc.msproductos.dto.ProductoUpdateDTO;
import cl.duoc.msproductos.mapper.ProductoMapper;
import cl.duoc.msproductos.models.CategoriaProducto;
import cl.duoc.msproductos.models.Producto;
import cl.duoc.msproductos.repositories.CategoriaProductoRepository;
import cl.duoc.msproductos.repositories.ProductoRepository;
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
public class ProductoService {

    private final ProductoRepository productoRepository;
    private final CategoriaProductoRepository categoriaProductoRepository;
    private final ProductoMapper mapper;

    public List<ProductoResponseDTO> obtenerTodos() {
        log.info("Obteniendo la lista completa de productos desde la base de datos");

        return productoRepository.findAll().stream()
                .map(mapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    public List<ProductoResponseDTO> obtenerActivos() {
        log.info("Obteniendo la lista de productos activos desde la base de datos");

        return productoRepository.findByActivoTrue().stream()
                .map(mapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    public ProductoResponseDTO obtenerPorId(Integer id) {
        log.info("Buscando producto por ID en la base de datos: {}", id);

        Producto producto = productoRepository.findById(id).orElse(null);
        if (producto == null) {
            log.warn("Producto con ID: {} no encontrado", id);
        }
        return mapper.toResponseDTO(producto);
    }

    @Transactional(rollbackFor = Exception.class)
    public ProductoResponseDTO guardar(ProductoInputDTO inputDTO) {
        log.info("Procesando persistencia de nuevo producto asociado a la categoría ID: {}", inputDTO.getIdCategoriaProducto());

        CategoriaProducto categoria = categoriaProductoRepository.findById(inputDTO.getIdCategoriaProducto())
                .orElseThrow(() -> new IllegalArgumentException("La categoría ingresada no existe"));

        Producto producto = mapper.toEntity(inputDTO, categoria);
        Producto productoGuardado = productoRepository.save(producto);

        log.info("Producto persistido en BD exitosamente con ID asignado: {}", productoGuardado.getIdProducto());

        return mapper.toResponseDTO(productoGuardado);
    }

    @Transactional(rollbackFor = Exception.class)
    public Optional<ProductoResponseDTO> actualizar(Integer id, ProductoUpdateDTO updateDTO) {
        log.info("Buscando producto ID: {} para actualizar en base de datos", id);

        return productoRepository.findById(id).map(prod -> {

            CategoriaProducto categoria = categoriaProductoRepository.findById(updateDTO.getIdCategoriaProducto())
                    .orElseThrow(() -> new IllegalArgumentException("La categoría ingresada no existe"));

            prod.setNombre(updateDTO.getNombre());
            prod.setDescripcion(updateDTO.getDescripcion());
            prod.setCaracteristicas(updateDTO.getCaracteristicas());
            prod.setPrecio(updateDTO.getPrecio());
            prod.setStock(updateDTO.getStock());
            prod.setImagenUri(updateDTO.getImagenUri());
            prod.setActivo(updateDTO.getActivo());
            prod.setCategoriaProducto(categoria);

            Producto productoActualizado = productoRepository.save(prod);
            log.info("Producto ID: {} actualizado y guardado exitosamente en BD", productoActualizado.getIdProducto());

            return mapper.toResponseDTO(productoActualizado);
        });
    }

    @Transactional(rollbackFor = Exception.class)
    public Optional<ProductoResponseDTO> ajustarStock(Integer id, Integer cantidadAjuste) {
        log.info("Buscando producto ID: {} para ajustar su stock en la base de datos. Ajuste solicitado: {}", id, cantidadAjuste);

        return productoRepository.findById(id).map(producto -> {
            int nuevoStock = producto.getStock() + cantidadAjuste;

            if (nuevoStock < 0) {
                log.warn("Operación rechazada: Stock insuficiente para el producto ID: {}. Stock actual: {}, Ajuste solicitado: {}",
                        id, producto.getStock(), cantidadAjuste);
                throw new IllegalArgumentException("Stock insuficiente para el producto ID: " + id);
            }

            producto.setStock(nuevoStock);
            Producto productoActualizado = productoRepository.save(producto);

            log.info("Stock del producto ID: {} actualizado y guardado exitosamente en BD. Nuevo stock: {}",
                    productoActualizado.getIdProducto(), productoActualizado.getStock());

            return mapper.toResponseDTO(productoActualizado);
        });
    }

    @Transactional(rollbackFor = Exception.class)
    public boolean eliminar(Integer id) {
        log.info("Verificando existencia del producto ID: {} para eliminación física", id);

        if (productoRepository.existsById(id)) {
            productoRepository.deleteById(id);
            log.info("Producto ID: {} eliminado de la base de datos", id);
            return true;
        }

        log.warn("Imposible eliminar. El producto ID: {} no existe en la base de datos", id);
        return false;
    }
}