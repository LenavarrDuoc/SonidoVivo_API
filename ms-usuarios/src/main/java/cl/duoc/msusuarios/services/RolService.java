package cl.duoc.msusuarios.services;

import cl.duoc.msusuarios.models.Rol;
import cl.duoc.msusuarios.repositories.RolRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class RolService {

    private final RolRepository rolRepository;

    public List<Rol> obtenerTodos() {
        return rolRepository.findAll();
    }

    public Optional<Rol> obtenerPorId(Integer id) {
        return rolRepository.findById(id);
    }

    public Rol guardar(Rol rol) {
        return rolRepository.save(rol);
    }

    public Optional<Rol> actualizar(Integer id, Rol rolDetalles) {
        return rolRepository.findById(id).map(rolExistente -> {
            rolExistente.setNombreRol(rolDetalles.getNombreRol());
            return rolRepository.save(rolExistente);
        });
    }

    public boolean eliminar(Integer id) {
        if (rolRepository.existsById(id)) {
            rolRepository.deleteById(id);
            return true;
        }
        return false;
    }
}