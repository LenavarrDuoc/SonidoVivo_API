package cl.duoc.msusuarios.controllers;

import cl.duoc.msusuarios.dtos.CategoriaInstrumentoInputDTO;
import cl.duoc.msusuarios.dtos.CategoriaInstrumentoResponseDTO;
import cl.duoc.msusuarios.dtos.CategoriaInstrumentoUpdateDTO;
import cl.duoc.msusuarios.exceptions.GlobalExceptionHandler;
import cl.duoc.msusuarios.services.CategoriaInstrumentoService;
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
@DisplayName("Pruebas Unitarias - CategoriaInstrumentoRestController")
class CategoriaInstrumentoRestControllerTest {

    private MockMvc mockMvc;

    @Mock
    private CategoriaInstrumentoService categoriaInstrumentoService;

    @InjectMocks
    private CategoriaInstrumentoRestController categoriaInstrumentoRestController;

    private ObjectMapper objectMapper;
    private Faker faker;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(categoriaInstrumentoRestController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
        objectMapper = new ObjectMapper();
        faker = new Faker();
    }

    @Test
    @DisplayName("GET /api/v1/categorias-instrumentos - Debe retornar 200 y la lista de categorías")
    void testListarTodos() throws Exception {
        CategoriaInstrumentoResponseDTO c1 = CategoriaInstrumentoResponseDTO.builder().idCategoriaInst(1).nombreCategoriaInst("Cuerdas").build();
        CategoriaInstrumentoResponseDTO c2 = CategoriaInstrumentoResponseDTO.builder().idCategoriaInst(2).nombreCategoriaInst("Vientos").build();

        when(categoriaInstrumentoService.obtenerTodos()).thenReturn(List.of(c1, c2));

        mockMvc.perform(get("/api/v1/categorias-instrumentos")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].idCategoriaInst", is(1)))
                .andExpect(jsonPath("$[0].nombreCategoriaInst", is("Cuerdas")))
                .andExpect(jsonPath("$[1].idCategoriaInst", is(2)));

        verify(categoriaInstrumentoService, times(1)).obtenerTodos();
    }

    @Test
    @DisplayName("GET /api/v1/categorias-instrumentos/{id} - Debe retornar 200 cuando la categoría existe")
    void testObtenerPorId_Existe() throws Exception {
        CategoriaInstrumentoResponseDTO dto = CategoriaInstrumentoResponseDTO.builder().idCategoriaInst(1).nombreCategoriaInst("Cuerdas").build();

        when(categoriaInstrumentoService.obtenerPorId(1)).thenReturn(Optional.of(dto));

        mockMvc.perform(get("/api/v1/categorias-instrumentos/1")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idCategoriaInst", is(1)))
                .andExpect(jsonPath("$.nombreCategoriaInst", is("Cuerdas")));

        verify(categoriaInstrumentoService, times(1)).obtenerPorId(1);
    }

    @Test
    @DisplayName("GET /api/v1/categorias-instrumentos/{id} - Debe retornar 404 cuando la categoría no existe")
    void testObtenerPorId_NoExiste() throws Exception {
        when(categoriaInstrumentoService.obtenerPorId(99)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/v1/categorias-instrumentos/99")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());

        verify(categoriaInstrumentoService, times(1)).obtenerPorId(99);
    }

    @Test
    @DisplayName("POST /api/v1/categorias-instrumentos - Debe retornar 201 al crear una nueva categoría")
    void testCrear_Exitoso() throws Exception {
        CategoriaInstrumentoInputDTO inputDTO = CategoriaInstrumentoInputDTO.builder().nombreCategoriaInst("Percusión").build();
        CategoriaInstrumentoResponseDTO responseDTO = CategoriaInstrumentoResponseDTO.builder().idCategoriaInst(3).nombreCategoriaInst("Percusión").build();

        when(categoriaInstrumentoService.guardar(any(CategoriaInstrumentoInputDTO.class))).thenReturn(responseDTO);

        mockMvc.perform(post("/api/v1/categorias-instrumentos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(inputDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.idCategoriaInst", is(3)))
                .andExpect(jsonPath("$.nombreCategoriaInst", is("Percusión")));

        verify(categoriaInstrumentoService, times(1)).guardar(any(CategoriaInstrumentoInputDTO.class));
    }

    @Test
    @DisplayName("POST /api/v1/categorias-instrumentos - Debe retornar 400 cuando el nombre es inválido")
    void testCrear_Invalido() throws Exception {
        CategoriaInstrumentoInputDTO inputDTO = CategoriaInstrumentoInputDTO.builder().nombreCategoriaInst("").build();

        mockMvc.perform(post("/api/v1/categorias-instrumentos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(inputDTO)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.nombreCategoriaInst").exists());

        verify(categoriaInstrumentoService, never()).guardar(any());
    }

    @Test
    @DisplayName("PUT /api/v1/categorias-instrumentos/{id} - Debe retornar 200 al actualizar una categoría existente")
    void testActualizar_Exitoso() throws Exception {
        CategoriaInstrumentoUpdateDTO updateDTO = CategoriaInstrumentoUpdateDTO.builder().nombreCategoriaInst("Cuerdas Clásicas").build();
        CategoriaInstrumentoResponseDTO responseDTO = CategoriaInstrumentoResponseDTO.builder().idCategoriaInst(1).nombreCategoriaInst("Cuerdas Clásicas").build();

        when(categoriaInstrumentoService.actualizar(eq(1), any(CategoriaInstrumentoUpdateDTO.class))).thenReturn(Optional.of(responseDTO));

        mockMvc.perform(put("/api/v1/categorias-instrumentos/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombreCategoriaInst", is("Cuerdas Clásicas")));

        verify(categoriaInstrumentoService, times(1)).actualizar(eq(1), any(CategoriaInstrumentoUpdateDTO.class));
    }

    @Test
    @DisplayName("PUT /api/v1/categorias-instrumentos/{id} - Debe retornar 404 al actualizar una categoría inexistente")
    void testActualizar_NoExiste() throws Exception {
        CategoriaInstrumentoUpdateDTO updateDTO = CategoriaInstrumentoUpdateDTO.builder().nombreCategoriaInst("Teclados").build();

        when(categoriaInstrumentoService.actualizar(eq(99), any(CategoriaInstrumentoUpdateDTO.class))).thenReturn(Optional.empty());

        mockMvc.perform(put("/api/v1/categorias-instrumentos/99")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateDTO)))
                .andExpect(status().isNotFound());

        verify(categoriaInstrumentoService, times(1)).actualizar(eq(99), any(CategoriaInstrumentoUpdateDTO.class));
    }

    @Test
    @DisplayName("DELETE /api/v1/categorias-instrumentos/{id} - Debe retornar 204 cuando se elimina exitosamente")
    void testEliminar_Exitoso() throws Exception {
        when(categoriaInstrumentoService.eliminar(1)).thenReturn(true);

        mockMvc.perform(delete("/api/v1/categorias-instrumentos/1")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNoContent());

        verify(categoriaInstrumentoService, times(1)).eliminar(1);
    }

    @Test
    @DisplayName("DELETE /api/v1/categorias-instrumentos/{id} - Debe retornar 404 cuando la categoría no existe")
    void testEliminar_NoExiste() throws Exception {
        when(categoriaInstrumentoService.eliminar(99)).thenReturn(false);

        mockMvc.perform(delete("/api/v1/categorias-instrumentos/99")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());

        verify(categoriaInstrumentoService, times(1)).eliminar(99);
    }
}
