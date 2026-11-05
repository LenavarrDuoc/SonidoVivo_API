package cl.duoc.msusuarios.services;

import cl.duoc.msusuarios.models.Rol;
import cl.duoc.msusuarios.repositories.RolRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RolService {

    private final RolRepository rolRepository;

    public List<Rol> obtenerTodos() {
        return rolRepository.findAll();
    }

    public Optional<Rol> obtenerPorId(Integer id) {
        return rolRepository.findById(id);
    }

    @Transactional(rollbackFor = Exception.class)
    public Rol guardar(Rol rol) {
        return rolRepository.save(rol);
    }

    @Transactional(rollbackFor = Exception.class)
    public Optional<Rol> actualizar(Integer id, Rol rolDetalles) {
        return rolRepository.findById(id).map(rolExistente -> {
            rolExistente.setNombreRol(rolDetalles.getNombreRol());
            return rolRepository.save(rolExistente);
        });
    }

    @Transactional(rollbackFor = Exception.class)
    public boolean eliminar(Integer id) {
        if (rolRepository.existsById(id)) {
            rolRepository.deleteById(id);
            return true;
        }
        return false;
    }
}