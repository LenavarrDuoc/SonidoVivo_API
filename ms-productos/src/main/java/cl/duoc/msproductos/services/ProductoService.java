package cl.duoc.msproductos.services;

import cl.duoc.msproductos.dto.ProductoDTO;
import cl.duoc.msproductos.mapper.ProductoMapper;
import cl.duoc.msproductos.models.Producto;
import cl.duoc.msproductos.repositories.CategoriaProductoRepository;
import cl.duoc.msproductos.repositories.ProductoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProductoService {

    @Autowired
    private ProductoRepository productoRepository;

    @Autowired
    private ProductoMapper mapper;

    public List<ProductoDTO> obtenerTodos() {
        List<ProductoDTO> productosDTO = new ArrayList<>();

        for (Producto producto : productoRepository.findAll()) {
            ProductoDTO productoDTO = mapper.toDTO(producto);
            productosDTO.add(productoDTO);
        }

        return productosDTO;
    }

    public List<ProductoDTO> obtenerActivos() {
        List<ProductoDTO> productosDTO = new ArrayList<>();

        for (Producto producto : productoRepository.findByActivoTrue()) {
            ProductoDTO productoDTO = mapper.toDTO(producto);
            productosDTO.add(productoDTO);
        }

        return productosDTO;
    }

    public ProductoDTO obtenerPorId(Integer id) {
        Producto producto = productoRepository.findById(id).orElse(null);
        return mapper.toDTO(producto);
    }

    @Transactional(rollbackFor = Exception.class)
    public Producto guardar(Producto producto) {
        return productoRepository.save(producto);
    }

    @Transactional(rollbackFor = Exception.class)
    public Optional<Producto> actualizar(Integer id, Producto producto) {
        return productoRepository.findById(id).map(prod -> {
            prod.setNombre(producto.getNombre());
            prod.setDescripcion(producto.getDescripcion());
            prod.setPrecio(producto.getPrecio());
            prod.setStock(producto.getStock());
            prod.setImagenUri(producto.getImagenUri());
            prod.setActivo(producto.getActivo());
            prod.setCategoriaProducto(producto.getCategoriaProducto());
            return productoRepository.save(prod);
        });
    }

    @Transactional(rollbackFor = Exception.class)
    public boolean eliminar(Integer id) {
        if (productoRepository.existsById(id)) {
            productoRepository.deleteById(id);
            return true;
        }
        return false;
    }
}