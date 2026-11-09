package cl.duoc.msusuarios.services;

import cl.duoc.msusuarios.dtos.CategoriaInstrumentoInputDTO;
import cl.duoc.msusuarios.dtos.CategoriaInstrumentoResponseDTO;
import cl.duoc.msusuarios.dtos.CategoriaInstrumentoUpdateDTO;
import cl.duoc.msusuarios.mappers.CategoriaInstrumentoMapper;
import cl.duoc.msusuarios.models.CategoriaInstrumento;
import cl.duoc.msusuarios.repositories.CategoriaInstrumentoRepository;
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
public class CategoriaInstrumentoService {

    private final CategoriaInstrumentoRepository categoriaInstrumentoRepository;
    private final CategoriaInstrumentoMapper mapper;

    public List<CategoriaInstrumentoResponseDTO> obtenerTodos() {
        log.info("Obteniendo la lista completa de categorías de instrumentos");
        return categoriaInstrumentoRepository.findAll().stream()
                .map(mapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    public Optional<CategoriaInstrumentoResponseDTO> obtenerPorId(Integer id) {
        log.info("Buscando categoría de instrumento por ID: {}", id);
        return categoriaInstrumentoRepository.findById(id)
                .map(mapper::toResponseDTO);
    }

    @Transactional(rollbackFor = Exception.class)
    public CategoriaInstrumentoResponseDTO guardar(CategoriaInstrumentoInputDTO inputDTO) {
        log.info("Iniciando persistencia de nueva categoría de instrumento");

        CategoriaInstrumento categoria = mapper.toEntity(inputDTO);
        CategoriaInstrumento categoriaGuardada = categoriaInstrumentoRepository.save(categoria);

        log.info("Categoría de instrumento persistida exitosamente con ID: {}", categoriaGuardada.getIdCategoriaInst());
        return mapper.toResponseDTO(categoriaGuardada);
    }

    @Transactional(rollbackFor = Exception.class)
    public Optional<CategoriaInstrumentoResponseDTO> actualizar(Integer id, CategoriaInstrumentoUpdateDTO updateDTO) {
        log.info("Buscando categoría de instrumento ID: {} para actualizar", id);

        return categoriaInstrumentoRepository.findById(id).map(categoria -> {
            categoria.setNombreCategoriaInst(updateDTO.getNombreCategoriaInst());
            CategoriaInstrumento categoriaActualizada = categoriaInstrumentoRepository.save(categoria);

            log.info("Categoría de instrumento ID: {} actualizada exitosamente", categoriaActualizada.getIdCategoriaInst());
            return mapper.toResponseDTO(categoriaActualizada);
        });
    }

    @Transactional(rollbackFor = Exception.class)
    public boolean eliminar(Integer id) {
        log.info("Verificando existencia de la categoría de instrumento ID: {} para eliminación", id);

        if (categoriaInstrumentoRepository.existsById(id)) {
            categoriaInstrumentoRepository.deleteById(id);
            log.info("Categoría de instrumento ID: {} eliminada exitosamente", id);
            return true;
        }

        log.warn("Imposible eliminar. La categoría de instrumento ID: {} no existe", id);
        return false;
    }
}