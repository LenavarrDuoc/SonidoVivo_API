package cl.duoc.msusuarios.services;

import cl.duoc.msusuarios.models.CategoriaInstrumento;
import cl.duoc.msusuarios.repositories.CategoriaInstrumentoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CategoriaInstrumentoService {

    private final CategoriaInstrumentoRepository categoriaInstrumentoRepository;

    public List<CategoriaInstrumento> obtenerTodos() {
        return categoriaInstrumentoRepository.findAll();
    }

    public Optional<CategoriaInstrumento> obtenerPorId(Integer id) {
        return categoriaInstrumentoRepository.findById(id);
    }

    @Transactional(rollbackFor = Exception.class)
    public CategoriaInstrumento guardar(CategoriaInstrumento categoria) {
        return categoriaInstrumentoRepository.save(categoria);
    }

    @Transactional(rollbackFor = Exception.class)
    public Optional<CategoriaInstrumento> actualizar(Integer id, CategoriaInstrumento categoriaDetalles) {
        return categoriaInstrumentoRepository.findById(id).map(categoriaExistente -> {
            categoriaExistente.setNombreCategoriaInst(categoriaDetalles.getNombreCategoriaInst());
            return categoriaInstrumentoRepository.save(categoriaExistente);
        });
    }

    @Transactional(rollbackFor = Exception.class)
    public boolean eliminar(Integer id) {
        if (categoriaInstrumentoRepository.existsById(id)) {
            categoriaInstrumentoRepository.deleteById(id);
            return true;
        }
        return false;
    }
}