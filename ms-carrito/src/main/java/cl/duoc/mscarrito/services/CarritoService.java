package cl.duoc.mscarrito.services;

import cl.duoc.mscarrito.clients.ProductoClient;
import cl.duoc.mscarrito.clients.UsuarioClient;
import cl.duoc.mscarrito.dto.CarritoDetalleInputDTO;
import cl.duoc.mscarrito.dto.CarritoInputDTO;
import cl.duoc.mscarrito.dto.CarritoResponseDTO;
import cl.duoc.mscarrito.dto.ProductoResponseDTO;
import cl.duoc.mscarrito.mapper.CarritoMapper;
import cl.duoc.mscarrito.models.Carrito;
import cl.duoc.mscarrito.models.CarritoDetalle;
import cl.duoc.mscarrito.repositories.CarritoDetalleRepository;
import cl.duoc.mscarrito.repositories.CarritoRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CarritoService {

    private final CarritoRepository carritoRepository;
    private final CarritoMapper mapper;
    private final CarritoDetalleRepository detalleRepository;
    private final ProductoClient productoClient;
    private final UsuarioClient usuarioClient;

    /**
     * Recupera todos los carritos registrados en la base de datos en formato DTO.
     */
    public List<CarritoResponseDTO> obtenerTodosDTO() {
        log.debug("Obteniendo todos los carritos (formato DTO)");
        List<CarritoResponseDTO> dtos = new ArrayList<>();
        for (Carrito c : carritoRepository.findAll()) {
            dtos.add(mapper.toDTO(c));
        }
        return dtos;
    }

    /**
     * Busca un carrito por su ID y lo retorna mapeado a CarritoResponseDTO.
     */
    public CarritoResponseDTO obtenerPorIdDTO(Integer id) {
        log.debug("Buscando carrito por ID: {} (formato DTO)", id);
        Carrito c = carritoRepository.findById(id).orElse(null);
        if (c == null) log.warn("Carrito con ID: {} no fue encontrado", id);
        return mapper.toDTO(c);
    }

    /**
     * Busca el carrito asociado a un ID de usuario en formato CarritoResponseDTO.
     */
    public CarritoResponseDTO obtenerPorIdUsuarioDTO(Integer idUsuario) {
        log.debug("Buscando carrito por ID de Usuario: {} (formato DTO)", idUsuario);
        Carrito c = carritoRepository.findByIdUsuario(idUsuario).orElse(null);
        if (c == null) log.warn("Carrito para el usuario ID: {} no fue encontrado", idUsuario);
        return mapper.toDTO(c);
    }

    /**
     * Guarda un nuevo carrito. Si el usuario ya posee un carrito activo,
     * no crea uno nuevo sino que retorna el carrito existente para evitar violar la restricción de unicidad.
     * Esto solo existe como redundancia de seguridad al id_usuario "unique" en base de datos de Carritos en caso de esta sufrir una modificación.
     */
    @Transactional(rollbackFor = Exception.class)
    public CarritoResponseDTO guardar(CarritoInputDTO inputDTO) {
        log.info("Solicitud para crear/obtener carrito para el usuario ID: {}", inputDTO.getIdUsuario());

        // 1. Valida existencia del usuario consultando a ms-usuarios antes de crear carrito.
        try {
            log.debug("Validando existencia del usuario ID: {} en ms-usuarios", inputDTO.getIdUsuario());
            usuarioClient.obtenerPorId(inputDTO.getIdUsuario());
        } catch (feign.FeignException.NotFound e) {
            // si ms-usuarios responde un 404 real (el usuario no existe en su BD)
            log.warn("El usuario ID: {} no existe en ms-usuarios", inputDTO.getIdUsuario());
            throw new IllegalArgumentException("El usuario especificado no existe.");
        } catch (Exception e) {
            // si hay problemas de conexión, puerto incorrecto, timeouts, etc.
            log.error("Fallo de red al comunicarse con ms-usuarios para el ID {}. Detalle: {}",
                    inputDTO.getIdUsuario(), e.getMessage());
            throw new RuntimeException("Error interno de comunicación al validar el usuario.");
        }

        // 2. Verificación preventiva de existencia de carrito ya asociado al ID de usuario.
        Optional<Carrito> carritoExistente = carritoRepository.findByIdUsuario(inputDTO.getIdUsuario());
        if (carritoExistente.isPresent()) {
            // 3a. Si existe el usuario, pero ya tiene carrito asociado, se retorna carrito existente.
            log.info("El usuario ID: {} ya posee el carrito ID: {}. Retornando existente.",
                    inputDTO.getIdUsuario(), carritoExistente.get().getIdCarrito());
            return mapper.toDTO(carritoExistente.get());
        }

        // 3b. Si existe el usuario y no tiene carrito asociado, se crea el nuevo registro de carrito.
        Carrito nuevoCarrito = Carrito.builder()
                .idUsuario(inputDTO.getIdUsuario())
                .build();

        Carrito guardado = carritoRepository.save(nuevoCarrito);
        log.info("Nuevo carrito creado exitosamente con ID: {} para el usuario ID: {}",
                guardado.getIdCarrito(), inputDTO.getIdUsuario());

        return mapper.toDTO(guardado);
    }

    /**
     * Elimina físicamente un carrito y sus detalles de la base de datos.
     */
    @Transactional(rollbackFor = Exception.class)
    public boolean eliminar(Integer id) {
        log.debug("Intentando eliminar el carrito ID: {}", id);
        if (carritoRepository.existsById(id)) {
            carritoRepository.deleteById(id);
            log.info("Carrito ID: {} eliminado correctamente", id);
            return true;
        }
        log.warn("No se pudo eliminar: El carrito ID: {} no existe", id);
        return false;
    }

    /**
     * Agrega un producto al carrito especificado.
     * Si el ítem existe, incrementa cantidad. Si no, congela el precio remoto desde ms-productos.
     */
    @Transactional(rollbackFor = Exception.class)
    public void agregarItem(Integer idCarrito, CarritoDetalleInputDTO itemDTO) {
        log.debug("Agregando producto ID: {} al carrito ID: {}", itemDTO.getIdProducto(), idCarrito);

        Carrito carrito = carritoRepository.findById(idCarrito)
                .orElseThrow(() -> {
                    log.warn("Intento fallido de agregar ítem: Carrito ID: {} no encontrado", idCarrito);
                    return new IllegalArgumentException("Carrito no encontrado");
                });

        // 1. Consultar ms-productos para validar existencia y stock
        ProductoResponseDTO producto;
        try {
            log.debug("Consultando ms-productos para el producto ID: {}", itemDTO.getIdProducto());
            producto = productoClient.obtenerPorId(itemDTO.getIdProducto());
        } catch (Exception e) {
            log.error("Fallo de comunicación con ms-productos al consultar ID: {}", itemDTO.getIdProducto(), e);
            throw new RuntimeException("Error al comunicarse con el servicio de productos", e);
        }

        if (producto == null) {
            log.warn("El producto ID: {} no existe en el catálogo", itemDTO.getIdProducto());
            throw new IllegalArgumentException("El producto no existe");
        }

        Optional<CarritoDetalle> existente = detalleRepository
                .findByCarritoIdCarritoAndIdProducto(idCarrito, itemDTO.getIdProducto());

        if (existente.isPresent()) {
            CarritoDetalle item = existente.get();
            int nuevaCantidad = item.getCantidad() + itemDTO.getCantidad();

            // 2a. Validación preventiva de stock para actualización sumatoria
            if (producto.getStock() < nuevaCantidad) {
                log.warn("Stock insuficiente. Solicitado: {}, Disponible: {}", nuevaCantidad, producto.getStock());
                throw new IllegalArgumentException("No hay stock suficiente. Stock disponible: " + producto.getStock());
            }

            item.setCantidad(nuevaCantidad);
            detalleRepository.save(item);
            log.debug("Producto ya existía en el carrito. Nueva cantidad: {}", item.getCantidad());
        } else {
            // 2b. Validación preventiva de stock para nuevo ingreso
            if (producto.getStock() < itemDTO.getCantidad()) {
                log.warn("Stock insuficiente. Solicitado: {}, Disponible: {}", itemDTO.getCantidad(), producto.getStock());
                throw new IllegalArgumentException("No hay stock suficiente. Stock disponible: " + producto.getStock());
            }

            CarritoDetalle nuevoDetalle = CarritoDetalle.builder()
                    .carrito(carrito)
                    .idProducto(itemDTO.getIdProducto())
                    .cantidad(itemDTO.getCantidad())
                    .precioUnitario(producto.getPrecio()) // Congela el precio
                    .build();

            detalleRepository.save(nuevoDetalle);
            log.info("Nuevo producto ID: {} agregado al carrito ID: {} con precio congelado de ${}",
                    itemDTO.getIdProducto(), idCarrito, producto.getPrecio());
        }

//        carrito.setFechaActualizacion(LocalDateTime.now());
        carritoRepository.refrescarFechaActualizacion(idCarrito);
        carritoRepository.save(carrito);
    }

    /**
     * Modifica la cantidad de un ítem en el carrito.
     * Si la cantidad es 0, delega en la eliminación del producto.
     */
    @Transactional(rollbackFor = Exception.class)
    public void actualizarCantidad(Integer idCarrito, Integer idProducto, Integer cantidad) {
        log.debug("Actualizando cantidad a {} para el producto ID: {} en el carrito ID: {}", cantidad, idProducto, idCarrito);

        if (cantidad < 0) {
            log.warn("Intento de actualizar con una cantidad negativa ({}) en el carrito ID: {}", cantidad, idCarrito);
            throw new IllegalArgumentException("La cantidad no puede ser negativa");
        }

        if (cantidad == 0) {
            log.info("Cantidad recibida es 0. Redirigiendo a eliminación del producto ID: {} en el carrito ID: {}", idProducto, idCarrito);
            eliminarItem(idCarrito, idProducto);
            return;
        }

        CarritoDetalle item = detalleRepository.findByCarritoIdCarritoAndIdProducto(idCarrito, idProducto)
                .orElseThrow(() -> {
                    log.warn("Intento de actualizar cantidad de un ítem inexistente (Producto: {}, Carrito: {})", idProducto, idCarrito);
                    return new IllegalArgumentException("Ítem no encontrado en el carrito");
                });

        // 1. Consultar ms-productos para validar el stock disponible
        ProductoResponseDTO producto;
        try {
            producto = productoClient.obtenerPorId(idProducto);
        } catch (Exception e) {
            log.error("Fallo de comunicación con ms-productos al consultar ID: {}", idProducto, e);
            throw new RuntimeException("Error al comunicarse con el servicio de productos", e);
        }

        // 2. Validación preventiva
        if (producto.getStock() < cantidad) {
            log.warn("Stock insuficiente para actualización. Solicitado: {}, Disponible: {}", cantidad, producto.getStock());
            throw new IllegalArgumentException("No hay stock suficiente para actualizar. Stock disponible: " + producto.getStock());
        }

        item.setCantidad(cantidad);
        detalleRepository.save(item);
        log.info("Cantidad actualizada correctamente en el carrito ID: {}", idCarrito);
    }

    /**
     * Remueve un ítem del carrito.
     */
    @Transactional(rollbackFor = Exception.class)
    public void eliminarItem(Integer idCarrito, Integer idProducto) {
        log.debug("Intentando eliminar producto ID: {} del carrito ID: {}", idProducto, idCarrito);

        CarritoDetalle item = detalleRepository.findByCarritoIdCarritoAndIdProducto(idCarrito, idProducto)
                .orElseThrow(() -> {
                    log.warn("No se puede eliminar: Producto ID: {} no está en el carrito ID: {}", idProducto, idCarrito);
                    return new IllegalArgumentException("Ítem no encontrado en el carrito");
                });

        detalleRepository.delete(item);
        log.info("Producto ID: {} eliminado exitosamente del carrito ID: {}", idProducto, idCarrito);
    }

    /**
     * Vacía un carrito de usuario. Consumido por ms-ventas luego de concretar una compra exitosa.
     */
    @Transactional(rollbackFor = Exception.class)
    public void vaciarCarritoPorUsuario(Integer idUsuario) {
        log.info("Iniciando proceso para vaciar el carrito del usuario ID: {}", idUsuario);

        // Usamos findByIdUsuario que es el méto.do que ya tienes en tu repositorio
        Optional<Carrito> carritoOpt = carritoRepository.findByIdUsuario(idUsuario);

        if (carritoOpt.isPresent()) {
            Carrito carrito = carritoOpt.get();

            log.info("Carrito ID: {} encontrado con {} detalles. Procediendo a vaciarlo.",
                    carrito.getIdCarrito(), carrito.getDetalles().size());

            // Limpiamos la colección. Gracias a orphanRemoval=true, Hibernate ejecutará los DELETE automáticamente.
            carrito.getDetalles().clear();

            carritoRepository.save(carrito);

            log.info("El carrito del usuario ID: {} fue vaciado exitosamente.", idUsuario);
        } else {
            log.warn("No se encontró ningún carrito para el usuario ID: {}. No se requirió acción.", idUsuario);
        }
    }
}