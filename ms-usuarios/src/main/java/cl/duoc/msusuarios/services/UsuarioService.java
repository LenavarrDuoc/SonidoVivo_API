package cl.duoc.msusuarios.services;

import cl.duoc.msusuarios.dtos.UsuarioInputDTO;
import cl.duoc.msusuarios.dtos.UsuarioResponseDTO;
import cl.duoc.msusuarios.mappers.UsuarioMapper;
import cl.duoc.msusuarios.models.CategoriaInstrumento;
import cl.duoc.msusuarios.models.EstiloMusical;
import cl.duoc.msusuarios.models.Rol;
import cl.duoc.msusuarios.models.Usuario;
import cl.duoc.msusuarios.repositories.CategoriaInstrumentoRepository;
import cl.duoc.msusuarios.repositories.EstiloMusicalRepository;
import cl.duoc.msusuarios.repositories.RolRepository;
import cl.duoc.msusuarios.repositories.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final EstiloMusicalRepository estiloMusicalRepository;
    private final CategoriaInstrumentoRepository categoriaInstrumentoRepository;
    private final UsuarioMapper usuarioMapper;

    public List<UsuarioResponseDTO> obtenerTodos() {
        return usuarioRepository.findAll()
                .stream()
                .map(usuarioMapper::toResponseDTO)
                .toList();
    }

    public Optional<UsuarioResponseDTO> obtenerPorId(Integer id) {
        return usuarioRepository.findById(id)
                .map(usuarioMapper::toResponseDTO);
    }

    @Transactional(rollbackFor = Exception.class)
    public UsuarioResponseDTO guardar(UsuarioInputDTO dto) {
        // En un caso de uso real en la nube, aquí podrías verificar usuarioRepository.existsByRun(dto.getRun()) para retornar un error limpio sin chocar con la base de datos.

        Rol rol = rolRepository.findById(dto.getIdRol())
                .orElseThrow(() -> new IllegalArgumentException("El Rol indicado no existe."));

        EstiloMusical estilo = dto.getIdEstilo() != null
                ? estiloMusicalRepository.findById(dto.getIdEstilo()).orElse(null) : null;

        CategoriaInstrumento categoriaInst = dto.getIdCategoriaInst() != null
                ? categoriaInstrumentoRepository.findById(dto.getIdCategoriaInst()).orElse(null) : null;

        Usuario usuario = usuarioMapper.toEntity(dto, rol, estilo, categoriaInst);
        Usuario usuarioGuardado = usuarioRepository.save(usuario);
        return usuarioMapper.toResponseDTO(usuarioGuardado);
    }

    @Transactional(rollbackFor = Exception.class)
    public Optional<UsuarioResponseDTO> actualizar(Integer id, UsuarioInputDTO dto) {
        // Usamos findById para obtener la entidad persistida (Persistent Context) y hacer Dirty Checking
        return usuarioRepository.findById(id).map(u -> {
            if (dto.getIdRol() != null) {
                Rol rol = rolRepository.findById(dto.getIdRol())
                        .orElseThrow(() -> new IllegalArgumentException("El Rol indicado no existe."));
                u.setRol(rol);
            }

            if (dto.getIdEstilo() != null) {
                EstiloMusical estilo = estiloMusicalRepository.findById(dto.getIdEstilo()).orElse(null);
                u.setEstiloMusical(estilo);
            } else {
                u.setEstiloMusical(null);
            }

            if (dto.getIdCategoriaInst() != null) {
                CategoriaInstrumento cat = categoriaInstrumentoRepository.findById(dto.getIdCategoriaInst()).orElse(null);
                u.setCategoriaInstrumento(cat);
            } else {
                u.setCategoriaInstrumento(null);
            }

            u.setRun(dto.getRun());
            u.setPnombre(dto.getPnombre());
            u.setSnombre(dto.getSnombre());
            u.setApaterno(dto.getApaterno());
            u.setAmaterno(dto.getAmaterno());
            u.setCorreo(dto.getCorreo());
            if (dto.getPasswordHash() != null && !dto.getPasswordHash().isBlank()) {
                u.setPasswordHash(dto.getPasswordHash());
            }
            u.setFechaNacimiento(dto.getFechaNacimiento());
            u.setDireccion(dto.getDireccion());
            u.setComuna(dto.getComuna());

            // Al estar ya atada al contexto, save() se traduce en un UPDATE eficiente
            Usuario usuarioActualizado = usuarioRepository.save(u);
            return usuarioMapper.toResponseDTO(usuarioActualizado);
        });
    }

    // Méto-do ligero para ver validación de correo (React corrobora formulario en tiempo real)
    public boolean existstByCorreo(String correo) {
        return usuarioRepository.existsByCorreo(correo);
    }

    @Transactional(rollbackFor = Exception.class)
    public boolean eliminar(Integer id) {
        // Aquí SÍ es excelente práctica usar existsById para no saturar memoria con findById
        if (usuarioRepository.existsById(id)) {
            usuarioRepository.deleteById(id);
            return true;
        }
        return false;
    }
}