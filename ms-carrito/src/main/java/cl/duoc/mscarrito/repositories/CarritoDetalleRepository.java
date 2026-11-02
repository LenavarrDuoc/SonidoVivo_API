package cl.duoc.mscarrito.repositories;

import cl.duoc.mscarrito.models.CarritoDetalle;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CarritoDetalleRepository extends JpaRepository<CarritoDetalle, Integer> {
    List<CarritoDetalle> findByCarritoIdCarrito(Integer idCarrito);
    Optional<CarritoDetalle> findByCarritoIdCarritoAndIdProducto(Integer idCarrito, Integer idProducto);
    void deleteByCarritoIdCarrito(Integer idCarrito);
}