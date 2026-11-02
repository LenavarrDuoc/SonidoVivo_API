package cl.duoc.msproductos.repositories;

import cl.duoc.msproductos.models.Producto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductoRepository extends JpaRepository<Producto, Integer> {
    List<Producto> findByActivoTrue();
    List<Producto> findByCategoriaProductoIdCategoriaProd(Integer idCategoriaProd);
}