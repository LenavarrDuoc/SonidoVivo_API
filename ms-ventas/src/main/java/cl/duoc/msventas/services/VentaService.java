package cl.duoc.msventas.services;

import cl.duoc.msventas.clients.CarritoClient;
import cl.duoc.msventas.clients.ProductoClient;
import cl.duoc.msventas.dto.*;
import cl.duoc.msventas.mappers.VentaMapper;
import cl.duoc.msventas.models.Venta;
import cl.duoc.msventas.models.VentaDetalle;
import cl.duoc.msventas.repositories.VentaRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class VentaService {

    private final VentaRepository ventaRepository;
    private final VentaMapper ventaMapper;
    private final ProductoClient productoClient;
    private final CarritoClient carritoClient;

    // --- MÉTODOS DE LECTURA (Devuelven DTOs para el Front) ---

    public List<VentaResponseDTO> obtenerTodosDTO() {
        return ventaRepository.findAll().stream()
                .map(ventaMapper::toDTO)
                .collect(Collectors.toList());
    }

    public Optional<VentaResponseDTO> obtenerPorIdDTO(Integer id) {
        return ventaRepository.findById(id).map(ventaMapper::toDTO);
    }

    public Optional<VentaResponseDTO> obtenerPorCodigoSeguimientoDTO(String codigo) {
        return ventaRepository.findByCodigoSeguimiento(codigo).map(ventaMapper::toDTO);
    }

    public List<VentaResponseDTO> obtenerPorIdUsuarioDTO(Integer idUsuario) {
        return ventaRepository.findByIdUsuario(idUsuario).stream()
                .map(ventaMapper::toDTO)
                .collect(Collectors.toList());
    }

    // --- MÉTODOS DE ESCRITURA ---

    @Transactional(rollbackFor = Exception.class)
    public VentaResponseDTO crearVenta(VentaRequestDTO request) {
        log.info("Iniciando creación de venta orquestada para usuario ID: {}", request.getIdUsuario());

        // 1. Obtener el carrito desde ms-carrito
        log.info("Consultando ms-carrito para obtener los detalles de compra del usuario ID: {}", request.getIdUsuario());
        CarritoResponseDTO carrito;
        try {
            carrito = carritoClient.obtenerPorIdUsuario(request.getIdUsuario());
        } catch (Exception e) {
            log.error("Fallo de comunicación al obtener el carrito del usuario {}.", request.getIdUsuario(), e);
            throw new IllegalStateException("No se pudo obtener la información del carrito.");
        }

        // Validación usando getItems() basado en CarritoResponseDTO
        if (carrito == null || carrito.getItems() == null || carrito.getItems().isEmpty()) {
            throw new IllegalStateException("El carrito está vacío o no existe para el usuario ID: " + request.getIdUsuario());
        }

        List<CarritoDetalleResponseDTO> itemsDescontados = new ArrayList<>();

        // 2 & 4. Validar y Descontar Stock con Rollback manual
        for (CarritoDetalleResponseDTO item : carrito.getItems()) {
            try {
                log.info("Intentando descontar stock ({}) para el producto ID: {}", item.getCantidad(), item.getIdProducto());
                // Ajuste de stock en negativo para descontar
                ProductoStockUpdateDTO ajuste = new ProductoStockUpdateDTO(-item.getCantidad());
                productoClient.ajustarStock(item.getIdProducto(), ajuste);
                itemsDescontados.add(item);
                log.info("Stock descontado exitosamente para el producto ID: {}", item.getIdProducto());
            } catch (Exception e) { // Se sirve de función revertirStock al final del archivo.
                log.error("Fallo al descontar stock del producto {}. Iniciando rollback de los productos anteriores...", item.getIdProducto());
                Map<Integer, Integer> productosARevertir = itemsDescontados.stream()
                        .collect(Collectors.toMap(
                                CarritoDetalleResponseDTO::getIdProducto,
                                CarritoDetalleResponseDTO::getCantidad,
                                Integer::sum // Por si un producto viniera repetido en líneas distintas
                        ));
                revertirStock(productosARevertir);
                throw new IllegalStateException("Quiebre de stock al procesar el producto ID: " + item.getIdProducto() + ". Se restauraron los stocks previos y se canceló la venta.");
            }
        }

        // 3. Crear Entidad Venta y Detalles
        Venta venta = new Venta();
        venta.setIdUsuario(request.getIdUsuario());
        venta.setCodigoSeguimiento("VTA-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        venta.setEstadoEnvio("Registrado");
        venta.setFechaVenta(LocalDateTime.now());

        // Asignar totales calculados ya desde ms-carrito
        venta.setSubtotal(carrito.getSubtotal());
        venta.setIva(carrito.getIva());
        venta.setTotal(carrito.getTotal());

        // Procesar los detalles desde carrito.getItems() y asignar item.getSubtotal()
        List<VentaDetalle> detalles = carrito.getItems().stream().map(item ->
                VentaDetalle.builder()
                        .venta(venta)
                        .idProducto(item.getIdProducto())
                        .precioUnitario(item.getPrecioUnitario())
                        .cantidad(item.getCantidad())
                        .subtotalLinea(item.getSubtotal()) // CORRECCIÓN AQUÍ
                        .build()
        ).collect(Collectors.toList());

        venta.setDetalles(detalles);

        // 4. Guardar Venta en BD (cascade se encarga de guardar los detalles)
        log.info("Guardando Venta en BD [Total: {}, IVA: {}, Neto: {}]", venta.getTotal(), venta.getIva(), venta.getSubtotal());
        Venta ventaGuardada = ventaRepository.save(venta);
        log.info("Venta guardada exitosamente con ID: {} y Código: {}", ventaGuardada.getIdVenta(), ventaGuardada.getCodigoSeguimiento());

        // 5. Limpiar Carrito post-venta exitosa
        try {
            log.info("Venta concretada. Iniciando vaciado del carrito para el usuario ID: {}", request.getIdUsuario());
            carritoClient.vaciarCarrito(request.getIdUsuario());
            log.info("Carrito vaciado exitosamente.");
        } catch (Exception e) {
            log.warn("La venta se completó (Venta ID: {}), pero falló el vaciado del carrito para el usuario {}. Esto requerirá intervención o el carrito se sobreescribirá en su próxima compra.", ventaGuardada.getIdVenta(), request.getIdUsuario());
        }

        return ventaMapper.toDTO(ventaGuardada);
    }

    // Nuevo méto.do para actualizar estados logísticos
    @Transactional(rollbackFor = Exception.class)
    public VentaResponseDTO actualizarEstado(Integer id, VentaUpdateDTO updateDTO) {
        log.info("Actualizando estado de la venta ID: {} a '{}'", id, updateDTO.getEstadoEnvio());
        Venta venta = ventaRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Venta no encontrada con ID: " + id));

        String estadoNormalizado = switch (updateDTO.getEstadoEnvio().trim().toLowerCase()) {
            case "registrado" -> "Registrado";
            case "en proceso" -> "En Proceso";
            case "enviado"    -> "Enviado";
            case "entregado"  -> "Entregado";
            default -> throw new IllegalStateException("Estado no válido: " + updateDTO.getEstadoEnvio());
        };

        venta.setEstadoEnvio(estadoNormalizado);
        Venta ventaActualizada = ventaRepository.save(venta);

        return ventaMapper.toDTO(ventaActualizada);
    }

    @Transactional(rollbackFor = Exception.class)
    public boolean eliminar(Integer id) {
        Optional<Venta> ventaOpt = ventaRepository.findById(id);

        if (ventaOpt.isPresent()) {
            Venta venta = ventaOpt.get();
            // Se sirve de función revertirStock al final del archivo.
            if (venta.getDetalles() != null && !venta.getDetalles().isEmpty()) {
                log.info("Iniciando restitución de stock para la Venta ID: {}", id);
                Map<Integer, Integer> productosARevertir = venta.getDetalles().stream()
                        .collect(Collectors.toMap(
                                VentaDetalle::getIdProducto,
                                VentaDetalle::getCantidad,
                                Integer::sum
                        ));
                revertirStock(productosARevertir);
            }

            ventaRepository.deleteById(id);
            log.info("Venta ID: {} y sus detalles fueron eliminados exitosamente.", id);
            return true;
        }

        log.warn("Intento de eliminar Venta ID: {} fallido. No existe.", id);
        return false;
    }

    // --- MÉTO.DO PRIVADO DE COMPENSACIÓN (ROLLBACK DE STOCK). Solo se invoca dentro de la clase para métodos Crear y Eliminar venta. ---
    private void revertirStock(Map<Integer, Integer> productosCantidades) {
        productosCantidades.forEach((idProducto, cantidad) -> {
            try {
                ProductoStockUpdateDTO ajuste = new ProductoStockUpdateDTO(cantidad);
                productoClient.ajustarStock(idProducto, ajuste);
                log.info("Stock revertido (+{}) exitosamente para producto ID: {}", cantidad, idProducto);
            } catch (Exception ex) {
                log.error("ERROR CRÍTICO: No se pudo revertir el stock del producto {}. Requiere intervención manual en ms-productos.", idProducto, ex);
            }
        });
    }
}