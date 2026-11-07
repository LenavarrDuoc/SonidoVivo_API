package cl.duoc.mscarrito.mapper;

import cl.duoc.mscarrito.clients.ProductoClient;
import cl.duoc.mscarrito.clients.UsuarioClient;
import cl.duoc.mscarrito.dto.CarritoDTO;
import cl.duoc.mscarrito.dto.CarritoDetalleDTO;
import cl.duoc.mscarrito.dto.ProductoDTO;
import cl.duoc.mscarrito.dto.UsuarioDTO;
import cl.duoc.mscarrito.models.Carrito;
import cl.duoc.mscarrito.models.CarritoDetalle;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
public class CarritoMapper {

    private final UsuarioClient usuarioClient;
    private final ProductoClient productoClient;

    public CarritoDTO toDTO(Carrito carrito) {
        if (carrito == null) {
            return null;
        }

        // 1. Consumo remoto a ms-usuarios (Sincronizado con UsuarioResponseDTO)
        UsuarioDTO usuarioDTO = null;
        try {
            usuarioDTO = usuarioClient.obtenerUsuarioPorId(carrito.getIdUsuario());
        } catch (Exception e) {
            // Si ms-usuarios no responde o el idUsuario no existe, se mantiene en null sin lanzar excepción
        }

        // 2. Consumo remoto a ms-productos para cada item
        List<CarritoDetalleDTO> itemsDTO = new ArrayList<>();
        int acumuladorTotal = 0;
        int cantidadTotalItems = 0;

        if (carrito.getDetalles() != null) {
            for (CarritoDetalle detalle : carrito.getDetalles()) {
                ProductoDTO productoDTO = null;
                try {
                    productoDTO = productoClient.obtenerProductoPorId(detalle.getIdProducto());
                } catch (Exception e) {
                    // Si ms-productos no responde, se mantiene en null sin romper el flujo
                }

                int precioUnitario = (productoDTO != null && productoDTO.getPrecio() != null) ? productoDTO.getPrecio() : 0;
                int subtotalLinea = precioUnitario * detalle.getCantidad();

                acumuladorTotal += subtotalLinea;
                cantidadTotalItems += detalle.getCantidad();

                itemsDTO.add(CarritoDetalleDTO.builder()
                        .idCarritoItem(detalle.getIdCarritoItem())
                        .idProducto(detalle.getIdProducto())
                        .cantidad(detalle.getCantidad())
                        .subtotal(subtotalLinea)
                        .productoInfo(productoDTO)
                        .build());
            }
        }

        // 3. Cálculos financieros (Desglose de IVA 19% en Chile)
        int total = acumuladorTotal;
        int subtotalNeto = (int) Math.round(total / 1.19);
        int iva = total - subtotalNeto;

        // 4. Formatear Fecha
        String fechaFormateada = "";
        if (carrito.getFechaActualizacion() != null) {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
            fechaFormateada = carrito.getFechaActualizacion().format(formatter);
        }

        return CarritoDTO.builder()
                .idCarrito(carrito.getIdCarrito())
                .idUsuario(carrito.getIdUsuario())
                .fechaActualizacion(fechaFormateada)
                .totalItems(cantidadTotalItems)
                .subtotal(subtotalNeto)
                .iva(iva)
                .total(total)
                .usuarioInfo(usuarioDTO)
                .items(itemsDTO)
                .build();
    }
}
