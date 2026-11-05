package cl.duoc.mscarrito.services;

import cl.duoc.mscarrito.models.Carrito;
import cl.duoc.mscarrito.repositories.CarritoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CarritoService {

    private final CarritoRepository carritoRepository;

    public List<Carrito> obtenerTodos() {
        return carritoRepository.findAll();
    }

    public Optional<Carrito> obtenerPorId(Integer id) {
        return carritoRepository.findById(id);
    }

    public Optional<Carrito> obtenerPorIdUsuario(Integer idUsuario) {
        return carritoRepository.findByIdUsuario(idUsuario);
    }

    @Transactional(rollbackFor = Exception.class)
    public Carrito guardar(Carrito carrito) {
        return carritoRepository.save(carrito);
    }

    @Transactional(rollbackFor = Exception.class)
    public Optional<Carrito> actualizar(Integer id, Carrito carritoDetalles) {
        return carritoRepository.findById(id).map(c -> {
            c.setIdUsuario(carritoDetalles.getIdUsuario());
            return carritoRepository.save(c);
        });
    }

    @Transactional(rollbackFor = Exception.class)
    public boolean eliminar(Integer id) {
        if (carritoRepository.existsById(id)) {
            carritoRepository.deleteById(id);
            return true;
        }
        return false;
    }
}