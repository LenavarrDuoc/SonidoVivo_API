package cl.duoc.msventas.services;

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
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class VentaService {

    private final VentaRepository ventaRepository;
    private final VentaMapper ventaMapper;
    private final ProductoClient productoClient;
    private double tasaIva;

    // --- MÉTODOS DE LECTURA (Devuelven DTOs para el Front) ---

    public List<VentaDTO> obtenerTodosDTO() {
        return ventaRepository.findAll().stream()
                .map(ventaMapper::toDTO)
                .collect(Collectors.toList());
    }

    public Optional<VentaDTO> obtenerPorIdDTO(Integer id) {
        return ventaRepository.findById(id).map(ventaMapper::toDTO);
    }

    public Optional<VentaDTO> obtenerPorCodigoSeguimientoDTO(String codigo) {
        return ventaRepository.findByCodigoSeguimiento(codigo).map(ventaMapper::toDTO);
    }

    public List<VentaDTO> obtenerPorIdUsuarioDTO(Integer idUsuario) {
        return ventaRepository.findByIdUsuario(idUsuario).stream()
                .map(ventaMapper::toDTO)
                .collect(Collectors.toList());
    }

    // --- MÉTODOS DE ESCRITURA ---

    @Transactional(rollbackFor = Exception.class)
    public Venta crearVenta(CrearVentaRequestDTO request) {
        log.info("Iniciando creación de venta para usuario ID: {}", request.getIdUsuario());

        Venta venta = new Venta();
        venta.setIdUsuario(request.getIdUsuario());
        // Generar un código de seguimiento único al azar (Ej: VTA-ABC123XYZ)
        venta.setCodigoSeguimiento("VTA-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        venta.setEstadoEnvio("Registrado");
        venta.setFechaVenta(LocalDateTime.now()); // Fallback en caso de que la BD no inserte correctamente

        List<VentaDetalle> detalles = new ArrayList<>();
        int totalVenta = 0;

        // 1. Recorrer los productos solicitados y consultar su precio real
        for (CrearVentaDetalleRequestDTO itemReq : request.getItems()) {
            log.info("Consultando precio real en ms-productos para el producto ID: {}", itemReq.getIdProducto());
            ProductoDTO producto;
            try {
                producto = productoClient.obtenerPorId(itemReq.getIdProducto());
            } catch (Exception e) {
                log.error("Fallo al comunicarse con ms-productos para el ID: {}", itemReq.getIdProducto());
                throw new IllegalArgumentException("No se pudo validar el producto ID: " + itemReq.getIdProducto());
            }

            if (producto == null || producto.getPrecio() == null) {
                throw new IllegalArgumentException("Producto ID " + itemReq.getIdProducto() + " no existe o no tiene precio.");
            }

            // 2. Calcular las líneas
            int precioUnitario = producto.getPrecio();
            int subtotalLinea = precioUnitario * itemReq.getCantidad();
            totalVenta += subtotalLinea;

            VentaDetalle detalle = VentaDetalle.builder()
                    .venta(venta)
                    .idProducto(itemReq.getIdProducto())
                    .precioUnitario(precioUnitario)
                    .cantidad(itemReq.getCantidad())
                    .subtotalLinea(subtotalLinea)
                    .build();

            detalles.add(detalle);
        }

        // 3. Cálculos de Impuestos (Asumiendo que el precio de catálogo ya trae el IVA del 19%)
        // Total = Monto a pagar por el cliente final
        // Neto (Subtotal sin IVA) = Total / 1.19
        // IVA = Total - Neto
        double divisorIva = 1.0 + tasaIva;
        int subtotalNeto = (int) Math.round(totalVenta / divisorIva);
        int iva = totalVenta - subtotalNeto;

        venta.setSubtotal(subtotalNeto);
        venta.setIva(iva);
        venta.setTotal(totalVenta);

        // 4. Asignamos la lista y guardamos (cascade se encarga de guardar VentaDetalle también)
        venta.setDetalles(detalles);

        log.info("Guardando Venta [Total: {}, IVA: {}, Neto: {}]", totalVenta, iva, subtotalNeto);
        return ventaRepository.save(venta);
    }

    @Transactional(rollbackFor = Exception.class)
    public boolean eliminar(Integer id) {
        if (ventaRepository.existsById(id)) {
            ventaRepository.deleteById(id);
            return true;
        }
        return false;
    }
}