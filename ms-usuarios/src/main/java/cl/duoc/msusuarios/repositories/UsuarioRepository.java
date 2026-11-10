package cl.duoc.msusuarios.repositories;

import cl.duoc.msusuarios.models.Usuario;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Integer> {
    Optional<Usuario> findByRun(String run);
    Optional<Usuario> findByCorreo(String correo);
    // Agrega esta firma en tu interfaz repositorio
    boolean existsByCorreo(String correo);
    boolean existsByRun(String run);
}