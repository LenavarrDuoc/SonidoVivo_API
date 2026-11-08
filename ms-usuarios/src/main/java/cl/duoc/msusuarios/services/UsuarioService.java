package cl.duoc.msusuarios.services;

import cl.duoc.msusuarios.dtos.LoginRequestDTO;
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

    @Transactional(rollbackFor = Exception.class)
    public UsuarioResponseDTO guardar(UsuarioInputDTO dto) {
        log.info("Iniciando guardado de nuevo usuario");

        // Validación de mayoría de edad (18 años)
        validarMayoriaEdad(dto.getFechaNacimiento());

        if (usuarioRepository.findByCorreo(dto.getCorreo()).isPresent()) {
            log.error("Fallo al guardar: Intento de registro con un correo ya existente");
            throw new IllegalArgumentException("Ya existe una cuenta registrada con este correo electrónico");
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

        // AQUI ESTÁ EL CAMBIO: Encriptamos la clave y sobreescribimos la que el Mapper puso en texto plano
        usuario.setPasswordHash(passwordEncoder.encode(dto.getPassword()));

        Usuario usuarioGuardado = usuarioRepository.save(usuario);
        log.info("Nuevo usuario guardado exitosamente con ID interno {}", usuarioGuardado.getIdUsuario());
        return usuarioMapper.toResponseDTO(usuarioGuardado);
    }

    @Transactional(rollbackFor = Exception.class)
    public Optional<UsuarioResponseDTO> actualizar(Integer id, UsuarioInputDTO dto) {
        log.info("Iniciando actualización de usuario ID: {}", id);

        validarMayoriaEdad(dto.getFechaNacimiento());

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

            // AQUI ESTÁ EL CAMBIO: Si viene una nueva clave en el DTO, la encriptamos.
            // Si viene nula o vacía, la entidad conservará el hash que ya tenía.
            if (dto.getPassword() != null && !dto.getPassword().isBlank()) {
                u.setPasswordHash(passwordEncoder.encode(dto.getPassword()));
            }

            u.setFechaNacimiento(dto.getFechaNacimiento());
            u.setDireccion(dto.getDireccion());
            u.setComuna(dto.getComuna());

            Usuario usuarioActualizado = usuarioRepository.save(u);
            log.info("Usuario ID {} actualizado exitosamente", id);
            return usuarioMapper.toResponseDTO(usuarioActualizado);
        });
    }

    public boolean existstByCorreo(String correo) {
        log.info("Consultando disponibilidad de un correo electrónico en el sistema");
        return usuarioRepository.existsByCorreo(correo);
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

    // Método de validación adicional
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