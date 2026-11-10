package cl.duoc.msproductos.services;

import cl.duoc.msproductos.dto.CategoriaProductoInputDTO;
import cl.duoc.msproductos.dto.CategoriaProductoResponseDTO;
import cl.duoc.msproductos.dto.CategoriaProductoUpdateDTO;
import cl.duoc.msproductos.mapper.CategoriaProductoMapper;
import cl.duoc.msproductos.models.CategoriaProducto;
import cl.duoc.msproductos.repositories.CategoriaProductoRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CategoriaProductoService {

    private final CategoriaProductoRepository categoriaProductoRepository;
    private final CategoriaProductoMapper mapper;

    public List<CategoriaProductoResponseDTO> obtenerTodos() {
        log.info("Obteniendo la lista completa de categorías de productos");
        return categoriaProductoRepository.findAll().stream()
                .map(mapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    public Optional<CategoriaProductoResponseDTO> obtenerPorId(Integer id) {
        log.info("Buscando categoría de producto por ID: {}", id);
        return categoriaProductoRepository.findById(id)
                .map(mapper::toResponseDTO);
    }

    @Transactional(rollbackFor = Exception.class)
    public CategoriaProductoResponseDTO guardar(CategoriaProductoInputDTO inputDTO) {
        log.info("Iniciando persistencia de nueva categoría de producto");

        CategoriaProducto categoria = mapper.toEntity(inputDTO);
        CategoriaProducto categoriaGuardada = categoriaProductoRepository.save(categoria);

        log.info("Categoría persistida exitosamente con ID: {}", categoriaGuardada.getIdCategoriaProd());
        return mapper.toResponseDTO(categoriaGuardada);
    }

    @Transactional(rollbackFor = Exception.class)
    public Optional<CategoriaProductoResponseDTO> actualizar(Integer id, CategoriaProductoUpdateDTO updateDTO) {
        log.info("Buscando categoría ID: {} para actualizar", id);

        return categoriaProductoRepository.findById(id).map(cat -> {
            cat.setNombreCategoriaProd(updateDTO.getNombreCategoriaProd());
            CategoriaProducto categoriaActualizada = categoriaProductoRepository.save(cat);

            log.info("Categoría ID: {} actualizada exitosamente", categoriaActualizada.getIdCategoriaProd());
            return mapper.toResponseDTO(categoriaActualizada);
        });
    }

    @Transactional(rollbackFor = Exception.class)
    public boolean eliminar(Integer id) {
        log.info("Verificando existencia de la categoría ID: {} para eliminación", id);

        if (categoriaProductoRepository.existsById(id)) {
            categoriaProductoRepository.deleteById(id);
            log.info("Categoría ID: {} eliminada exitosamente", id);
            return true;
        }

        log.warn("Imposible eliminar. La categoría ID: {} no existe", id);
        return false;
    }
}