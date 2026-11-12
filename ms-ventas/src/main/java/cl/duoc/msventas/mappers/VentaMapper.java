package cl.duoc.msventas.mappers;

import cl.duoc.msventas.clients.ProductoClient;
import cl.duoc.msventas.clients.UsuarioClient;
import cl.duoc.msventas.dto.*;
import cl.duoc.msventas.models.Venta;
import cl.duoc.msventas.models.VentaDetalle;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class VentaMapper {

    private final UsuarioClient usuarioClient;
    private final ProductoClient productoClient;
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    public VentaResponseDTO toDTO(Venta venta) {
        log.info("Mapeando Venta ID: {} a VentaResponseDTO", venta.getIdVenta());

        // 1. Obtener info del usuario mediante Feign
        UsuarioResponseDTO usuarioInfo = null;
        try {
            usuarioInfo = usuarioClient.obtenerPorId(venta.getIdUsuario());
        } catch (Exception e) {
            log.error("Error al obtener información del usuario ID: {} - {}", venta.getIdUsuario(), e.getMessage());
        }

        // 2. Mapear detalles e info de productos
        List<VentaDetalleResponseDTO> itemsDTO = new ArrayList<>();
        if (venta.getDetalles() != null) {
            for (VentaDetalle detalle : venta.getDetalles()) {
                ProductoResponseDTO productoInfo = null;
                try {
                    productoInfo = productoClient.obtenerPorId(detalle.getIdProducto());
                } catch (Exception e) {
                    log.error("Error al obtener información del producto ID: {} - {}", detalle.getIdProducto(), e.getMessage());
                }

                itemsDTO.add(VentaDetalleResponseDTO.builder()
                        .idDetalle(detalle.getIdDetalle())
                        .idProducto(detalle.getIdProducto())
                        .precioUnitario(detalle.getPrecioUnitario())
                        .cantidad(detalle.getCantidad())
                        .subtotalLinea(detalle.getSubtotalLinea())
                        .productoInfo(productoInfo)
                        .build());
            }
        }

        // 3. Formatear Fecha para React
        String fechaFormateada = venta.getFechaVenta() != null
                ? venta.getFechaVenta().format(FORMATTER)
                : "Fecha no disponible";

        return VentaResponseDTO.builder()
                .idVenta(venta.getIdVenta())
                .codigoSeguimiento(venta.getCodigoSeguimiento())
                .idUsuario(venta.getIdUsuario())
                .subtotal(venta.getSubtotal())
                .iva(venta.getIva())
                .total(venta.getTotal())
                .estadoEnvio(venta.getEstadoEnvio())
                .fechaVenta(fechaFormateada)
                .usuarioInfo(usuarioInfo)
                .items(itemsDTO)
                .build();
    }
}