package cl.duoc.msventas.controllers;

import cl.duoc.msventas.dto.VentaRequestDTO;
import cl.duoc.msventas.dto.VentaResponseDTO;
import cl.duoc.msventas.dto.VentaUpdateDTO;
import cl.duoc.msventas.exceptions.GlobalExceptionHandler;
import cl.duoc.msventas.services.VentaService;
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
@DisplayName("Pruebas Unitarias - VentaRestController")
class VentaRestControllerTest {

    private MockMvc mockMvc;

    @Mock
    private VentaService ventaService;

    @InjectMocks
    private VentaRestController ventaRestController;

    private ObjectMapper objectMapper;
    private Faker faker;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(ventaRestController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
        objectMapper = new ObjectMapper();
        faker = new Faker();
    }

    private VentaResponseDTO crearResponseDTO(Integer idVenta, Integer idUsuario) {
        return VentaResponseDTO.builder()
                .idVenta(idVenta)
                .codigoSeguimiento("VTA-" + faker.bothify("????####").toUpperCase())
                .idUsuario(idUsuario)
                .subtotal(100000)
                .iva(19000)
                .total(119000)
                .estadoEnvio("Registrado")
                .fechaVenta("16/11/2026 10:00:00")
                .build();
    }

    @Test
    @DisplayName("GET /api/v1/ventas - Debe retornar 200 y la lista de todas las ventas")
    void testListarTodos() throws Exception {
        VentaResponseDTO v1 = crearResponseDTO(1, 10);
        VentaResponseDTO v2 = crearResponseDTO(2, 20);

        when(ventaService.obtenerTodosDTO()).thenReturn(List.of(v1, v2));

        mockMvc.perform(get("/api/v1/ventas")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].idVenta", is(1)))
                .andExpect(jsonPath("$[1].idVenta", is(2)));

        verify(ventaService, times(1)).obtenerTodosDTO();
    }

