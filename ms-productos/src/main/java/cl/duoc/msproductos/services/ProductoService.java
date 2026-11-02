package cl.duoc.msproductos.services;

import cl.duoc.msproductos.models.Producto;
import cl.duoc.msproductos.repositories.ProductoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ProductoService {

    private final ProductoRepository productoRepository;

    public List<Producto> obtenerTodos() {
        return productoRepository.findAll();
    }

    public List<Producto> obtenerActivos() {
        return productoRepository.findByActivoTrue();
    }

    public Optional<Producto> obtenerPorId(Integer id) {
        return productoRepository.findById(id);
    }

    public Producto guardar(Producto producto) {
        return productoRepository.save(producto);
    }

    public Optional<Producto> actualizar(Integer id, Producto productoDetalles) {
        return productoRepository.findById(id).map(prod -> {
            prod.setNombre(productoDetalles.getNombre());
            prod.setDescripcion(productoDetalles.getDescripcion());
            prod.setPrecio(productoDetalles.getPrecio());
            prod.setStock(productoDetalles.getStock());
            prod.setImagenUrl(productoDetalles.getImagenUrl());
            prod.setActivo(productoDetalles.getActivo());
            prod.setCategoriaProducto(productoDetalles.getCategoriaProducto());
            return productoRepository.save(prod);
        });
    }

    public boolean eliminar(Integer id) {
        if (productoRepository.existsById(id)) {
            productoRepository.deleteById(id);
            return true;
        }
        return false;
    }
}