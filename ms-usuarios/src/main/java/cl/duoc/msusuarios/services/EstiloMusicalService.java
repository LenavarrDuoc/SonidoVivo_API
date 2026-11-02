package cl.duoc.msusuarios.services;

import cl.duoc.msusuarios.models.EstiloMusical;
import cl.duoc.msusuarios.repositories.EstiloMusicalRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class EstiloMusicalService {

    private final EstiloMusicalRepository estiloMusicalRepository;

    public List<EstiloMusical> obtenerTodos() {
        return estiloMusicalRepository.findAll();
    }

    public Optional<EstiloMusical> obtenerPorId(Integer id) {
        return estiloMusicalRepository.findById(id);
    }

    public EstiloMusical guardar(EstiloMusical estilo) {
        return estiloMusicalRepository.save(estilo);
    }

    public Optional<EstiloMusical> actualizar(Integer id, EstiloMusical estiloDetalles) {
        return estiloMusicalRepository.findById(id).map(estiloExistente -> {
            estiloExistente.setNombreEstilo(estiloDetalles.getNombreEstilo());
            return estiloMusicalRepository.save(estiloExistente);
        });
    }

    public boolean eliminar(Integer id) {
        if (estiloMusicalRepository.existsById(id)) {
            estiloMusicalRepository.deleteById(id);
            return true;
        }
        return false;
    }
}