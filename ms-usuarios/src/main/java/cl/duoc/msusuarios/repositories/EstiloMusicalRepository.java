package cl.duoc.msusuarios.repositories;

import cl.duoc.msusuarios.models.EstiloMusical;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface EstiloMusicalRepository extends JpaRepository<EstiloMusical, Integer> {
}