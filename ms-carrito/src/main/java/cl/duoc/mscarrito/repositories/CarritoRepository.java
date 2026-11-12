package cl.duoc.mscarrito.repositories;

import cl.duoc.mscarrito.models.Carrito;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface CarritoRepository extends JpaRepository<Carrito, Integer> {
    Optional<Carrito> findByIdUsuario(Integer idUsuario);

    //Borra carritos a las 3:00 a.m. local.
    void deleteByFechaActualizacionBefore(LocalDateTime limite);

    Optional<Carrito> findByUsuarioId(Integer idUsuario);
}