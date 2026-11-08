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
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Slf4j // Agregado SLF4J para registrar posibles fallos de comunicación en el mapper
@Component
@RequiredArgsConstructor
public class CarritoMapper {

    private final UsuarioClient usuarioClient;
    private final ProductoClient productoClient;
    //Se inyecta valor de IVA desde application.properties para que, en caso de alterarse variable, se haga fuera de código.
    @Value("${negocio.impuestos.iva:0.19}")
    private double tasaIva;

    public CarritoDTO toDTO(Carrito carrito) {
        if (carrito == null) {
            return null;
        }

        // 1. Consumo remoto a ms-usuarios (Sincronizado con UsuarioResponseDTO)
        UsuarioDTO usuarioDTO = null;
        try {
            usuarioDTO = usuarioClient.obtenerUsuarioPorId(carrito.getIdUsuario());
        } catch (Exception e) {
            log.warn("No se pudo obtener información del usuario ID: {} desde ms-usuarios", carrito.getIdUsuario());
        }

        // 2. Mapeo de items y cálculos usando el precio histórico (congelado)
        List<CarritoDetalleDTO> itemsDTO = new ArrayList<>();
        int acumuladorTotal = 0;
        int cantidadTotalItems = 0;

        if (carrito.getDetalles() != null) {
            for (CarritoDetalle detalle : carrito.getDetalles()) {

                // Consultamos ms-productos SOLO para info visual (nombre, categoría, etc.)
                ProductoDTO productoDTO = null;
                try {
                    productoDTO = productoClient.obtenerProductoPorId(detalle.getIdProducto());
                } catch (Exception e) {
                    log.warn("No se pudo obtener información del producto ID: {} desde ms-productos", detalle.getIdProducto());
                }

                // CÁLCULO FINANCIERO: Usamos el precio unitario guardado en base de datos, NO el de ms-productos
                // Se asume que getPrecioUnitario() nunca es null porque es "nullable = false" en BD.
                int precioUnitario = detalle.getPrecioUnitario() != null ? detalle.getPrecioUnitario() : 0;
                int subtotalLinea = precioUnitario * detalle.getCantidad();

                acumuladorTotal += subtotalLinea;
                cantidadTotalItems += detalle.getCantidad();

                itemsDTO.add(CarritoDetalleDTO.builder()
                        .idCarritoItem(detalle.getIdCarritoItem())
                        .idProducto(detalle.getIdProducto())
                        .cantidad(detalle.getCantidad())
                        .precioUnitario(precioUnitario) // Agregado al builder
                        .subtotal(subtotalLinea)
                        .productoInfo(productoDTO)
                        .build());
            }
        }

        // 3. Cálculos financieros (Desglose de IVA 19% en Chile)
        int total = acumuladorTotal;
        double factorImpuesto = 1.0 + tasaIva;
        int subtotalNeto = (int) Math.round(total / factorImpuesto);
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