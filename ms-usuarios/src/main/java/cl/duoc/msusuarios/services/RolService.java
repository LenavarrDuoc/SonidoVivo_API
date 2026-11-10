package cl.duoc.msusuarios.services;

import cl.duoc.msusuarios.dtos.RolInputDTO;
import cl.duoc.msusuarios.dtos.RolResponseDTO;
import cl.duoc.msusuarios.dtos.RolUpdateDTO;
import cl.duoc.msusuarios.mappers.RolMapper;
import cl.duoc.msusuarios.models.Rol;
import cl.duoc.msusuarios.repositories.RolRepository;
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
public class RolService {

    private final RolRepository rolRepository;
    private final RolMapper mapper;

    public List<RolResponseDTO> obtenerTodos() {
        log.info("Obteniendo la lista completa de roles");
        return rolRepository.findAll().stream()
                .map(mapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    public Optional<RolResponseDTO> obtenerPorId(Integer id) {
        log.info("Buscando rol por ID: {}", id);
        return rolRepository.findById(id)
                .map(mapper::toResponseDTO);
    }

    @Transactional(rollbackFor = Exception.class)
    public RolResponseDTO guardar(RolInputDTO inputDTO) {
        log.info("Iniciando persistencia de nuevo rol");

        Rol rol = mapper.toEntity(inputDTO);
        Rol rolGuardado = rolRepository.save(rol);

        log.info("Rol persistido exitosamente con ID: {}", rolGuardado.getIdRol());
        return mapper.toResponseDTO(rolGuardado);
    }

    @Transactional(rollbackFor = Exception.class)
    public Optional<RolResponseDTO> actualizar(Integer id, RolUpdateDTO updateDTO) {
        log.info("Buscando rol ID: {} para actualizar", id);

        return rolRepository.findById(id).map(rol -> {
            rol.setNombreRol(updateDTO.getNombreRol());
            Rol rolActualizado = rolRepository.save(rol);

            log.info("Rol ID: {} actualizado exitosamente", rolActualizado.getIdRol());
            return mapper.toResponseDTO(rolActualizado);
        });
    }

    @Transactional(rollbackFor = Exception.class)
    public boolean eliminar(Integer id) {
        log.info("Verificando existencia del rol ID: {} para eliminación", id);

        if (rolRepository.existsById(id)) {
            rolRepository.deleteById(id);
            log.info("Rol ID: {} eliminado exitosamente", id);
            return true;
        }

        log.warn("Imposible eliminar. El rol ID: {} no existe", id);
        return false;
    }
}