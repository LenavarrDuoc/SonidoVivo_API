package cl.duoc.msventas.mappers;

import cl.duoc.msventas.clients.ProductoClient;
import cl.duoc.msventas.clients.UsuarioClient;
import cl.duoc.msventas.dto.ProductoResponseDTO;
import cl.duoc.msventas.dto.UsuarioResponseDTO;
import cl.duoc.msventas.dto.VentaResponseDTO;
import cl.duoc.msventas.models.Venta;
import cl.duoc.msventas.models.VentaDetalle;
import net.datafaker.Faker;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Pruebas Unitarias - VentaMapper")
class VentaMapperTest {

    @Mock
    private UsuarioClient usuarioClient;

    @Mock
    private ProductoClient productoClient;

    @InjectMocks
    private VentaMapper ventaMapper;

    private Faker faker;

    @BeforeEach
    void setUp() {
        faker = new Faker();
    }

    @Test
    @DisplayName("Debe mapear Venta a VentaResponseDTO enriqueciendo con Feign de Usuario y Producto")
    void testToDTO_Exitoso() {
        Integer idVenta = faker.number().positive();
        String codigo = "VTA-" + faker.bothify("????####").toUpperCase();
        Integer idUsuario = faker.number().positive();
        Integer idProducto = faker.number().positive();
        LocalDateTime fecha = LocalDateTime.of(2026, 11, 16, 10, 30, 0);

        Venta venta = Venta.builder()
                .idVenta(idVenta)
                .codigoSeguimiento(codigo)
                .idUsuario(idUsuario)
                .subtotal(100000)
                .iva(19000)
                .total(119000)
                .estadoEnvio("Registrado")
                .fechaVenta(fecha)
                .detalles(new ArrayList<>())
                .build();

        VentaDetalle detalle = VentaDetalle.builder()
                .idDetalle(1)
                .venta(venta)
                .idProducto(idProducto)
                .precioUnitario(50000)
                .cantidad(2)
                .subtotalLinea(100000)
                .build();

        venta.getDetalles().add(detalle);

        UsuarioResponseDTO usuarioDTO = UsuarioResponseDTO.builder()
                .idUsuario(idUsuario)
                .pnombre(faker.name().firstName())
                .apaterno(faker.name().lastName())
                .correo(faker.internet().emailAddress())
                .build();

        ProductoResponseDTO productoDTO = ProductoResponseDTO.builder()
                .id(idProducto)
                .nombre(faker.music().instrument())
                .precio(50000)
                .stock(10)
                .activo("Disponible")
                .build();

        when(usuarioClient.obtenerPorId(idUsuario)).thenReturn(usuarioDTO);
        when(productoClient.obtenerPorId(idProducto)).thenReturn(productoDTO);

        VentaResponseDTO resultado = ventaMapper.toDTO(venta);

        assertNotNull(resultado);
        assertEquals(idVenta, resultado.getIdVenta());
        assertEquals(codigo, resultado.getCodigoSeguimiento());
        assertEquals(idUsuario, resultado.getIdUsuario());
        assertEquals(100000, resultado.getSubtotal());
        assertEquals(19000, resultado.getIva());
        assertEquals(119000, resultado.getTotal());
        assertEquals("Registrado", resultado.getEstadoEnvio());
        assertEquals("16/11/2026 10:30:00", resultado.getFechaVenta());

        assertNotNull(resultado.getUsuarioInfo());
        assertEquals(idUsuario, resultado.getUsuarioInfo().getIdUsuario());

        assertNotNull(resultado.getItems());
        assertEquals(1, resultado.getItems().size());
        assertEquals(idProducto, resultado.getItems().get(0).getIdProducto());
        assertEquals(50000, resultado.getItems().get(0).getPrecioUnitario());
        assertEquals(2, resultado.getItems().get(0).getCantidad());
        assertEquals(100000, resultado.getItems().get(0).getSubtotalLinea());
        assertNotNull(resultado.getItems().get(0).getProductoInfo());

        verify(usuarioClient, times(1)).obtenerPorId(idUsuario);
        verify(productoClient, times(1)).obtenerPorId(idProducto);
    }

