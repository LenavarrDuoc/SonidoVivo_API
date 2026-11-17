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
import net.datafaker.Faker;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Pruebas Unitarias - UsuarioService")
class UsuarioServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private RolRepository rolRepository;

    @Mock
    private EstiloMusicalRepository estiloMusicalRepository;

    @Mock
    private CategoriaInstrumentoRepository categoriaInstrumentoRepository;

    @Mock
    private UsuarioMapper usuarioMapper;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UsuarioService usuarioService;

    private Faker faker;

    @BeforeEach
    void setUp() {
        faker = new Faker();
    }

    private Usuario crearUsuarioEntidad(Integer id) {
        return Usuario.builder()
                .idUsuario(id)
                .run("19876543-2")
                .pnombre("Juan")
                .apaterno("Pérez")
                .correo("juan.perez@example.com")
                .passwordHash("$2a$10$hashedPassword")
                .fechaNacimiento(LocalDate.of(1995, 5, 15))
                .direccion("Av. Providencia 1234")
                .comuna("Providencia")
                .fechaRegistro(LocalDateTime.now())
                .rol(Rol.builder().idRol(2).nombreRol("ROLE_CLIENTE").build())
                .build();
    }

    private UsuarioResponseDTO crearResponseDTO(Integer id) {
        return UsuarioResponseDTO.builder()
                .idUsuario(id)
                .run("19876543-2")
                .pnombre("Juan")
                .apaterno("Pérez")
                .correo("juan.perez@example.com")
                .nombreRol("ROLE_CLIENTE")
                .build();
    }

    @Test
    @DisplayName("Debe listar todos los usuarios mapeados a DTO")
    void testObtenerTodos() {
        Usuario u1 = crearUsuarioEntidad(1);
        Usuario u2 = crearUsuarioEntidad(2);

        when(usuarioRepository.findAll()).thenReturn(List.of(u1, u2));
        when(usuarioMapper.toResponseDTO(u1)).thenReturn(crearResponseDTO(1));
        when(usuarioMapper.toResponseDTO(u2)).thenReturn(crearResponseDTO(2));

        List<UsuarioResponseDTO> resultado = usuarioService.obtenerTodos();

        assertNotNull(resultado);
        assertEquals(2, resultado.size());
        verify(usuarioRepository, times(1)).findAll();
        verify(usuarioMapper, times(2)).toResponseDTO(any(Usuario.class));
    }

    @Test
    @DisplayName("Debe obtener un usuario por ID cuando existe")
    void testObtenerPorId_Existe() {
        Usuario usuario = crearUsuarioEntidad(1);
        UsuarioResponseDTO dto = crearResponseDTO(1);

        when(usuarioRepository.findById(1)).thenReturn(Optional.of(usuario));
        when(usuarioMapper.toResponseDTO(usuario)).thenReturn(dto);

        Optional<UsuarioResponseDTO> resultado = usuarioService.obtenerPorId(1);

        assertTrue(resultado.isPresent());
        assertEquals(1, resultado.get().getIdUsuario());
        verify(usuarioRepository, times(1)).findById(1);
    }

    @Test
    @DisplayName("Debe retornar Optional.empty() cuando el usuario por ID no existe")
    void testObtenerPorId_NoExiste() {
        when(usuarioRepository.findById(99)).thenReturn(Optional.empty());

        Optional<UsuarioResponseDTO> resultado = usuarioService.obtenerPorId(99);

        assertFalse(resultado.isPresent());
        verify(usuarioRepository, times(1)).findById(99);
    }

    @Test
    @DisplayName("Debe retornar true si el correo existe en el sistema")
    void testExistsByCorreo_True() {
        when(usuarioRepository.existsByCorreo("test@example.com")).thenReturn(true);

        boolean existe = usuarioService.existsByCorreo("test@example.com");

        assertTrue(existe);
        verify(usuarioRepository, times(1)).existsByCorreo("test@example.com");
    }

    @Test
    @DisplayName("Debe retornar false si el correo no existe en el sistema")
    void testExistsByCorreo_False() {
        when(usuarioRepository.existsByCorreo("libre@example.com")).thenReturn(false);

        boolean existe = usuarioService.existsByCorreo("libre@example.com");

        assertFalse(existe);
        verify(usuarioRepository, times(1)).existsByCorreo("libre@example.com");
    }

    @Test
    @DisplayName("Debe guardar usuario exitosamente con contraseña encriptada")
    void testGuardar_Exitoso() {
        UsuarioInputDTO input = UsuarioInputDTO.builder()
                .run("19876543-2")
                .pnombre("Juan")
                .apaterno("Pérez")
                .correo("juan@example.com")
                .password("ClaveSegura123!")
                .fechaNacimiento(LocalDate.now().minusYears(25))
                .direccion("Av. Providencia 1234")
                .comuna("Providencia")
                .idRol(2)
                .idEstilo(1)
                .idCategoriaInst(1)
                .build();

        Rol rol = Rol.builder().idRol(2).nombreRol("ROLE_CLIENTE").build();
        EstiloMusical estilo = EstiloMusical.builder().idEstilo(1).nombreEstilo("Rock").build();
        CategoriaInstrumento cat = CategoriaInstrumento.builder().idCategoriaInst(1).nombreCategoriaInst("Cuerdas").build();

        Usuario entidad = crearUsuarioEntidad(null);
        Usuario guardado = crearUsuarioEntidad(10);
        UsuarioResponseDTO responseDTO = crearResponseDTO(10);

        when(usuarioRepository.existsByCorreo(input.getCorreo())).thenReturn(false);
        when(usuarioRepository.existsByRun(input.getRun())).thenReturn(false);
        when(rolRepository.findById(2)).thenReturn(Optional.of(rol));
        when(estiloMusicalRepository.findById(1)).thenReturn(Optional.of(estilo));
        when(categoriaInstrumentoRepository.findById(1)).thenReturn(Optional.of(cat));
        when(usuarioMapper.toEntity(input, rol, estilo, cat)).thenReturn(entidad);
        when(passwordEncoder.encode("ClaveSegura123!")).thenReturn("$2a$10$hashedNew");
        when(usuarioRepository.save(entidad)).thenReturn(guardado);
        when(usuarioMapper.toResponseDTO(guardado)).thenReturn(responseDTO);

        UsuarioResponseDTO resultado = usuarioService.guardar(input);

        assertNotNull(resultado);
        assertEquals(10, resultado.getIdUsuario());
        verify(passwordEncoder, times(1)).encode("ClaveSegura123!");
        verify(usuarioRepository, times(1)).save(entidad);
    }

    @Test
    @DisplayName("Debe lanzar IllegalArgumentException al guardar si el usuario es menor de 18 años")
    void testGuardar_MenorDeEdad() {
        UsuarioInputDTO input = UsuarioInputDTO.builder()
                .run("19876543-2")
                .correo("menor@example.com")
                .fechaNacimiento(LocalDate.now().minusYears(17))
                .build();

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> usuarioService.guardar(input));

        assertTrue(ex.getMessage().contains("Debe ser mayor de edad"));
        verify(usuarioRepository, never()).save(any());
    }

    @Test
    @DisplayName("Debe lanzar IllegalArgumentException al guardar si el correo ya existe")
    void testGuardar_CorreoDuplicado() {
        UsuarioInputDTO input = UsuarioInputDTO.builder()
                .run("19876543-2")
                .correo("duplicado@example.com")
                .fechaNacimiento(LocalDate.now().minusYears(20))
                .build();

        when(usuarioRepository.existsByCorreo(input.getCorreo())).thenReturn(true);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> usuarioService.guardar(input));

        assertTrue(ex.getMessage().contains("Ya existe una cuenta registrada con este correo"));
        verify(usuarioRepository, never()).save(any());
    }

    @Test
    @DisplayName("Debe lanzar IllegalArgumentException al guardar si el RUN ya existe")
    void testGuardar_RunDuplicado() {
        UsuarioInputDTO input = UsuarioInputDTO.builder()
                .run("11222333-4")
                .correo("nuevo@example.com")
                .fechaNacimiento(LocalDate.now().minusYears(22))
                .build();

        when(usuarioRepository.existsByCorreo(input.getCorreo())).thenReturn(false);
        when(usuarioRepository.existsByRun(input.getRun())).thenReturn(true);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> usuarioService.guardar(input));

        assertTrue(ex.getMessage().contains("Ya existe una cuenta registrada con este RUN"));
        verify(usuarioRepository, never()).save(any());
    }

    @Test
    @DisplayName("Debe lanzar IllegalArgumentException al guardar si el Rol indicado no existe")
    void testGuardar_RolNoExiste() {
        UsuarioInputDTO input = UsuarioInputDTO.builder()
                .run("19876543-2")
                .correo("valido@example.com")
                .fechaNacimiento(LocalDate.now().minusYears(20))
                .idRol(99)
                .build();

        when(usuarioRepository.existsByCorreo(input.getCorreo())).thenReturn(false);
        when(usuarioRepository.existsByRun(input.getRun())).thenReturn(false);
        when(rolRepository.findById(99)).thenReturn(Optional.empty());

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> usuarioService.guardar(input));

        assertTrue(ex.getMessage().contains("El Rol indicado no existe"));
        verify(usuarioRepository, never()).save(any());
    }

    @Test
    @DisplayName("Debe actualizar los datos del usuario exitosamente")
    void testActualizar_Exitoso() {
        Integer id = 1;
        Usuario existente = crearUsuarioEntidad(id);

        UsuarioUpdateDTO updateDTO = UsuarioUpdateDTO.builder()
                .run("19876543-2") // mismo RUN
                .pnombre("Juan Carlos")
                .snombre("Andrés")
                .apaterno("Pérez")
                .amaterno("González")
                .correo("juan.perez@example.com") // mismo correo
                .fechaNacimiento(LocalDate.of(1995, 5, 15))
                .direccion("Nueva Direccion 456")
                .comuna("Las Condes")
                .idRol(2)
                .idEstilo(null)
                .idCategoriaInst(null)
                .build();

        Rol rol = Rol.builder().idRol(2).nombreRol("ROLE_CLIENTE").build();
        Usuario usuarioGuardado = crearUsuarioEntidad(id);
        UsuarioResponseDTO responseDTO = crearResponseDTO(id);

        when(usuarioRepository.findById(id)).thenReturn(Optional.of(existente));
        when(rolRepository.findById(2)).thenReturn(Optional.of(rol));
        when(usuarioRepository.save(any(Usuario.class))).thenReturn(usuarioGuardado);
        when(usuarioMapper.toResponseDTO(usuarioGuardado)).thenReturn(responseDTO);

        Optional<UsuarioResponseDTO> resultado = usuarioService.actualizar(id, updateDTO);

        assertTrue(resultado.isPresent());
        verify(usuarioRepository, times(1)).save(existente);
    }

    @Test
    @DisplayName("Debe lanzar IllegalArgumentException al actualizar si el nuevo correo pertenece a otro usuario")
    void testActualizar_CorreoDuplicado() {
        Integer id = 1;
        Usuario existente = crearUsuarioEntidad(id);
        existente.setCorreo("original@example.com");

        UsuarioUpdateDTO updateDTO = UsuarioUpdateDTO.builder()
                .run("19876543-2")
                .correo("otro@example.com")
                .fechaNacimiento(LocalDate.of(1990, 1, 1))
                .build();

        when(usuarioRepository.findById(id)).thenReturn(Optional.of(existente));
        when(usuarioRepository.existsByCorreo("otro@example.com")).thenReturn(true);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> usuarioService.actualizar(id, updateDTO));

        assertTrue(ex.getMessage().contains("El correo electrónico ya está registrado por otro usuario"));
        verify(usuarioRepository, never()).save(any());
    }

    @Test
    @DisplayName("Debe lanzar IllegalArgumentException al actualizar si el nuevo RUN pertenece a otro usuario")
    void testActualizar_RunDuplicado() {
        Integer id = 1;
        Usuario existente = crearUsuarioEntidad(id);
        existente.setCorreo("mismo@example.com");
        existente.setRun("11111111-1");

        UsuarioUpdateDTO updateDTO = UsuarioUpdateDTO.builder()
                .run("22222222-2")
                .correo("mismo@example.com")
                .fechaNacimiento(LocalDate.of(1990, 1, 1))
                .build();

        when(usuarioRepository.findById(id)).thenReturn(Optional.of(existente));
        when(usuarioRepository.existsByRun("22222222-2")).thenReturn(true);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> usuarioService.actualizar(id, updateDTO));

        assertTrue(ex.getMessage().contains("El RUN ya está registrado por otro usuario"));
        verify(usuarioRepository, never()).save(any());
    }

    @Test
    @DisplayName("Debe actualizar la contraseña exitosamente cuando la actual coincide")
    void testActualizarPassword_Exitoso() {
        Integer id = 1;
        Usuario usuario = crearUsuarioEntidad(id);
        usuario.setPasswordHash("$2a$10$hashAntiguo");

        UpdatePasswordDTO dto = UpdatePasswordDTO.builder()
                .passwordActual("MiClaveActual123!")
                .nuevaPassword("NuevaClaveSegura456!")
                .build();

        when(usuarioRepository.findById(id)).thenReturn(Optional.of(usuario));
        when(passwordEncoder.matches("MiClaveActual123!", "$2a$10$hashAntiguo")).thenReturn(true);
        when(passwordEncoder.encode("NuevaClaveSegura456!")).thenReturn("$2a$10$hashNuevo");

        boolean resultado = usuarioService.actualizarPassword(id, dto);

        assertTrue(resultado);
        assertEquals("$2a$10$hashNuevo", usuario.getPasswordHash());
        verify(usuarioRepository, times(1)).save(usuario);
    }

    @Test
    @DisplayName("Debe lanzar IllegalArgumentException al actualizar contraseña si la actual es incorrecta")
    void testActualizarPassword_PasswordActualIncorrecta() {
        Integer id = 1;
        Usuario usuario = crearUsuarioEntidad(id);
        usuario.setPasswordHash("$2a$10$hashAntiguo");

        UpdatePasswordDTO dto = UpdatePasswordDTO.builder()
                .passwordActual("ClaveIncorrecta!")
                .nuevaPassword("NuevaClaveSegura456!")
                .build();

        when(usuarioRepository.findById(id)).thenReturn(Optional.of(usuario));
        when(passwordEncoder.matches("ClaveIncorrecta!", "$2a$10$hashAntiguo")).thenReturn(false);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> usuarioService.actualizarPassword(id, dto));

        assertTrue(ex.getMessage().contains("La contraseña actual es incorrecta"));
        verify(usuarioRepository, never()).save(any());
    }

    @Test
    @DisplayName("Debe eliminar un usuario existente y retornar true")
    void testEliminar_Existe() {
        Integer id = 1;
        when(usuarioRepository.existsById(id)).thenReturn(true);

        boolean resultado = usuarioService.eliminar(id);

        assertTrue(resultado);
        verify(usuarioRepository, times(1)).deleteById(id);
    }

    @Test
    @DisplayName("Debe retornar false al intentar eliminar un usuario que no existe")
    void testEliminar_NoExiste() {
        Integer id = 99;
        when(usuarioRepository.existsById(id)).thenReturn(false);

        boolean resultado = usuarioService.eliminar(id);

        assertFalse(resultado);
        verify(usuarioRepository, never()).deleteById(any());
    }

    @Test
    @DisplayName("Debe autenticar credenciales válidas en login exitosamente")
    void testAutenticarUsuario_Exitoso() {
        LoginRequestDTO loginDto = new LoginRequestDTO();
        loginDto.setCorreo("juan.perez@example.com");
        loginDto.setPassword("ClaveSegura123!");

        Usuario usuario = crearUsuarioEntidad(1);
        usuario.setPasswordHash("$2a$10$hashCorrecto");
        UsuarioResponseDTO responseDTO = crearResponseDTO(1);

        when(usuarioRepository.findByCorreo(loginDto.getCorreo())).thenReturn(Optional.of(usuario));
        when(passwordEncoder.matches("ClaveSegura123!", "$2a$10$hashCorrecto")).thenReturn(true);
        when(usuarioMapper.toResponseDTO(usuario)).thenReturn(responseDTO);

        Optional<UsuarioResponseDTO> resultado = usuarioService.autenticarUsuario(loginDto);

        assertTrue(resultado.isPresent());
        assertEquals(1, resultado.get().getIdUsuario());
    }

    @Test
    @DisplayName("Debe retornar Optional.empty() al autenticar si el correo no existe")
    void testAutenticarUsuario_CorreoNoExiste() {
        LoginRequestDTO loginDto = new LoginRequestDTO();
        loginDto.setCorreo("inexistente@example.com");
        loginDto.setPassword("ClaveSegura123!");

        when(usuarioRepository.findByCorreo(loginDto.getCorreo())).thenReturn(Optional.empty());

        Optional<UsuarioResponseDTO> resultado = usuarioService.autenticarUsuario(loginDto);

        assertFalse(resultado.isPresent());
        verify(passwordEncoder, never()).matches(any(), any());
    }

    @Test
    @DisplayName("Debe retornar Optional.empty() al autenticar si la contraseña es incorrecta")
    void testAutenticarUsuario_PasswordIncorrecta() {
        LoginRequestDTO loginDto = new LoginRequestDTO();
        loginDto.setCorreo("juan.perez@example.com");
        loginDto.setPassword("ClaveErronea!");

        Usuario usuario = crearUsuarioEntidad(1);
        usuario.setPasswordHash("$2a$10$hashCorrecto");

        when(usuarioRepository.findByCorreo(loginDto.getCorreo())).thenReturn(Optional.of(usuario));
        when(passwordEncoder.matches("ClaveErronea!", "$2a$10$hashCorrecto")).thenReturn(false);

        Optional<UsuarioResponseDTO> resultado = usuarioService.autenticarUsuario(loginDto);

        assertFalse(resultado.isPresent());
    }
}
