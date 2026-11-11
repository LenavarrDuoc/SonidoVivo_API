package cl.duoc.msproductos.controllers;

import cl.duoc.msproductos.dto.ProductoInputDTO;
import cl.duoc.msproductos.dto.ProductoResponseDTO;
import cl.duoc.msproductos.dto.ProductoUpdateDTO;
import cl.duoc.msproductos.services.ProductoService;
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
@DisplayName("Pruebas Unitarias - ProductoRestController")
class ProductoRestControllerTest {

    private MockMvc mockMvc;

    @Mock
    private ProductoService productoService;

    @InjectMocks
    private ProductoRestController productoRestController;

    private ObjectMapper objectMapper;
    private Faker faker;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(productoRestController).build();
        objectMapper = new ObjectMapper();
        faker = new Faker();
    }

    private ProductoResponseDTO crearResponseDTO(Integer id, String nombre, boolean activo) {
        return ProductoResponseDTO.builder()
                .id(id)
                .nombre(nombre)
                .descripcion(faker.lorem().sentence())
                .caracteristicas(List.of("Garantía 1 año", "Importado"))
                .precio(faker.number().numberBetween(50000, 800000))
                .stock(faker.number().numberBetween(1, 20))
                .imagenUri(faker.internet().url())
                .activo(activo ? "Disponible" : "No disponible")
                .categoriaProducto("Instrumentos")
                .build();
    }

    @Test
    @DisplayName("GET /api/v1/productos - Debe retornar 200 y lista de productos")
    void testListarTodos() throws Exception {
        ProductoResponseDTO p1 = crearResponseDTO(1, faker.music().instrument(), true);
        ProductoResponseDTO p2 = crearResponseDTO(2, faker.music().instrument(), false);

        when(productoService.obtenerTodos()).thenReturn(List.of(p1, p2));

        mockMvc.perform(get("/api/v1/productos")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].id", is(1)))
                .andExpect(jsonPath("$[0].nombre", is(p1.getNombre())))
                .andExpect(jsonPath("$[1].id", is(2)))
                .andExpect(jsonPath("$[1].nombre", is(p2.getNombre())));

        verify(productoService, times(1)).obtenerTodos();
    }

    @Test
    @DisplayName("GET /api/v1/productos/activos - Debe retornar 200 y productos activos")
    void testListarActivos() throws Exception {
        ProductoResponseDTO p1 = crearResponseDTO(1, faker.music().instrument(), true);

        when(productoService.obtenerActivos()).thenReturn(List.of(p1));

        mockMvc.perform(get("/api/v1/productos/activos")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].activo", is("Disponible")));

        verify(productoService, times(1)).obtenerActivos();
    }

    @Test
    @DisplayName("GET /api/v1/productos/{id} - Debe retornar 200 cuando el producto existe")
    void testObtenerPorId_Existe() throws Exception {
        int id = faker.number().positive();
        ProductoResponseDTO p = crearResponseDTO(id, faker.music().instrument(), true);

        when(productoService.obtenerPorId(id)).thenReturn(p);

        mockMvc.perform(get("/api/v1/productos/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(id)))
                .andExpect(jsonPath("$.nombre", is(p.getNombre())));

        verify(productoService, times(1)).obtenerPorId(id);
    }

    @Test
    @DisplayName("GET /api/v1/productos/{id} - Debe retornar 404 cuando el producto no existe")
    void testObtenerPorId_NoExiste() throws Exception {
        int id = faker.number().positive();

        when(productoService.obtenerPorId(id)).thenReturn(null);

        mockMvc.perform(get("/api/v1/productos/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());

        verify(productoService, times(1)).obtenerPorId(id);
    }

    @Test
    @DisplayName("POST /api/v1/productos - Debe retornar 201 y el producto creado")
    void testCrearProducto() throws Exception {
        String nombre = faker.music().instrument();
        ProductoInputDTO inputDTO = ProductoInputDTO.builder()
                .nombre(nombre)
                .descripcion(faker.lorem().paragraph())
                .caracteristicas(List.of("Alta calidad", "Garantía de por vida"))
                .precio(faker.number().numberBetween(10000, 500000))
                .stock(faker.number().numberBetween(1, 30))
                .imagenUri(faker.internet().url())
                .activo(true)
                .idCategoriaProducto(1)
                .build();

        ProductoResponseDTO responseDTO = crearResponseDTO(10, nombre, true);

        when(productoService.guardar(any(ProductoInputDTO.class))).thenReturn(responseDTO);

        mockMvc.perform(post("/api/v1/productos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(inputDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", is(10)))
                .andExpect(jsonPath("$.nombre", is(nombre)));

        verify(productoService, times(1)).guardar(any(ProductoInputDTO.class));
    }

    @Test
    @DisplayName("PUT /api/v1/productos/{id} - Debe retornar 200 cuando actualiza exitosamente")
    void testActualizarProducto_Existe() throws Exception {
        int id = faker.number().positive();
        String nuevoNombre = faker.music().instrument() + " Modificada";

        ProductoUpdateDTO updateDTO = ProductoUpdateDTO.builder()
                .nombre(nuevoNombre)
                .descripcion("Descripción actualizada con DataFaker")
                .caracteristicas(List.of("Edición especial"))
                .precio(350000)
                .stock(5)
                .imagenUri("https://sonidovivo.cl/imagen.jpg")
                .activo(true)
                .idCategoriaProducto(1)
                .build();

        ProductoResponseDTO responseDTO = crearResponseDTO(id, nuevoNombre, true);

        when(productoService.actualizar(eq(id), any(ProductoUpdateDTO.class))).thenReturn(Optional.of(responseDTO));

        mockMvc.perform(put("/api/v1/productos/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(id)))
                .andExpect(jsonPath("$.nombre", is(nuevoNombre)));

        verify(productoService, times(1)).actualizar(eq(id), any(ProductoUpdateDTO.class));
    }

    @Test
    @DisplayName("PUT /api/v1/productos/{id} - Debe retornar 404 cuando no encuentra el producto")
    void testActualizarProducto_NoExiste() throws Exception {
        int id = faker.number().positive();
        ProductoUpdateDTO updateDTO = ProductoUpdateDTO.builder()
                .nombre("Bajo Eléctrico 5 Cuerdas")
                .descripcion("Descripción de prueba")
                .caracteristicas(List.of("5 cuerdas"))
                .precio(299990)
                .stock(2)
                .imagenUri("https://sonidovivo.cl/bajo.jpg")
                .activo(true)
                .idCategoriaProducto(1)
                .build();

        when(productoService.actualizar(eq(id), any(ProductoUpdateDTO.class))).thenReturn(Optional.empty());

        mockMvc.perform(put("/api/v1/productos/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateDTO)))
                .andExpect(status().isNotFound());

        verify(productoService, times(1)).actualizar(eq(id), any(ProductoUpdateDTO.class));
    }

    @Test
    @DisplayName("DELETE /api/v1/productos/{id} - Debe retornar 204 No Content cuando se elimina")
    void testEliminarProducto_Existe() throws Exception {
        int id = faker.number().positive();
        when(productoService.eliminar(id)).thenReturn(true);

        mockMvc.perform(delete("/api/v1/productos/{id}", id))
                .andExpect(status().isNoContent());

        verify(productoService, times(1)).eliminar(id);
    }

    @Test
    @DisplayName("DELETE /api/v1/productos/{id} - Debe retornar 404 Not Found cuando no existe")
    void testEliminarProducto_NoExiste() throws Exception {
        int id = faker.number().positive();
        when(productoService.eliminar(id)).thenReturn(false);

        mockMvc.perform(delete("/api/v1/productos/{id}", id))
                .andExpect(status().isNotFound());

        verify(productoService, times(1)).eliminar(id);
    }
}
