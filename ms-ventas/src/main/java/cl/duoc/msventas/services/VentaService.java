package cl.duoc.msventas.services;

import cl.duoc.msventas.models.Venta;
import cl.duoc.msventas.repositories.VentaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class VentaService {

    private final VentaRepository ventaRepository;

    public List<Venta> obtenerTodos() {
        return ventaRepository.findAll();
    }

    public Optional<Venta> obtenerPorId(Integer id) {
        return ventaRepository.findById(id);
    }

    public Optional<Venta> obtenerPorCodigoSeguimiento(String codigoSeguimiento) {
        return ventaRepository.findByCodigoSeguimiento(codigoSeguimiento);
    }

    public List<Venta> obtenerPorIdUsuario(Integer idUsuario) {
        return ventaRepository.findByIdUsuario(idUsuario);
    }

    @Transactional(rollbackFor = Exception.class)
    public Venta guardar(Venta venta) {
        return ventaRepository.save(venta);
    }

    @Transactional(rollbackFor = Exception.class)
    public Optional<Venta> actualizar(Integer id, Venta ventaDetalles) {
        return ventaRepository.findById(id).map(v -> {
            v.setCodigoSeguimiento(ventaDetalles.getCodigoSeguimiento());
            v.setIdUsuario(ventaDetalles.getIdUsuario());
            v.setSubtotal(ventaDetalles.getSubtotal());
            v.setIva(ventaDetalles.getIva());
            v.setTotal(ventaDetalles.getTotal());
            v.setEstadoEnvio(ventaDetalles.getEstadoEnvio());
            return ventaRepository.save(v);
        });
    }

    @Transactional(rollbackFor = Exception.class)
    public boolean eliminar(Integer id) {
        if (ventaRepository.existsById(id)) {
            ventaRepository.deleteById(id);
            return true;
        }
        return false;
    }
}