    @Test
    @DisplayName("Debe manejar fallo de Feign de Usuario sin romper el mapeo principal")
    void testToDTO_FalloUsuarioClient() {
        Integer idVenta = 1;
        Integer idUsuario = 99;

        Venta venta = Venta.builder()
                .idVenta(idVenta)
                .codigoSeguimiento("VTA-ERR01")
                .idUsuario(idUsuario)
                .subtotal(50000)
                .iva(9500)
                .total(59500)
                .estadoEnvio("Registrado")
                .fechaVenta(LocalDateTime.now())
                .detalles(new ArrayList<>())
                .build();

        when(usuarioClient.obtenerPorId(idUsuario)).thenThrow(new RuntimeException("ms-usuarios no disponible"));

        VentaResponseDTO resultado = ventaMapper.toDTO(venta);

        assertNotNull(resultado);
        assertEquals(idVenta, resultado.getIdVenta());
        assertNull(resultado.getUsuarioInfo());
        verify(usuarioClient, times(1)).obtenerPorId(idUsuario);
    }

    @Test
    @DisplayName("Debe manejar fallo de Feign de Producto sin romper el mapeo principal")
    void testToDTO_FalloProductoClient() {
        Integer idVenta = 1;
        Integer idUsuario = 10;
        Integer idProducto = 88;

        Venta venta = Venta.builder()
                .idVenta(idVenta)
                .codigoSeguimiento("VTA-ERR02")
                .idUsuario(idUsuario)
                .subtotal(50000)
                .iva(9500)
                .total(59500)
                .estadoEnvio("Registrado")
                .fechaVenta(LocalDateTime.now())
                .detalles(new ArrayList<>())
                .build();

        VentaDetalle detalle = VentaDetalle.builder()
                .idDetalle(1)
                .venta(venta)
                .idProducto(idProducto)
                .precioUnitario(50000)
                .cantidad(1)
                .subtotalLinea(50000)
                .build();
        venta.getDetalles().add(detalle);

        when(usuarioClient.obtenerPorId(idUsuario)).thenReturn(null);
        when(productoClient.obtenerPorId(idProducto)).thenThrow(new RuntimeException("ms-productos no disponible"));

        VentaResponseDTO resultado = ventaMapper.toDTO(venta);

        assertNotNull(resultado);
        assertEquals(1, resultado.getItems().size());
        assertNull(resultado.getItems().get(0).getProductoInfo());
        verify(productoClient, times(1)).obtenerPorId(idProducto);
    }

    @Test
    @DisplayName("Debe manejar venta con detalles null sin lanzar NullPointerException")
    void testToDTO_DetallesNull() {
        Venta venta = Venta.builder()
                .idVenta(1)
                .codigoSeguimiento("VTA-NULL")
                .idUsuario(1)
                .subtotal(0)
                .iva(0)
                .total(0)
                .estadoEnvio("Registrado")
                .fechaVenta(LocalDateTime.now())
                .detalles(null)
                .build();

        when(usuarioClient.obtenerPorId(1)).thenReturn(null);

        VentaResponseDTO resultado = ventaMapper.toDTO(venta);

        assertNotNull(resultado);
        assertNotNull(resultado.getItems());
        assertTrue(resultado.getItems().isEmpty());
    }

    @Test
    @DisplayName("Debe asignar 'Fecha no disponible' si fechaVenta es null")
    void testToDTO_FechaNull() {
        Venta venta = Venta.builder()
                .idVenta(1)
                .codigoSeguimiento("VTA-FECHA")
                .idUsuario(1)
                .subtotal(0)
                .iva(0)
                .total(0)
                .estadoEnvio("Registrado")
                .fechaVenta(null)
                .detalles(new ArrayList<>())
                .build();

        when(usuarioClient.obtenerPorId(1)).thenReturn(null);

        VentaResponseDTO resultado = ventaMapper.toDTO(venta);

        assertNotNull(resultado);
        assertEquals("Fecha no disponible", resultado.getFechaVenta());
    }
}
