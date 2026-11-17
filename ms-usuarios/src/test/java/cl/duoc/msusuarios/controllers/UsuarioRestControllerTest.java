package cl.duoc.msusuarios.controllers;

import cl.duoc.msusuarios.dtos.*;
import cl.duoc.msusuarios.exceptions.GlobalExceptionHandler;
import cl.duoc.msusuarios.services.UsuarioService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import net.datafaker.Faker;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Pruebas Unitarias - UsuarioRestController")
class UsuarioRestControllerTest {

    private MockMvc mockMvc;

    @Mock
    private UsuarioService usuarioService;

    @InjectMocks
    private UsuarioRestController usuarioRestController;

    private ObjectMapper objectMapper;
    private Faker faker;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(usuarioRestController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
        faker = new Faker();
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

    private UsuarioInputDTO crearInputDTO() {
        return UsuarioInputDTO.builder()
                .run("19876543-2")
                .pnombre("Juan")
                .snombre("Carlos")
                .apaterno("Pérez")
                .amaterno("González")
                .correo("juan.perez@example.com")
                .password("ClaveSegura123!")
                .fechaNacimiento(LocalDate.of(1995, 5, 15))
                .direccion("Av. Providencia 1234")
                .comuna("Providencia")
                .idRol(2)
                .idEstilo(1)
                .idCategoriaInst(1)
                .build();
    }

    private UsuarioUpdateDTO crearUpdateDTO() {
        return UsuarioUpdateDTO.builder()
                .run("19876543-2")
                .pnombre("Juan")
                .snombre("Carlos")
                .apaterno("Pérez")
                .amaterno("González")
                .correo("juan.perez@example.com")
                .fechaNacimiento(LocalDate.of(1995, 5, 15))
                .direccion("Av. Providencia 1234")
                .comuna("Providencia")
                .idRol(2)
                .idEstilo(1)
                .idCategoriaInst(1)
                .build();
    }

    @Test
    @DisplayName("GET /api/v1/usuarios - Debe retornar 200 y la lista de usuarios")
    void testListarTodos() throws Exception {
        UsuarioResponseDTO u1 = crearResponseDTO(1);
        UsuarioResponseDTO u2 = crearResponseDTO(2);

        when(usuarioService.obtenerTodos()).thenReturn(List.of(u1, u2));

        mockMvc.perform(get("/api/v1/usuarios")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].idUsuario", is(1)))
                .andExpect(jsonPath("$[1].idUsuario", is(2)));

        verify(usuarioService, times(1)).obtenerTodos();
    }

    @Test
    @DisplayName("GET /api/v1/usuarios/{id} - Debe retornar 200 cuando el usuario existe")
    void testObtenerPorId_Existe() throws Exception {
        UsuarioResponseDTO dto = crearResponseDTO(1);

        when(usuarioService.obtenerPorId(1)).thenReturn(Optional.of(dto));

        mockMvc.perform(get("/api/v1/usuarios/1")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idUsuario", is(1)))
                .andExpect(jsonPath("$.pnombre", is("Juan")))
                .andExpect(jsonPath("$.correo", is("juan.perez@example.com")));

        verify(usuarioService, times(1)).obtenerPorId(1);
    }

    @Test
    @DisplayName("GET /api/v1/usuarios/{id} - Debe retornar 404 cuando el usuario no existe")
    void testObtenerPorId_NoExiste() throws Exception {
        when(usuarioService.obtenerPorId(99)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/v1/usuarios/99")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());

        verify(usuarioService, times(1)).obtenerPorId(99);
    }

    @Test
    @DisplayName("POST /api/v1/usuarios - Debe retornar 201 al registrar usuario válido")
    void testCrear_Exitoso() throws Exception {
        UsuarioInputDTO inputDTO = crearInputDTO();
        UsuarioResponseDTO responseDTO = crearResponseDTO(10);

        when(usuarioService.guardar(any(UsuarioInputDTO.class))).thenReturn(responseDTO);

        mockMvc.perform(post("/api/v1/usuarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(inputDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.idUsuario", is(10)))
                .andExpect(jsonPath("$.correo", is("juan.perez@example.com")));

        verify(usuarioService, times(1)).guardar(any(UsuarioInputDTO.class));
    }

    @Test
    @DisplayName("POST /api/v1/usuarios - Debe retornar 400 cuando los datos de registro son inválidos")
    void testCrear_Invalido() throws Exception {
        UsuarioInputDTO inputDTO = new UsuarioInputDTO(); // Vacío, faltan campos obligatorios

        mockMvc.perform(post("/api/v1/usuarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(inputDTO)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.run").exists())
                .andExpect(jsonPath("$.errors.correo").exists());

        verify(usuarioService, never()).guardar(any());
    }

    @Test
    @DisplayName("POST /api/v1/usuarios/check-email - Debe retornar 200 y disponibilidad del correo")
    void testVerificarCorreo_Exitoso() throws Exception {
        ValidacionCorreoDTO dto = new ValidacionCorreoDTO("correo.libre@example.com");

        when(usuarioService.existsByCorreo("correo.libre@example.com")).thenReturn(false);

        mockMvc.perform(post("/api/v1/usuarios/check-email")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(content().string("false"));

        verify(usuarioService, times(1)).existsByCorreo("correo.libre@example.com");
    }

    @Test
    @DisplayName("POST /api/v1/usuarios/check-email - Debe retornar 400 con correo con formato inválido")
    void testVerificarCorreo_FormatoInvalido() throws Exception {
        ValidacionCorreoDTO dto = new ValidacionCorreoDTO("correo-sin-formato");

        mockMvc.perform(post("/api/v1/usuarios/check-email")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.correo").exists());

        verify(usuarioService, never()).existsByCorreo(any());
    }

    @Test
    @DisplayName("PUT /api/v1/usuarios/{id} - Debe retornar 200 al actualizar un usuario existente")
    void testActualizar_Exitoso() throws Exception {
        UsuarioUpdateDTO updateDTO = crearUpdateDTO();
        UsuarioResponseDTO responseDTO = crearResponseDTO(1);

        when(usuarioService.actualizar(eq(1), any(UsuarioUpdateDTO.class))).thenReturn(Optional.of(responseDTO));

        mockMvc.perform(put("/api/v1/usuarios/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idUsuario", is(1)));

        verify(usuarioService, times(1)).actualizar(eq(1), any(UsuarioUpdateDTO.class));
    }

    @Test
    @DisplayName("PUT /api/v1/usuarios/{id} - Debe retornar 404 al actualizar usuario no encontrado")
    void testActualizar_NoExiste() throws Exception {
        UsuarioUpdateDTO updateDTO = crearUpdateDTO();

        when(usuarioService.actualizar(eq(99), any(UsuarioUpdateDTO.class))).thenReturn(Optional.empty());

        mockMvc.perform(put("/api/v1/usuarios/99")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateDTO)))
                .andExpect(status().isNotFound());

        verify(usuarioService, times(1)).actualizar(eq(99), any(UsuarioUpdateDTO.class));
    }

    @Test
    @DisplayName("PATCH /api/v1/usuarios/{id}/password-update - Debe retornar 204 al cambiar contraseña válidamente")
    void testActualizarPassword_Exitoso() throws Exception {
        UpdatePasswordDTO dto = UpdatePasswordDTO.builder()
                .passwordActual("ClaveAntigua123!")
                .nuevaPassword("NuevaClaveSegura456!")
                .build();

        when(usuarioService.actualizarPassword(eq(1), any(UpdatePasswordDTO.class))).thenReturn(true);

        mockMvc.perform(patch("/api/v1/usuarios/1/password-update")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isNoContent());

        verify(usuarioService, times(1)).actualizarPassword(eq(1), any(UpdatePasswordDTO.class));
    }

    @Test
    @DisplayName("PATCH /api/v1/usuarios/{id}/password-update - Debe retornar 400 cuando la nueva clave es débil")
    void testActualizarPassword_ClaveDebil() throws Exception {
        UpdatePasswordDTO dto = UpdatePasswordDTO.builder()
                .passwordActual("ClaveAntigua123!")
                .nuevaPassword("123") // Débil: menos de 8 caracteres
                .build();

        mockMvc.perform(patch("/api/v1/usuarios/1/password-update")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.nuevaPassword").exists());

        verify(usuarioService, never()).actualizarPassword(any(), any());
    }

    @Test
    @DisplayName("DELETE /api/v1/usuarios/{id} - Debe retornar 204 cuando se elimina exitosamente")
    void testEliminar_Exitoso() throws Exception {
        when(usuarioService.eliminar(1)).thenReturn(true);

        mockMvc.perform(delete("/api/v1/usuarios/1")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNoContent());

        verify(usuarioService, times(1)).eliminar(1);
    }

    @Test
    @DisplayName("DELETE /api/v1/usuarios/{id} - Debe retornar 404 cuando el usuario a eliminar no existe")
    void testEliminar_NoExiste() throws Exception {
        when(usuarioService.eliminar(99)).thenReturn(false);

        mockMvc.perform(delete("/api/v1/usuarios/99")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());

        verify(usuarioService, times(1)).eliminar(99);
    }
}
