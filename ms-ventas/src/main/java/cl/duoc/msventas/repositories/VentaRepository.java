package cl.duoc.msventas.repositories;

import cl.duoc.msventas.models.Venta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface VentaRepository extends JpaRepository<Venta, Integer> {
    Optional<Venta> findByCodigoSeguimiento(String codigoSeguimiento);
    List<Venta> findByIdUsuario(Integer idUsuario);
}