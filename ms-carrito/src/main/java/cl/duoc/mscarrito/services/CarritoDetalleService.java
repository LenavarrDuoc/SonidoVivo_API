package cl.duoc.mscarrito.services;

import cl.duoc.mscarrito.models.CarritoDetalle;
import cl.duoc.mscarrito.repositories.CarritoDetalleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CarritoDetalleService {

    private final CarritoDetalleRepository carritoDetalleRepository;

    public List<CarritoDetalle> obtenerTodos() {
        return carritoDetalleRepository.findAll();
    }

    public List<CarritoDetalle> obtenerPorCarritoId(Integer idCarrito) {
        return carritoDetalleRepository.findByCarritoIdCarrito(idCarrito);
    }

    public Optional<CarritoDetalle> obtenerPorId(Integer id) {
        return carritoDetalleRepository.findById(id);
    }

    public CarritoDetalle guardar(CarritoDetalle detalle) {
        return carritoDetalleRepository.save(detalle);
    }

    public Optional<CarritoDetalle> actualizar(Integer id, CarritoDetalle detalleActualizado) {
        return carritoDetalleRepository.findById(id).map(d -> {
            d.setCantidad(detalleActualizado.getCantidad());
            d.setIdProducto(detalleActualizado.getIdProducto());
            d.setCarrito(detalleActualizado.getCarrito());
            return carritoDetalleRepository.save(d);
        });
    }

    public boolean eliminar(Integer id) {
        if (carritoDetalleRepository.existsById(id)) {
            carritoDetalleRepository.deleteById(id);
            return true;
        }
        return false;
    }
}