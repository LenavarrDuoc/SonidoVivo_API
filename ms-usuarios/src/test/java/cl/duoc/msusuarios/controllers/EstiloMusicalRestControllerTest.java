package cl.duoc.msusuarios.controllers;

import cl.duoc.msusuarios.dtos.EstiloMusicalInputDTO;
import cl.duoc.msusuarios.dtos.EstiloMusicalResponseDTO;
import cl.duoc.msusuarios.dtos.EstiloMusicalUpdateDTO;
import cl.duoc.msusuarios.exceptions.GlobalExceptionHandler;
import cl.duoc.msusuarios.services.EstiloMusicalService;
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
@DisplayName("Pruebas Unitarias - EstiloMusicalRestController")
class EstiloMusicalRestControllerTest {

    private MockMvc mockMvc;

    @Mock
    private EstiloMusicalService estiloMusicalService;

    @InjectMocks
    private EstiloMusicalRestController estiloMusicalRestController;

    private ObjectMapper objectMapper;
    private Faker faker;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(estiloMusicalRestController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
        objectMapper = new ObjectMapper();
        faker = new Faker();
    }

    @Test
    @DisplayName("GET /api/v1/estilos-musicales - Debe retornar 200 y la lista de estilos")
    void testListarTodos() throws Exception {
        EstiloMusicalResponseDTO e1 = EstiloMusicalResponseDTO.builder().idEstilo(1).nombreEstilo("Rock").build();
        EstiloMusicalResponseDTO e2 = EstiloMusicalResponseDTO.builder().idEstilo(2).nombreEstilo("Jazz").build();

        when(estiloMusicalService.obtenerTodos()).thenReturn(List.of(e1, e2));

        mockMvc.perform(get("/api/v1/estilos-musicales")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].idEstilo", is(1)))
                .andExpect(jsonPath("$[0].nombreEstilo", is("Rock")))
                .andExpect(jsonPath("$[1].idEstilo", is(2)));

        verify(estiloMusicalService, times(1)).obtenerTodos();
    }

    @Test
    @DisplayName("GET /api/v1/estilos-musicales/{id} - Debe retornar 200 cuando el estilo existe")
    void testObtenerPorId_Existe() throws Exception {
        EstiloMusicalResponseDTO dto = EstiloMusicalResponseDTO.builder().idEstilo(1).nombreEstilo("Rock").build();

        when(estiloMusicalService.obtenerPorId(1)).thenReturn(Optional.of(dto));

        mockMvc.perform(get("/api/v1/estilos-musicales/1")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idEstilo", is(1)))
                .andExpect(jsonPath("$.nombreEstilo", is("Rock")));

        verify(estiloMusicalService, times(1)).obtenerPorId(1);
    }

    @Test
    @DisplayName("GET /api/v1/estilos-musicales/{id} - Debe retornar 404 cuando el estilo no existe")
    void testObtenerPorId_NoExiste() throws Exception {
        when(estiloMusicalService.obtenerPorId(99)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/v1/estilos-musicales/99")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());

        verify(estiloMusicalService, times(1)).obtenerPorId(99);
    }

    @Test
    @DisplayName("POST /api/v1/estilos-musicales - Debe retornar 201 al crear un nuevo estilo")
    void testCrear_Exitoso() throws Exception {
        EstiloMusicalInputDTO inputDTO = EstiloMusicalInputDTO.builder().nombreEstilo("Blues").build();
        EstiloMusicalResponseDTO responseDTO = EstiloMusicalResponseDTO.builder().idEstilo(3).nombreEstilo("Blues").build();

        when(estiloMusicalService.guardar(any(EstiloMusicalInputDTO.class))).thenReturn(responseDTO);

        mockMvc.perform(post("/api/v1/estilos-musicales")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(inputDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.idEstilo", is(3)))
                .andExpect(jsonPath("$.nombreEstilo", is("Blues")));

        verify(estiloMusicalService, times(1)).guardar(any(EstiloMusicalInputDTO.class));
    }

    @Test
    @DisplayName("POST /api/v1/estilos-musicales - Debe retornar 400 cuando el nombre es inválido")
    void testCrear_Invalido() throws Exception {
        EstiloMusicalInputDTO inputDTO = EstiloMusicalInputDTO.builder().nombreEstilo("").build();

        mockMvc.perform(post("/api/v1/estilos-musicales")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(inputDTO)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.nombreEstilo").exists());

        verify(estiloMusicalService, never()).guardar(any());
    }

    @Test
    @DisplayName("PUT /api/v1/estilos-musicales/{id} - Debe retornar 200 al actualizar un estilo existente")
    void testActualizar_Exitoso() throws Exception {
        EstiloMusicalUpdateDTO updateDTO = EstiloMusicalUpdateDTO.builder().nombreEstilo("Hard Rock").build();
        EstiloMusicalResponseDTO responseDTO = EstiloMusicalResponseDTO.builder().idEstilo(1).nombreEstilo("Hard Rock").build();

        when(estiloMusicalService.actualizar(eq(1), any(EstiloMusicalUpdateDTO.class))).thenReturn(Optional.of(responseDTO));

        mockMvc.perform(put("/api/v1/estilos-musicales/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombreEstilo", is("Hard Rock")));

        verify(estiloMusicalService, times(1)).actualizar(eq(1), any(EstiloMusicalUpdateDTO.class));
    }

    @Test
    @DisplayName("PUT /api/v1/estilos-musicales/{id} - Debe retornar 404 al actualizar un estilo inexistente")
    void testActualizar_NoExiste() throws Exception {
        EstiloMusicalUpdateDTO updateDTO = EstiloMusicalUpdateDTO.builder().nombreEstilo("Pop").build();

        when(estiloMusicalService.actualizar(eq(99), any(EstiloMusicalUpdateDTO.class))).thenReturn(Optional.empty());

        mockMvc.perform(put("/api/v1/estilos-musicales/99")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateDTO)))
                .andExpect(status().isNotFound());

        verify(estiloMusicalService, times(1)).actualizar(eq(99), any(EstiloMusicalUpdateDTO.class));
    }

    @Test
    @DisplayName("DELETE /api/v1/estilos-musicales/{id} - Debe retornar 204 cuando se elimina exitosamente")
    void testEliminar_Exitoso() throws Exception {
        when(estiloMusicalService.eliminar(1)).thenReturn(true);

        mockMvc.perform(delete("/api/v1/estilos-musicales/1")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNoContent());

        verify(estiloMusicalService, times(1)).eliminar(1);
    }

    @Test
    @DisplayName("DELETE /api/v1/estilos-musicales/{id} - Debe retornar 404 cuando el estilo no existe")
    void testEliminar_NoExiste() throws Exception {
        when(estiloMusicalService.eliminar(99)).thenReturn(false);

        mockMvc.perform(delete("/api/v1/estilos-musicales/99")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());

        verify(estiloMusicalService, times(1)).eliminar(99);
    }
}
