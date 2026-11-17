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
import org.springframework.web.multipart.MultipartFile;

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
    private final MinioService minioService; //Inyectamos el servicio MinIO para almacenar imágenes de productos, implementado en méto.do "subirImagen"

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
            if (updateDTO.getImagenUri() != null && !updateDTO.getImagenUri().isBlank()) { //condición que proteje que una actualización con url null sobreescriba el null sobre la url ya existente.
                prod.setImagenUri(updateDTO.getImagenUri());
            }
            prod.setActivo(updateDTO.getActivo());
            prod.setCategoriaProducto(categoria);

            Producto productoActualizado = productoRepository.save(prod);
            log.info("Producto ID: {} actualizado y guardado exitosamente en BD", productoActualizado.getIdProducto());

            return mapper.toResponseDTO(productoActualizado);
        });
    }

    // Nuevo méto.do dedicado para subir la imagen a MinIO y asociar su URL a un producto existente.
    // 1. Mantiene méto.do original de guardado de producto. El FrontEnd consume endpoint "guardar".
    // 1. El frontEnd, al recibir ProductoResponseDTO como respuesta,
    // utiliza el id de producto generado para invocar este nuevo méto.do de guardar imagen(debe invocarlo)
    // enviando el id de producto obtenido del ProductoResponseDTO.
    // 3. El méto.do subirImagen conecta con MinIO, guarda la imagen, recibe la url en respuesta,
    // 4. Obtenida la url, subirImagen se sirve del méto.do findById y save del repository para encontrar producto y actualizar la url.
    @Transactional(rollbackFor = Exception.class)
    public Optional<ProductoResponseDTO> subirImagen(Integer id, MultipartFile file) {
        log.info("Buscando producto ID: {} para asociar imagen en almacenamiento de objetos", id);

        if (file == null || file.isEmpty()) {
            log.warn("Operación rechazada: El archivo de imagen enviado para el producto ID: {} está vacío o es nulo", id);
            throw new IllegalArgumentException("Debe proporcionar un archivo de imagen válido");
        }

        return productoRepository.findById(id).map(producto -> {
            // 1. Guardar referencia de la imagen anterior (si existía)
            String imagenAnterior = producto.getImagenUri();

            // 2. Subir nueva imagen a MinIO y actualizar en BD
            String urlImagen = minioService.uploadFile(file);
            producto.setImagenUri(urlImagen);

            Producto productoActualizado = productoRepository.save(producto);
            log.info("URI de imagen actualizada exitosamente en BD para el producto ID: {}", productoActualizado.getIdProducto());

            // 3. Si subida tiene éxito, se elimina el archivo de imagen anterior en MinIO.
            if (imagenAnterior != null) {
                minioService.deleteFile(imagenAnterior);
                log.info("Eliminación exitosa de imagen reemplazada (huérfana) para el producto ID: {}", productoActualizado.getIdProducto());
            }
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

        return productoRepository.findById(id).map(producto -> {
            String imagenUri = producto.getImagenUri();

            productoRepository.delete(producto);
            log.info("Producto ID: {} eliminado de la base de datos", id);

            // Limpia la imagen asociada en MinIO si existía.
            if (imagenUri != null) {
                minioService.deleteFile(imagenUri);
            }

            return true;
        }).orElseGet(() -> {
            log.warn("Imposible eliminar. El producto ID: {} no existe en la base de datos", id);
            return false;
        });
    }
}