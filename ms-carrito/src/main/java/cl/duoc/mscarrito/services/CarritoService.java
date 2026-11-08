package cl.duoc.mscarrito.services;

import cl.duoc.mscarrito.clients.ProductoClient;
import cl.duoc.mscarrito.dto.CarritoDTO;
import cl.duoc.mscarrito.dto.ProductoDTO;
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

    public List<CarritoDTO> obtenerTodosDTO() {
        log.debug("Obteniendo todos los carritos (formato DTO)");
        List<CarritoDTO> dtos = new ArrayList<>();
        for (Carrito c : carritoRepository.findAll()) {
            dtos.add(mapper.toDTO(c));
        }
        return dtos;
    }

    public CarritoDTO obtenerPorIdDTO(Integer id) {
        log.debug("Buscando carrito por ID: {} (formato DTO)", id);
        Carrito c = carritoRepository.findById(id).orElse(null);
        if (c == null) log.warn("Carrito con ID: {} no fue encontrado", id);
        return mapper.toDTO(c);
    }

    public CarritoDTO obtenerPorIdUsuarioDTO(Integer idUsuario) {
        log.debug("Buscando carrito por ID de Usuario: {} (formato DTO)", idUsuario);
        Carrito c = carritoRepository.findByIdUsuario(idUsuario).orElse(null);
        if (c == null) log.warn("Carrito para el usuario ID: {} no fue encontrado", idUsuario);
        return mapper.toDTO(c);
    }

    public List<Carrito> obtenerTodos() {
        log.debug("Obteniendo todos los carritos (entidad nativa)");
        return carritoRepository.findAll();
    }

    public Optional<Carrito> obtenerPorId(Integer id) {
        log.debug("Buscando carrito por ID: {} (entidad nativa)", id);
        return carritoRepository.findById(id);
    }

    public Optional<Carrito> obtenerPorIdUsuario(Integer idUsuario) {
        log.debug("Buscando carrito por ID de Usuario: {} (entidad nativa)", idUsuario);
        return carritoRepository.findByIdUsuario(idUsuario);
    }

    @Transactional(rollbackFor = Exception.class)
    public Carrito guardar(Carrito carrito) {
        log.info("Guardando nuevo carrito para el usuario ID: {}", carrito.getIdUsuario());
        return carritoRepository.save(carrito);
    }

    @Transactional(rollbackFor = Exception.class)
    public Optional<Carrito> actualizar(Integer id, Carrito carritoDetalles) {
        log.debug("Iniciando actualización del carrito ID: {}", id);
        return carritoRepository.findById(id).map(c -> {
            c.setIdUsuario(carritoDetalles.getIdUsuario());
            c.setFechaActualizacion(LocalDateTime.now());
            Carrito actualizado = carritoRepository.save(c);
            log.info("Carrito ID: {} actualizado correctamente", id);
            return actualizado;
        });
    }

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

    @Transactional(rollbackFor = Exception.class)
    public void agregarItem(Integer idCarrito, CarritoDetalle nuevoDetalle) {
        log.debug("Agregando producto ID: {} al carrito ID: {}", nuevoDetalle.getIdProducto(), idCarrito);

        Carrito carrito = carritoRepository.findById(idCarrito)
                .orElseThrow(() -> {
                    log.warn("Intento fallido de agregar ítem: Carrito ID: {} no encontrado", idCarrito);
                    return new IllegalArgumentException("Carrito no encontrado");
                });

        Optional<CarritoDetalle> existente = detalleRepository
                .findByCarritoIdCarritoAndIdProducto(idCarrito, nuevoDetalle.getIdProducto());

        if (existente.isPresent()) {
            CarritoDetalle item = existente.get();
            item.setCantidad(item.getCantidad() + nuevoDetalle.getCantidad());
            detalleRepository.save(item);
            log.debug("Producto ya existía en el carrito. Nueva cantidad: {}", item.getCantidad());
        } else {
            nuevoDetalle.setCarrito(carrito);

            ProductoDTO producto;
            try {
                log.debug("Consultando ms-productos para el producto ID: {}", nuevoDetalle.getIdProducto());
                producto = productoClient.obtenerProductoPorId(nuevoDetalle.getIdProducto());
            } catch (Exception e) {
                // Capturamos la excepción de Feign para registrar el log.error
                log.error("Fallo de comunicación con ms-productos al consultar ID: {}", nuevoDetalle.getIdProducto(), e);
                throw new RuntimeException("Error al comunicarse con el servicio de productos", e);
            }

            if (producto == null) {
                log.warn("El producto ID: {} no existe en el catálogo", nuevoDetalle.getIdProducto());
                throw new IllegalArgumentException("El producto no existe");
            }

            nuevoDetalle.setPrecioUnitario(producto.getPrecio());
            detalleRepository.save(nuevoDetalle);
            log.info("Nuevo producto ID: {} agregado al carrito ID: {} con precio congelado de ${}",
                    nuevoDetalle.getIdProducto(), idCarrito, producto.getPrecio());
        }

        carrito.setFechaActualizacion(LocalDateTime.now());
        carritoRepository.save(carrito);
    }

    @Transactional(rollbackFor = Exception.class)
    public void actualizarCantidad(Integer idCarrito, Integer idProducto, Integer cantidad) {
        log.debug("Actualizando cantidad a {} para el producto ID: {} en el carrito ID: {}", cantidad, idProducto, idCarrito);

        CarritoDetalle item = detalleRepository.findByCarritoIdCarritoAndIdProducto(idCarrito, idProducto)
                .orElseThrow(() -> {
                    log.warn("Intento de actualizar cantidad de un ítem inexistente (Producto: {}, Carrito: {})", idProducto, idCarrito);
                    return new IllegalArgumentException("Ítem no encontrado en el carrito");
                });

        if (cantidad <= 0) {
            log.info("Cantidad menor o igual a 0. Eliminando producto ID: {} del carrito ID: {}", idProducto, idCarrito);
            detalleRepository.delete(item);
        } else {
            item.setCantidad(cantidad);
            detalleRepository.save(item);
            log.info("Cantidad actualizada correctamente en el carrito ID: {}", idCarrito);
        }
    }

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
}