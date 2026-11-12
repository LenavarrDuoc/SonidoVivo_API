package cl.duoc.mscarrito.repositories;

import cl.duoc.mscarrito.models.Carrito;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface CarritoRepository extends JpaRepository<Carrito, Integer> {
    Optional<Carrito> findByIdUsuario(Integer idUsuario);

    //Borra carritos a las 3:00 a.m. local.
    void deleteByFechaActualizacionBefore(LocalDateTime limite);

    // Renueva fecha_actualizacion en MySQL cuando cambian ítems en CARRITO_DETALLE
    @Modifying
    @Query(value = "UPDATE CARRITOS SET fecha_actualizacion = NOW() WHERE id_carrito = :idCarrito", nativeQuery = true)
    void refrescarFechaActualizacion(@Param("idCarrito") Integer idCarrito);
}