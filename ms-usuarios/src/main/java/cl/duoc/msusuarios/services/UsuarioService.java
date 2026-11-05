package cl.duoc.msusuarios.services;

import cl.duoc.msusuarios.models.Usuario;
import cl.duoc.msusuarios.repositories.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;

    public List<Usuario> obtenerTodos() {
        return usuarioRepository.findAll();
    }

    public Optional<Usuario> obtenerPorId(Integer id) {
        return usuarioRepository.findById(id);
    }

    @Transactional(rollbackFor = Exception.class)
    public Usuario guardar(Usuario usuario) {
        return usuarioRepository.save(usuario);
    }

    @Transactional(rollbackFor = Exception.class)
    public Optional<Usuario> actualizar(Integer id, Usuario usuarioDetalles) {
        return usuarioRepository.findById(id).map(u -> {
            u.setRun(usuarioDetalles.getRun());
            u.setPnombre(usuarioDetalles.getPnombre());
            u.setSnombre(usuarioDetalles.getSnombre());
            u.setApaterno(usuarioDetalles.getApaterno());
            u.setAmaterno(usuarioDetalles.getAmaterno());
            u.setCorreo(usuarioDetalles.getCorreo());
            u.setPasswordHash(usuarioDetalles.getPasswordHash());
            u.setFechaNacimiento(usuarioDetalles.getFechaNacimiento());
            u.setDireccion(usuarioDetalles.getDireccion());
            u.setComuna(usuarioDetalles.getComuna());
            u.setRol(usuarioDetalles.getRol());
            u.setEstiloMusical(usuarioDetalles.getEstiloMusical());
            u.setCategoriaInstrumento(usuarioDetalles.getCategoriaInstrumento());
            return usuarioRepository.save(u);
        });
    }

    @Transactional(rollbackFor = Exception.class)
    public boolean eliminar(Integer id) {
        if (usuarioRepository.existsById(id)) {
            usuarioRepository.deleteById(id);
            return true;
        }
        return false;
    }
}