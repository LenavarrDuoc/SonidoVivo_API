package cl.duoc.mscarrito.controllers;

import cl.duoc.mscarrito.dto.CarritoDetalleInputDTO;
import cl.duoc.mscarrito.dto.CarritoInputDTO;
import cl.duoc.mscarrito.dto.CarritoResponseDTO;
import cl.duoc.mscarrito.services.CarritoService;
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

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Pruebas Unitarias - CarritoRestController")
class CarritoRestControllerTest {

    private MockMvc mockMvc;

    @Mock
    private CarritoService carritoService;

    @InjectMocks
    private CarritoRestController carritoRestController;

    private ObjectMapper objectMapper;
    private Faker faker;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(carritoRestController).build();
        objectMapper = new ObjectMapper();
        faker = new Faker();
    }

    private CarritoResponseDTO crearResponseDTO(Integer idCarrito, Integer idUsuario) {
        return CarritoResponseDTO.builder()
                .idCarrito(idCarrito)
                .idUsuario(idUsuario)
                .totalItems(2)
                .total(200000)
                .build();
    }

    @Test
    @DisplayName("GET /api/v1/carritos - Debe retornar 200 y la lista de todos los carritos DTO")
    void testListarTodos() throws Exception {
        CarritoResponseDTO c1 = crearResponseDTO(1, 10);
        CarritoResponseDTO c2 = crearResponseDTO(2, 20);

        when(carritoService.obtenerTodosDTO()).thenReturn(List.of(c1, c2));

        mockMvc.perform(get("/api/v1/carritos")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].idCarrito", is(1)))
                .andExpect(jsonPath("$[1].idCarrito", is(2)));

        verify(carritoService, times(1)).obtenerTodosDTO();
    }

    @Test
    @DisplayName("GET /api/v1/carritos/{id} - Debe retornar 200 cuando el carrito existe")
    void testObtenerPorId_Existe() throws Exception {
        int id = faker.number().positive();
        CarritoResponseDTO dto = crearResponseDTO(id, 1);

        when(carritoService.obtenerPorIdDTO(id)).thenReturn(dto);

        mockMvc.perform(get("/api/v1/carritos/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idCarrito", is(id)));

        verify(carritoService, times(1)).obtenerPorIdDTO(id);
    }

    @Test
    @DisplayName("GET /api/v1/carritos/{id} - Debe retornar 404 cuando el carrito no existe")
    void testObtenerPorId_NoExiste() throws Exception {
        int id = faker.number().positive();

        when(carritoService.obtenerPorIdDTO(id)).thenReturn(null);

        mockMvc.perform(get("/api/v1/carritos/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());

        verify(carritoService, times(1)).obtenerPorIdDTO(id);
    }

    @Test
    @DisplayName("GET /api/v1/carritos/by-usuario/{idUsuario} - Debe retornar 200 cuando el carrito del usuario existe")
    void testObtenerPorIdUsuario_Existe() throws Exception {
        int idUsuario = faker.number().positive();
        CarritoResponseDTO dto = crearResponseDTO(10, idUsuario);

        when(carritoService.obtenerPorIdUsuarioDTO(idUsuario)).thenReturn(dto);

        mockMvc.perform(get("/api/v1/carritos/by-usuario/{idUsuario}", idUsuario)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idUsuario", is(idUsuario)));

        verify(carritoService, times(1)).obtenerPorIdUsuarioDTO(idUsuario);
    }

    @Test
    @DisplayName("POST /api/v1/carritos - Debe retornar 200 OK y el carrito procesado")
    void testCrearCarrito() throws Exception {
        int idUsuario = faker.number().positive();
        CarritoInputDTO inputDTO = new CarritoInputDTO();
        inputDTO.setIdUsuario(idUsuario);

        CarritoResponseDTO responseDTO = crearResponseDTO(1, idUsuario);

        when(carritoService.guardar(any(CarritoInputDTO.class))).thenReturn(responseDTO);

        mockMvc.perform(post("/api/v1/carritos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(inputDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idCarrito", is(1)))
                .andExpect(jsonPath("$.idUsuario", is(idUsuario)));

        verify(carritoService, times(1)).guardar(any(CarritoInputDTO.class));
    }

    @Test
    @DisplayName("POST /api/v1/carritos/{idCarrito}/items - Debe retornar 200 y el carrito actualizado al agregar item")
    void testAgregarItem() throws Exception {
        int idCarrito = faker.number().positive();
        CarritoDetalleInputDTO itemDTO = new CarritoDetalleInputDTO();
        itemDTO.setIdProducto(1);
        itemDTO.setCantidad(2);

        CarritoResponseDTO responseDTO = crearResponseDTO(idCarrito, 1);

        doNothing().when(carritoService).agregarItem(eq(idCarrito), any(CarritoDetalleInputDTO.class));
        when(carritoService.obtenerPorIdDTO(idCarrito)).thenReturn(responseDTO);

        mockMvc.perform(post("/api/v1/carritos/{idCarrito}/items", idCarrito)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(itemDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idCarrito", is(idCarrito)));

        verify(carritoService, times(1)).agregarItem(eq(idCarrito), any(CarritoDetalleInputDTO.class));
        verify(carritoService, times(1)).obtenerPorIdDTO(idCarrito);
    }

    @Test
    @DisplayName("PUT /api/v1/carritos/{idCarrito}/items/{idProducto} - Debe retornar 200 tras actualizar la cantidad")
    void testActualizarCantidad() throws Exception {
        int idCarrito = faker.number().positive();
        int idProducto = faker.number().positive();
        int nuevaCantidad = 5;

        CarritoResponseDTO responseDTO = crearResponseDTO(idCarrito, 1);

        doNothing().when(carritoService).actualizarCantidad(idCarrito, idProducto, nuevaCantidad);
        when(carritoService.obtenerPorIdDTO(idCarrito)).thenReturn(responseDTO);

        mockMvc.perform(put("/api/v1/carritos/{idCarrito}/items/{idProducto}", idCarrito, idProducto)
                        .param("cantidad", String.valueOf(nuevaCantidad))
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idCarrito", is(idCarrito)));

        verify(carritoService, times(1)).actualizarCantidad(idCarrito, idProducto, nuevaCantidad);
    }

    @Test
    @DisplayName("DELETE /api/v1/carritos/{id} - Debe retornar 204 No Content cuando elimina el carrito")
    void testEliminar_Existe() throws Exception {
        int id = faker.number().positive();
        when(carritoService.eliminar(id)).thenReturn(true);

        mockMvc.perform(delete("/api/v1/carritos/{id}", id))
                .andExpect(status().isNoContent());

        verify(carritoService, times(1)).eliminar(id);
    }

    @Test
    @DisplayName("DELETE /api/v1/carritos/{id} - Debe retornar 404 Not Found cuando el carrito no existe")
    void testEliminar_NoExiste() throws Exception {
        int id = faker.number().positive();
        when(carritoService.eliminar(id)).thenReturn(false);

        mockMvc.perform(delete("/api/v1/carritos/{id}", id))
                .andExpect(status().isNotFound());

        verify(carritoService, times(1)).eliminar(id);
    }

    @Test
    @DisplayName("DELETE /api/v1/carritos/{idCarrito}/items/{idProducto} - Debe retornar 200 tras eliminar el item")
    void testEliminarItem() throws Exception {
        int idCarrito = faker.number().positive();
        int idProducto = faker.number().positive();

        CarritoResponseDTO responseDTO = crearResponseDTO(idCarrito, 1);

        doNothing().when(carritoService).eliminarItem(idCarrito, idProducto);
        when(carritoService.obtenerPorIdDTO(idCarrito)).thenReturn(responseDTO);

        mockMvc.perform(delete("/api/v1/carritos/{idCarrito}/items/{idProducto}", idCarrito, idProducto))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idCarrito", is(idCarrito)));

        verify(carritoService, times(1)).eliminarItem(idCarrito, idProducto);
    }
}