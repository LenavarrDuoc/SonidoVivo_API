package cl.duoc.msusuarios.services;

import cl.duoc.msusuarios.dtos.*;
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
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder; // NUEVO IMPORT
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.Period;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final EstiloMusicalRepository estiloMusicalRepository;
    private final CategoriaInstrumentoRepository categoriaInstrumentoRepository;
    private final UsuarioMapper usuarioMapper;
    private final PasswordEncoder passwordEncoder; // NUEVA INYECCIÓN PARA BCRYPT

    // Los Logs no guardan datos sensibles sobre usuarios.
    public List<UsuarioResponseDTO> obtenerTodos() {
        log.info("Consultando todos los usuarios en la base de datos");
        return usuarioRepository.findAll()
                .stream()
                .map(usuarioMapper::toResponseDTO)
                .toList();
    }

    public Optional<UsuarioResponseDTO> obtenerPorId(Integer id) {
        log.info("Consultando usuario por ID: {}", id);
        return usuarioRepository.findById(id)
                .map(usuarioMapper::toResponseDTO);
    }

    public boolean existsByCorreo(String correo) {
        log.info("Consultando disponibilidad de un correo electrónico en el sistema");
        return usuarioRepository.existsByCorreo(correo);
    }

    @Transactional(rollbackFor = Exception.class)
    public UsuarioResponseDTO guardar(UsuarioInputDTO dto) {
        log.info("Iniciando guardado de nuevo usuario");

        // Validación de mayoría de edad (18 años)
        validarMayoriaEdad(dto.getFechaNacimiento());

        // Validación de unicidad de Correo
        if (usuarioRepository.existsByCorreo(dto.getCorreo())) {
            log.error("Fallo al guardar: Intento de registro con un correo ya existente: {}", dto.getCorreo());
            throw new IllegalArgumentException("Ya existe una cuenta registrada con este correo electrónico");
        }


        // Validación de unicidad de RUN
        if (usuarioRepository.existsByRun(dto.getRun())) {
            log.error("Fallo al guardar: Intento de registro con un RUN ya existente: {}", dto.getRun());
            throw new IllegalArgumentException("Ya existe una cuenta registrada con este RUN");
        }

        Rol rol = rolRepository.findById(dto.getIdRol())
                .orElseThrow(() -> {
                    log.error("Fallo al guardar: Rol ID {} no encontrado", dto.getIdRol());
                    return new IllegalArgumentException("El Rol indicado no existe.");
                });

        EstiloMusical estilo = dto.getIdEstilo() != null
                ? estiloMusicalRepository.findById(dto.getIdEstilo()).orElse(null) : null;

        CategoriaInstrumento categoriaInst = dto.getIdCategoriaInst() != null
                ? categoriaInstrumentoRepository.findById(dto.getIdCategoriaInst()).orElse(null) : null;

        Usuario usuario = usuarioMapper.toEntity(dto, rol, estilo, categoriaInst);

        // Encriptación de contraseña
        usuario.setPasswordHash(passwordEncoder.encode(dto.getPassword()));

        Usuario usuarioGuardado = usuarioRepository.save(usuario);
        log.info("Nuevo usuario guardado exitosamente con ID interno {}", usuarioGuardado.getIdUsuario());
        return usuarioMapper.toResponseDTO(usuarioGuardado);
    }

    @Transactional(rollbackFor = Exception.class)
    public Optional<UsuarioResponseDTO> actualizar(Integer id, UsuarioUpdateDTO dto) {
        log.info("Iniciando actualización de perfil para usuario ID: {}", id);

        validarMayoriaEdad(dto.getFechaNacimiento());

        Usuario usuarioExistente = usuarioRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado con ID: " + id));

        // Validación de correo: solo consultamos la BD si el correo que viene en el DTO es distinto al actual
        if (!usuarioExistente.getCorreo().equalsIgnoreCase(dto.getCorreo())) {
            if (usuarioRepository.existsByCorreo(dto.getCorreo())) {
                log.error("Fallo al actualizar: El correo {} ya pertenece a otro usuario", dto.getCorreo());
                throw new IllegalArgumentException("El correo electrónico ya está registrado por otro usuario.");
            }
        }

        // Validación de RUN: solo consultamos la BD si el RUN que viene en el DTO es distinto al actual
        if (!usuarioExistente.getRun().equalsIgnoreCase(dto.getRun())) {
            if (usuarioRepository.existsByRun(dto.getRun())) {
                log.error("Fallo al actualizar: El RUN {} ya pertenece a otro usuario", dto.getRun());
                throw new IllegalArgumentException("El RUN ya está registrado por otro usuario.");
            }
        }

        if (dto.getIdRol() != null) {
            Rol rol = rolRepository.findById(dto.getIdRol())
                    .orElseThrow(() -> new IllegalArgumentException("El Rol indicado no existe."));
            usuarioExistente.setRol(rol);
        }

        if (dto.getIdEstilo() != null) {
            EstiloMusical estilo = estiloMusicalRepository.findById(dto.getIdEstilo()).orElse(null);
            usuarioExistente.setEstiloMusical(estilo);
        } else {
            usuarioExistente.setEstiloMusical(null);
        }

        if (dto.getIdCategoriaInst() != null) {
            CategoriaInstrumento cat = categoriaInstrumentoRepository.findById(dto.getIdCategoriaInst()).orElse(null);
            usuarioExistente.setCategoriaInstrumento(cat);
        } else {
            usuarioExistente.setCategoriaInstrumento(null);
        }

        usuarioExistente.setRun(dto.getRun());
        usuarioExistente.setPnombre(dto.getPnombre());
        usuarioExistente.setSnombre(dto.getSnombre());
        usuarioExistente.setApaterno(dto.getApaterno());
        usuarioExistente.setAmaterno(dto.getAmaterno());
        usuarioExistente.setCorreo(dto.getCorreo());
        usuarioExistente.setFechaNacimiento(dto.getFechaNacimiento());
        usuarioExistente.setDireccion(dto.getDireccion());
        usuarioExistente.setComuna(dto.getComuna());

        // La contraseña permanece intacta, no hay riesgo de sobreescritura

        Usuario usuarioActualizado = usuarioRepository.save(usuarioExistente);
        log.info("Perfil de usuario ID {} actualizado exitosamente", id);
        return Optional.of(usuarioMapper.toResponseDTO(usuarioActualizado));
    }

    @Transactional(rollbackFor = Exception.class)
    public boolean actualizarPassword(Integer id, UpdatePasswordDTO dto) {
        log.info("Iniciando cambio de contraseña para usuario ID: {}", id);

        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado con ID: " + id));

        // 1. Validar que la contraseña actual ingresada coincida con el hash de la DB
        if (!passwordEncoder.matches(dto.getPasswordActual(), usuario.getPasswordHash())) {
            log.warn("Fallo al cambiar contraseña para usuario ID {}: Contraseña actual incorrecta", id);
            throw new IllegalArgumentException("La contraseña actual es incorrecta.");
        }

        // 2. Encriptar y actualizar con la nueva contraseña
        usuario.setPasswordHash(passwordEncoder.encode(dto.getNuevaPassword()));
        usuarioRepository.save(usuario);
        log.info("Contraseña actualizada exitosamente para usuario ID: {}", id);

        return true;
    }

    @Transactional(rollbackFor = Exception.class)
    public boolean eliminar(Integer id) {
        log.info("Iniciando proceso de eliminación para usuario ID: {}", id);
        if (usuarioRepository.existsById(id)) {
            usuarioRepository.deleteById(id);
            log.info("Usuario ID {} eliminado exitosamente", id);
            return true;
        }
        log.warn("Usuario ID {} no encontrado para eliminación", id);
        return false;
    }

    // Méto.do de validación adicional
    private void validarMayoriaEdad(LocalDate fechaNacimiento) {
        if (fechaNacimiento != null) {
            int edad = Period.between(fechaNacimiento, LocalDate.now()).getYears();
            if (edad < 18) {
                log.warn("Validación fallida: Usuario menor de edad ({} años)", edad);
                throw new IllegalArgumentException("Debe ser mayor de edad (18 años) para registrarse.");
            }
        }
    }

    //Autenticación de credenciales Login:
    public Optional<UsuarioResponseDTO> autenticarUsuario(LoginRequestDTO loginDto) {
        log.info("Intento de inicio de sesión para el correo provisto");

        // 1. Buscar al usuario por correo
        Optional<Usuario> usuarioOpt = usuarioRepository.findByCorreo(loginDto.getCorreo());

        if (usuarioOpt.isEmpty()) {
            log.warn("Login fallido: Credenciales no válidas para intento de login con correo: {}", loginDto.getCorreo());
            //Siempre poner el mismo mensaje de inválido sea por contraseña o por correo fallido para no dar pistas en logs sobre qué dato sí coincidió.
            return Optional.empty(); // O lanzar una excepción de credenciales inválidas
        }

        Usuario usuarioDb = usuarioOpt.get();

        // 2. MAGIA DE BCRYPT: Compara el texto plano (frontend) con el hash+salt (base de datos)
        boolean credencialesValidas = passwordEncoder.matches(
                loginDto.getPassword(), // Lo que digitó el usuario ahora
                usuarioDb.getPasswordHash() // El super-string de 60 caracteres de la DB
        );

        if (credencialesValidas) {
            log.info("Login exitoso para usuario ID: {}", usuarioDb.getIdUsuario());
            //Siempre poner el mismo mensaje de inválido sea por contraseña o por correo fallido para no dar pistas en logs sobre qué dato sí coincidió.
            return Optional.of(usuarioMapper.toResponseDTO(usuarioDb));
        } else {
            log.warn("Login fallido: Credenciales no válidas. para intento de login con correo: {}", loginDto.getCorreo());
            return Optional.empty(); // O lanzar una excepción de credenciales inválidas
        }
    }
}