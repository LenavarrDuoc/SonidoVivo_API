package cl.duoc.msventas.services;

import cl.duoc.msventas.models.VentaDetalle;
import cl.duoc.msventas.repositories.VentaDetalleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class VentaDetalleService {

    private final VentaDetalleRepository ventaDetalleRepository;

    public List<VentaDetalle> obtenerTodos() {
        log.info("Consultando todos los detalles de venta en la base de datos.");
        List<VentaDetalle> detalles = ventaDetalleRepository.findAll();
        log.info("Se han recuperado {} detalles de venta en total.", detalles.size());
        return detalles;
    }

    public List<VentaDetalle> obtenerPorVentaId(Integer idVenta) {
        log.info("Consultando los detalles asociados a la Venta ID: {}", idVenta);
        List<VentaDetalle> detalles = ventaDetalleRepository.findByVentaIdVenta(idVenta);

        if (detalles.isEmpty()) {
            log.warn("No se encontraron detalles para la Venta ID: {}. Esto podría indicar un problema de integridad si la venta existe.", idVenta);
        } else {
            log.info("Se recuperaron {} detalles para la Venta ID: {}", detalles.size(), idVenta);
        }

        return detalles;
    }

    public Optional<VentaDetalle> obtenerPorId(Integer id) {
        log.info("Consultando detalle de venta específico por ID: {}", id);
        Optional<VentaDetalle> detalle = ventaDetalleRepository.findById(id);

        if (detalle.isPresent()) {
            log.info("Detalle de venta ID: {} encontrado exitosamente.", id);
        } else {
            log.warn("No se encontró el detalle de venta con ID: {}", id);
        }

        return detalle;
    }
}