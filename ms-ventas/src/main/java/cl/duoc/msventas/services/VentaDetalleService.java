package cl.duoc.msventas.services;

import cl.duoc.msventas.models.VentaDetalle;
import cl.duoc.msventas.repositories.VentaDetalleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class VentaDetalleService {

    private final VentaDetalleRepository ventaDetalleRepository;

    public List<VentaDetalle> obtenerTodos() {
        return ventaDetalleRepository.findAll();
    }

    public List<VentaDetalle> obtenerPorVentaId(Integer idVenta) {
        return ventaDetalleRepository.findByVentaIdVenta(idVenta);
    }

    public Optional<VentaDetalle> obtenerPorId(Integer id) {
        return ventaDetalleRepository.findById(id);
    }

    public VentaDetalle guardar(VentaDetalle detalle) {
        return ventaDetalleRepository.save(detalle);
    }

    public Optional<VentaDetalle> actualizar(Integer id, VentaDetalle detalleActualizado) {
        return ventaDetalleRepository.findById(id).map(d -> {
            d.setVenta(detalleActualizado.getVenta());
            d.setIdProducto(detalleActualizado.getIdProducto());
            d.setPrecioUnitario(detalleActualizado.getPrecioUnitario());
            d.setCantidad(detalleActualizado.getCantidad());
            d.setSubtotalLinea(detalleActualizado.getSubtotalLinea());
            return ventaDetalleRepository.save(d);
        });
    }

    public boolean eliminar(Integer id) {
        if (ventaDetalleRepository.existsById(id)) {
            ventaDetalleRepository.deleteById(id);
            return true;
        }
        return false;
    }
}