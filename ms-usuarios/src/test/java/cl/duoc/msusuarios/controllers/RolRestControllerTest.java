package cl.duoc.msusuarios.controllers;

import cl.duoc.msusuarios.dtos.RolInputDTO;
import cl.duoc.msusuarios.dtos.RolResponseDTO;
import cl.duoc.msusuarios.dtos.RolUpdateDTO;
import cl.duoc.msusuarios.exceptions.GlobalExceptionHandler;
import cl.duoc.msusuarios.services.RolService;
import com.fasterxml.jackson.databind.ObjectMapper;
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
@DisplayName("Pruebas Unitarias - RolRestController")
class RolRestControllerTest {

    private MockMvc mockMvc;

    @Mock
    private RolService rolService;

    @InjectMocks
    private RolRestController rolRestController;

    private ObjectMapper objectMapper;
    private Faker faker;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(rolRestController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
        objectMapper = new ObjectMapper();
        faker = new Faker();
    }

    @Test
    @DisplayName("GET /api/v1/roles - Debe retornar 200 y la lista de roles")
    void testListarTodos() throws Exception {
        RolResponseDTO r1 = RolResponseDTO.builder().idRol(1).nombreRol("ROLE_ADMIN").build();
        RolResponseDTO r2 = RolResponseDTO.builder().idRol(2).nombreRol("ROLE_CLIENTE").build();

        when(rolService.obtenerTodos()).thenReturn(List.of(r1, r2));

        mockMvc.perform(get("/api/v1/roles")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].idRol", is(1)))
                .andExpect(jsonPath("$[0].nombreRol", is("ROLE_ADMIN")))
                .andExpect(jsonPath("$[1].idRol", is(2)));

        verify(rolService, times(1)).obtenerTodos();
    }

    @Test
    @DisplayName("GET /api/v1/roles/{id} - Debe retornar 200 cuando el rol existe")
    void testObtenerPorId_Existe() throws Exception {
        RolResponseDTO dto = RolResponseDTO.builder().idRol(1).nombreRol("ROLE_ADMIN").build();

        when(rolService.obtenerPorId(1)).thenReturn(Optional.of(dto));

        mockMvc.perform(get("/api/v1/roles/1")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idRol", is(1)))
                .andExpect(jsonPath("$.nombreRol", is("ROLE_ADMIN")));

        verify(rolService, times(1)).obtenerPorId(1);
    }

    @Test
    @DisplayName("GET /api/v1/roles/{id} - Debe retornar 404 cuando el rol no existe")
    void testObtenerPorId_NoExiste() throws Exception {
        when(rolService.obtenerPorId(99)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/v1/roles/99")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());

        verify(rolService, times(1)).obtenerPorId(99);
    }

    @Test
    @DisplayName("POST /api/v1/roles - Debe retornar 201 al crear un nuevo rol válido")
    void testCrear_Exitoso() throws Exception {
        RolInputDTO inputDTO = RolInputDTO.builder().nombreRol("ROLE_VENDEDOR").build();
        RolResponseDTO responseDTO = RolResponseDTO.builder().idRol(3).nombreRol("ROLE_VENDEDOR").build();

        when(rolService.guardar(any(RolInputDTO.class))).thenReturn(responseDTO);

        mockMvc.perform(post("/api/v1/roles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(inputDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.idRol", is(3)))
                .andExpect(jsonPath("$.nombreRol", is("ROLE_VENDEDOR")));

        verify(rolService, times(1)).guardar(any(RolInputDTO.class));
    }

    @Test
    @DisplayName("POST /api/v1/roles - Debe retornar 400 cuando el nombre es inválido")
    void testCrear_Invalido() throws Exception {
        RolInputDTO inputDTO = RolInputDTO.builder().nombreRol("").build();

        mockMvc.perform(post("/api/v1/roles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(inputDTO)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.nombreRol").exists());

        verify(rolService, never()).guardar(any());
    }

    @Test
    @DisplayName("PUT /api/v1/roles/{id} - Debe retornar 200 al actualizar un rol existente")
    void testActualizar_Exitoso() throws Exception {
        RolUpdateDTO updateDTO = RolUpdateDTO.builder().nombreRol("ROLE_MOD").build();
        RolResponseDTO responseDTO = RolResponseDTO.builder().idRol(1).nombreRol("ROLE_MOD").build();

        when(rolService.actualizar(eq(1), any(RolUpdateDTO.class))).thenReturn(Optional.of(responseDTO));

        mockMvc.perform(put("/api/v1/roles/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombreRol", is("ROLE_MOD")));

        verify(rolService, times(1)).actualizar(eq(1), any(RolUpdateDTO.class));
    }

    @Test
    @DisplayName("PUT /api/v1/roles/{id} - Debe retornar 404 al actualizar un rol inexistente")
    void testActualizar_NoExiste() throws Exception {
        RolUpdateDTO updateDTO = RolUpdateDTO.builder().nombreRol("ROLE_MOD").build();

        when(rolService.actualizar(eq(99), any(RolUpdateDTO.class))).thenReturn(Optional.empty());

        mockMvc.perform(put("/api/v1/roles/99")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateDTO)))
                .andExpect(status().isNotFound());

        verify(rolService, times(1)).actualizar(eq(99), any(RolUpdateDTO.class));
    }

    @Test
    @DisplayName("DELETE /api/v1/roles/{id} - Debe retornar 204 cuando se elimina exitosamente")
    void testEliminar_Exitoso() throws Exception {
        when(rolService.eliminar(1)).thenReturn(true);

        mockMvc.perform(delete("/api/v1/roles/1")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNoContent());

        verify(rolService, times(1)).eliminar(1);
    }

    @Test
    @DisplayName("DELETE /api/v1/roles/{id} - Debe retornar 404 cuando el rol a eliminar no existe")
    void testEliminar_NoExiste() throws Exception {
        when(rolService.eliminar(99)).thenReturn(false);

        mockMvc.perform(delete("/api/v1/roles/99")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());

        verify(rolService, times(1)).eliminar(99);
    }
}