    @Test
    @DisplayName("GET /api/v1/ventas/{idVenta} - Debe retornar 200 cuando la venta existe")
    void testObtenerPorId_Existe() throws Exception {
        VentaResponseDTO dto = crearResponseDTO(1, 10);

        when(ventaService.obtenerPorIdDTO(1)).thenReturn(Optional.of(dto));

        mockMvc.perform(get("/api/v1/ventas/1")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idVenta", is(1)))
                .andExpect(jsonPath("$.idUsuario", is(10)))
                .andExpect(jsonPath("$.total", is(119000)));

        verify(ventaService, times(1)).obtenerPorIdDTO(1);
    }

    @Test
    @DisplayName("GET /api/v1/ventas/{idVenta} - Debe retornar 404 cuando la venta no existe")
    void testObtenerPorId_NoExiste() throws Exception {
        when(ventaService.obtenerPorIdDTO(99)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/v1/ventas/99")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());

        verify(ventaService, times(1)).obtenerPorIdDTO(99);
    }

    @Test
    @DisplayName("GET /api/v1/ventas/codigo/{codigo} - Debe retornar 200 cuando la venta existe por código")
    void testObtenerPorCodigoSeguimiento_Existe() throws Exception {
        String codigo = "VTA-ABCD1234";
        VentaResponseDTO dto = crearResponseDTO(1, 10);
        dto.setCodigoSeguimiento(codigo);

        when(ventaService.obtenerPorCodigoSeguimientoDTO(codigo)).thenReturn(Optional.of(dto));

        mockMvc.perform(get("/api/v1/ventas/codigo/" + codigo)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.codigoSeguimiento", is(codigo)));

        verify(ventaService, times(1)).obtenerPorCodigoSeguimientoDTO(codigo);
    }

    @Test
    @DisplayName("GET /api/v1/ventas/codigo/{codigo} - Debe retornar 404 cuando el código no existe")
    void testObtenerPorCodigoSeguimiento_NoExiste() throws Exception {
        String codigo = "VTA-INEXISTENTE";
        when(ventaService.obtenerPorCodigoSeguimientoDTO(codigo)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/v1/ventas/codigo/" + codigo)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());

        verify(ventaService, times(1)).obtenerPorCodigoSeguimientoDTO(codigo);
    }

    @Test
    @DisplayName("GET /api/v1/ventas/usuario/{idUsuario} - Debe retornar 200 y las ventas del usuario")
    void testListarPorUsuario() throws Exception {
        Integer idUsuario = 15;
        VentaResponseDTO dto = crearResponseDTO(1, idUsuario);

        when(ventaService.obtenerPorIdUsuarioDTO(idUsuario)).thenReturn(List.of(dto));

        mockMvc.perform(get("/api/v1/ventas/usuario/" + idUsuario)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].idUsuario", is(idUsuario)));

        verify(ventaService, times(1)).obtenerPorIdUsuarioDTO(idUsuario);
    }

    @Test
    @DisplayName("POST /api/v1/ventas - Debe retornar 201 Created al registrar venta válida")
    void testCrear_Exitoso() throws Exception {
        VentaRequestDTO request = new VentaRequestDTO();
        request.setIdUsuario(5);

        VentaResponseDTO responseDTO = crearResponseDTO(10, 5);

        when(ventaService.crearVenta(any(VentaRequestDTO.class))).thenReturn(responseDTO);

        mockMvc.perform(post("/api/v1/ventas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.idVenta", is(10)))
                .andExpect(jsonPath("$.idUsuario", is(5)));

        verify(ventaService, times(1)).crearVenta(any(VentaRequestDTO.class));
    }

    @Test
    @DisplayName("POST /api/v1/ventas - Debe retornar 400 Bad Request cuando idUsuario es null")
    void testCrear_ValidacionFallida() throws Exception {
        VentaRequestDTO request = new VentaRequestDTO();
        request.setIdUsuario(null);

        mockMvc.perform(post("/api/v1/ventas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.idUsuario").exists());

        verify(ventaService, never()).crearVenta(any());
    }

    @Test
    @DisplayName("PATCH /api/v1/ventas/{idVenta}/estado - Debe retornar 200 al actualizar estado correctamente")
    void testActualizarEstado_Exitoso() throws Exception {
        VentaUpdateDTO updateDTO = new VentaUpdateDTO();
        updateDTO.setEstadoEnvio("Enviado");

        VentaResponseDTO responseDTO = crearResponseDTO(1, 10);
        responseDTO.setEstadoEnvio("Enviado");

        when(ventaService.actualizarEstado(eq(1), any(VentaUpdateDTO.class))).thenReturn(responseDTO);

        mockMvc.perform(patch("/api/v1/ventas/1/estado")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estadoEnvio", is("Enviado")));

        verify(ventaService, times(1)).actualizarEstado(eq(1), any(VentaUpdateDTO.class));
    }

    @Test
    @DisplayName("PATCH /api/v1/ventas/{idVenta}/estado - Debe retornar 400 Bad Request con estado inválido")
    void testActualizarEstado_Invalido() throws Exception {
        VentaUpdateDTO updateDTO = new VentaUpdateDTO();
        updateDTO.setEstadoEnvio("EstadoDesconocido");

        mockMvc.perform(patch("/api/v1/ventas/1/estado")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateDTO)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.estadoEnvio").exists());

        verify(ventaService, never()).actualizarEstado(any(), any());
    }

    @Test
    @DisplayName("DELETE /api/v1/ventas/{idVenta} - Debe retornar 204 No Content cuando se elimina con éxito")
    void testEliminar_Exitoso() throws Exception {
        when(ventaService.eliminar(1)).thenReturn(true);

        mockMvc.perform(delete("/api/v1/ventas/1")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNoContent());

        verify(ventaService, times(1)).eliminar(1);
    }

    @Test
    @DisplayName("DELETE /api/v1/ventas/{idVenta} - Debe retornar 404 Not Found cuando la venta a eliminar no existe")
    void testEliminar_NoExiste() throws Exception {
        when(ventaService.eliminar(99)).thenReturn(false);

        mockMvc.perform(delete("/api/v1/ventas/99")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());

        verify(ventaService, times(1)).eliminar(99);
    }
}
