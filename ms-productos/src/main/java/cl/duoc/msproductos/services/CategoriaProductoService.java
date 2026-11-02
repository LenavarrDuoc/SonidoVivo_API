package cl.duoc.msproductos.services;

import cl.duoc.msproductos.models.CategoriaProducto;
import cl.duoc.msproductos.repositories.CategoriaProductoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CategoriaProductoService {

    private final CategoriaProductoRepository categoriaProductoRepository;

    public List<CategoriaProducto> obtenerTodos() {
        return categoriaProductoRepository.findAll();
    }

    public Optional<CategoriaProducto> obtenerPorId(Integer id) {
        return categoriaProductoRepository.findById(id);
    }

    public CategoriaProducto guardar(CategoriaProducto categoria) {
        return categoriaProductoRepository.save(categoria);
    }

    public Optional<CategoriaProducto> actualizar(Integer id, CategoriaProducto categoriaDetalles) {
        return categoriaProductoRepository.findById(id).map(cat -> {
            cat.setNombreCategoriaProd(categoriaDetalles.getNombreCategoriaProd());
            return categoriaProductoRepository.save(cat);
        });
    }

    public boolean eliminar(Integer id) {
        if (categoriaProductoRepository.existsById(id)) {
            categoriaProductoRepository.deleteById(id);
            return true;
        }
        return false;
    }
}