package cl.duoc.msproductos.controllers;

import cl.duoc.msproductos.dto.CategoriaProductoInputDTO;
import cl.duoc.msproductos.dto.CategoriaProductoResponseDTO;
import cl.duoc.msproductos.dto.CategoriaProductoUpdateDTO;
import cl.duoc.msproductos.services.CategoriaProductoService;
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
@DisplayName("Pruebas Unitarias - CategoriaProductoRestController")
class CategoriaProductoRestControllerTest {

    private MockMvc mockMvc;

    @Mock
    private CategoriaProductoService categoriaProductoService;

    @InjectMocks
    private CategoriaProductoRestController categoriaProductoRestController;

    private ObjectMapper objectMapper;
    private Faker faker;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(categoriaProductoRestController).build();
        objectMapper = new ObjectMapper();
        faker = new Faker();
    }

    @Test
    @DisplayName("GET /api/v1/categorias-productos - Debe retornar 200 y lista de categorías")
    void testListarTodos() throws Exception {
        CategoriaProductoResponseDTO cat1 = CategoriaProductoResponseDTO.builder()
                .idCategoriaProd(1)
                .nombreCategoriaProd("Guitarras Eléctricas")
                .build();
        CategoriaProductoResponseDTO cat2 = CategoriaProductoResponseDTO.builder()
                .idCategoriaProd(2)
                .nombreCategoriaProd("Pianos y Sintetizadores")
                .build();

        when(categoriaProductoService.obtenerTodos()).thenReturn(List.of(cat1, cat2));

        mockMvc.perform(get("/api/v1/categorias-productos")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].idCategoriaProd", is(1)))
                .andExpect(jsonPath("$[0].nombreCategoriaProd", is("Guitarras Eléctricas")))
                .andExpect(jsonPath("$[1].idCategoriaProd", is(2)))
                .andExpect(jsonPath("$[1].nombreCategoriaProd", is("Pianos y Sintetizadores")));

        verify(categoriaProductoService, times(1)).obtenerTodos();
    }

    @Test
    @DisplayName("GET /api/v1/categorias-productos/{id} - Debe retornar 200 cuando existe")
    void testObtenerPorId_Existe() throws Exception {
        int id = faker.number().positive();
        String nombre = faker.music().genre() + " Gear";
        CategoriaProductoResponseDTO responseDTO = CategoriaProductoResponseDTO.builder()
                .idCategoriaProd(id)
                .nombreCategoriaProd(nombre)
                .build();

        when(categoriaProductoService.obtenerPorId(id)).thenReturn(Optional.of(responseDTO));

        mockMvc.perform(get("/api/v1/categorias-productos/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idCategoriaProd", is(id)))
                .andExpect(jsonPath("$.nombreCategoriaProd", is(nombre)));

        verify(categoriaProductoService, times(1)).obtenerPorId(id);
    }

    @Test
    @DisplayName("GET /api/v1/categorias-productos/{id} - Debe retornar 404 cuando no existe")
    void testObtenerPorId_NoExiste() throws Exception {
        int id = faker.number().positive();

        when(categoriaProductoService.obtenerPorId(id)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/v1/categorias-productos/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());

        verify(categoriaProductoService, times(1)).obtenerPorId(id);
    }

    @Test
    @DisplayName("POST /api/v1/categorias-productos - Debe retornar 201 y la categoría creada")
    void testCrearCategoria() throws Exception {
        String nombre = faker.music().genre() + " Acústicos";
        CategoriaProductoInputDTO inputDTO = CategoriaProductoInputDTO.builder()
                .nombreCategoriaProd(nombre)
                .build();

        CategoriaProductoResponseDTO responseDTO = CategoriaProductoResponseDTO.builder()
                .idCategoriaProd(1)
                .nombreCategoriaProd(nombre)
                .build();

        when(categoriaProductoService.guardar(any(CategoriaProductoInputDTO.class))).thenReturn(responseDTO);

        mockMvc.perform(post("/api/v1/categorias-productos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(inputDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.idCategoriaProd", is(1)))
                .andExpect(jsonPath("$.nombreCategoriaProd", is(nombre)));

        verify(categoriaProductoService, times(1)).guardar(any(CategoriaProductoInputDTO.class));
    }

    @Test
    @DisplayName("PUT /api/v1/categorias-productos/{id} - Debe retornar 200 cuando actualiza")
    void testActualizarCategoria_Existe() throws Exception {
        int id = faker.number().positive();
        String nuevoNombre = faker.music().genre() + " Edición Pro";
        CategoriaProductoUpdateDTO updateDTO = CategoriaProductoUpdateDTO.builder()
                .nombreCategoriaProd(nuevoNombre)
                .build();

        CategoriaProductoResponseDTO responseDTO = CategoriaProductoResponseDTO.builder()
                .idCategoriaProd(id)
                .nombreCategoriaProd(nuevoNombre)
                .build();

        when(categoriaProductoService.actualizar(eq(id), any(CategoriaProductoUpdateDTO.class)))
                .thenReturn(Optional.of(responseDTO));

        mockMvc.perform(put("/api/v1/categorias-productos/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idCategoriaProd", is(id)))
                .andExpect(jsonPath("$.nombreCategoriaProd", is(nuevoNombre)));

        verify(categoriaProductoService, times(1)).actualizar(eq(id), any(CategoriaProductoUpdateDTO.class));
    }

    @Test
    @DisplayName("PUT /api/v1/categorias-productos/{id} - Debe retornar 404 cuando no existe")
    void testActualizarCategoria_NoExiste() throws Exception {
        int id = faker.number().positive();
        CategoriaProductoUpdateDTO updateDTO = CategoriaProductoUpdateDTO.builder()
                .nombreCategoriaProd("Monitores de Audio")
                .build();

        when(categoriaProductoService.actualizar(eq(id), any(CategoriaProductoUpdateDTO.class)))
                .thenReturn(Optional.empty());

        mockMvc.perform(put("/api/v1/categorias-productos/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateDTO)))
                .andExpect(status().isNotFound());

        verify(categoriaProductoService, times(1)).actualizar(eq(id), any(CategoriaProductoUpdateDTO.class));
    }

    @Test
    @DisplayName("DELETE /api/v1/categorias-productos/{id} - Debe retornar 204 cuando se elimina")
    void testEliminarCategoria_Existe() throws Exception {
        int id = faker.number().positive();
        when(categoriaProductoService.eliminar(id)).thenReturn(true);

        mockMvc.perform(delete("/api/v1/categorias-productos/{id}", id))
                .andExpect(status().isNoContent());

        verify(categoriaProductoService, times(1)).eliminar(id);
    }

    @Test
    @DisplayName("DELETE /api/v1/categorias-productos/{id} - Debe retornar 404 cuando no existe")
    void testEliminarCategoria_NoExiste() throws Exception {
        int id = faker.number().positive();
        when(categoriaProductoService.eliminar(id)).thenReturn(false);

        mockMvc.perform(delete("/api/v1/categorias-productos/{id}", id))
                .andExpect(status().isNotFound());

        verify(categoriaProductoService, times(1)).eliminar(id);
    }
}
