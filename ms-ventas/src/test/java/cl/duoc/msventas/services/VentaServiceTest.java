package cl.duoc.msventas.services;

import cl.duoc.msventas.clients.CarritoClient;
import cl.duoc.msventas.clients.ProductoClient;
import cl.duoc.msventas.dto.*;
import cl.duoc.msventas.mappers.VentaMapper;
import cl.duoc.msventas.models.Venta;
import cl.duoc.msventas.models.VentaDetalle;
import cl.duoc.msventas.repositories.VentaRepository;
import net.datafaker.Faker;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Pruebas Unitarias - VentaService")
class VentaServiceTest {

    @Mock
    private VentaRepository ventaRepository;

    @Mock
    private VentaMapper ventaMapper;

    @Mock
    private ProductoClient productoClient;

    @Mock
    private CarritoClient carritoClient;

    @InjectMocks
    private VentaService ventaService;

    private Faker faker;

    @BeforeEach
    void setUp() {
        faker = new Faker();
    }

    private Venta crearVentaFicticia(Integer idVenta, Integer idUsuario) {
        return Venta.builder()
                .idVenta(idVenta)
                .codigoSeguimiento("VTA-TEST" + idVenta)
                .idUsuario(idUsuario)
                .subtotal(100000)
                .iva(19000)
                .total(119000)
                .estadoEnvio("Registrado")
                .fechaVenta(LocalDateTime.now())
                .detalles(new ArrayList<>())
                .build();
    }

    @Test
    @DisplayName("Debe listar todas las ventas mapeadas a DTO")
    void testObtenerTodosDTO() {
        Venta v1 = crearVentaFicticia(1, 10);
        Venta v2 = crearVentaFicticia(2, 20);

        when(ventaRepository.findAll()).thenReturn(List.of(v1, v2));
        when(ventaMapper.toDTO(v1)).thenReturn(VentaResponseDTO.builder().idVenta(1).build());
        when(ventaMapper.toDTO(v2)).thenReturn(VentaResponseDTO.builder().idVenta(2).build());

        List<VentaResponseDTO> resultado = ventaService.obtenerTodosDTO();

        assertNotNull(resultado);
        assertEquals(2, resultado.size());
        verify(ventaRepository, times(1)).findAll();
        verify(ventaMapper, times(2)).toDTO(any(Venta.class));
    }

    @Test
    @DisplayName("Debe obtener venta por ID cuando existe")
    void testObtenerPorIdDTO_Existe() {
        Venta v = crearVentaFicticia(1, 10);
        VentaResponseDTO dto = VentaResponseDTO.builder().idVenta(1).build();

        when(ventaRepository.findById(1)).thenReturn(Optional.of(v));
        when(ventaMapper.toDTO(v)).thenReturn(dto);

        Optional<VentaResponseDTO> resultado = ventaService.obtenerPorIdDTO(1);

        assertTrue(resultado.isPresent());
        assertEquals(1, resultado.get().getIdVenta());
        verify(ventaRepository, times(1)).findById(1);
    }

    @Test
    @DisplayName("Debe retornar Optional.empty() cuando la venta por ID no existe")
    void testObtenerPorIdDTO_NoExiste() {
        when(ventaRepository.findById(99)).thenReturn(Optional.empty());

        Optional<VentaResponseDTO> resultado = ventaService.obtenerPorIdDTO(99);

        assertFalse(resultado.isPresent());
        verify(ventaRepository, times(1)).findById(99);
    }

    @Test
    @DisplayName("Debe obtener venta por código de seguimiento cuando existe")
    void testObtenerPorCodigoSeguimientoDTO_Existe() {
        String codigo = "VTA-ABCD1234";
        Venta v = crearVentaFicticia(1, 10);
        v.setCodigoSeguimiento(codigo);
        VentaResponseDTO dto = VentaResponseDTO.builder().idVenta(1).codigoSeguimiento(codigo).build();

        when(ventaRepository.findByCodigoSeguimiento(codigo)).thenReturn(Optional.of(v));
        when(ventaMapper.toDTO(v)).thenReturn(dto);

        Optional<VentaResponseDTO> resultado = ventaService.obtenerPorCodigoSeguimientoDTO(codigo);

        assertTrue(resultado.isPresent());
        assertEquals(codigo, resultado.get().getCodigoSeguimiento());
        verify(ventaRepository, times(1)).findByCodigoSeguimiento(codigo);
    }

    @Test
    @DisplayName("Debe retornar Optional.empty() cuando el código de seguimiento no existe")
    void testObtenerPorCodigoSeguimientoDTO_NoExiste() {
        String codigo = "VTA-INEXISTENTE";
        when(ventaRepository.findByCodigoSeguimiento(codigo)).thenReturn(Optional.empty());

        Optional<VentaResponseDTO> resultado = ventaService.obtenerPorCodigoSeguimientoDTO(codigo);

        assertFalse(resultado.isPresent());
        verify(ventaRepository, times(1)).findByCodigoSeguimiento(codigo);
    }

    @Test
    @DisplayName("Debe listar las ventas de un usuario específico")
    void testObtenerPorIdUsuarioDTO() {
        Integer idUsuario = 15;
        Venta v1 = crearVentaFicticia(1, idUsuario);

        when(ventaRepository.findByIdUsuario(idUsuario)).thenReturn(List.of(v1));
        when(ventaMapper.toDTO(v1)).thenReturn(VentaResponseDTO.builder().idVenta(1).idUsuario(idUsuario).build());

        List<VentaResponseDTO> resultado = ventaService.obtenerPorIdUsuarioDTO(idUsuario);

        assertNotNull(resultado);
        assertEquals(1, resultado.size());
        assertEquals(idUsuario, resultado.get(0).getIdUsuario());
        verify(ventaRepository, times(1)).findByIdUsuario(idUsuario);
    }

    @Test
    @DisplayName("Debe crear venta exitosamente con orquestación completa de stock y vaciado de carrito")
    void testCrearVenta_Exitoso() {
        Integer idUsuario = faker.number().positive();
        VentaRequestDTO request = new VentaRequestDTO();
        request.setIdUsuario(idUsuario);

        CarritoDetalleResponseDTO item1 = CarritoDetalleResponseDTO.builder()
                .idProducto(101)
                .cantidad(2)
                .precioUnitario(50000)
                .subtotal(100000)
                .build();
        CarritoDetalleResponseDTO item2 = CarritoDetalleResponseDTO.builder()
                .idProducto(102)
                .cantidad(1)
                .precioUnitario(80000)
                .subtotal(80000)
                .build();

        CarritoResponseDTO carrito = CarritoResponseDTO.builder()
                .idCarrito(1)
                .idUsuario(idUsuario)
                .items(List.of(item1, item2))
                .subtotal(180000)
                .iva(34200)
                .total(214200)
                .build();

        when(carritoClient.obtenerPorIdUsuario(idUsuario)).thenReturn(carrito);

        Venta ventaGuardada = crearVentaFicticia(1, idUsuario);
        when(ventaRepository.save(any(Venta.class))).thenReturn(ventaGuardada);

        VentaResponseDTO responseEsperado = VentaResponseDTO.builder()
                .idVenta(1)
                .idUsuario(idUsuario)
                .total(214200)
                .build();
        when(ventaMapper.toDTO(ventaGuardada)).thenReturn(responseEsperado);

        VentaResponseDTO resultado = ventaService.crearVenta(request);

        assertNotNull(resultado);
        assertEquals(1, resultado.getIdVenta());
        assertEquals(214200, resultado.getTotal());

        // Verificar descuento de stock para cada item
        verify(productoClient, times(1)).ajustarStock(eq(101), any(ProductoStockUpdateDTO.class));
        verify(productoClient, times(1)).ajustarStock(eq(102), any(ProductoStockUpdateDTO.class));

        // Verificar guardado en BD
        verify(ventaRepository, times(1)).save(any(Venta.class));

        // Verificar vaciado de carrito
        verify(carritoClient, times(1)).vaciarCarrito(idUsuario);
    }

    @Test
    @DisplayName("Debe lanzar IllegalStateException si falla la comunicación con ms-carrito")
    void testCrearVenta_ErrorComunicacionCarrito() {
        Integer idUsuario = 1;
        VentaRequestDTO request = new VentaRequestDTO();
        request.setIdUsuario(idUsuario);

        when(carritoClient.obtenerPorIdUsuario(idUsuario)).thenThrow(new RuntimeException("Error en ms-carrito"));

        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> ventaService.crearVenta(request));
        assertTrue(ex.getMessage().contains("No se pudo obtener la información del carrito"));

        verify(productoClient, never()).ajustarStock(anyInt(), any());
        verify(ventaRepository, never()).save(any());
    }

    @Test
    @DisplayName("Debe lanzar IllegalStateException si el carrito está vacío")
    void testCrearVenta_CarritoVacio() {
        Integer idUsuario = 1;
        VentaRequestDTO request = new VentaRequestDTO();
        request.setIdUsuario(idUsuario);

        CarritoResponseDTO carritoVacio = CarritoResponseDTO.builder()
                .idCarrito(1)
                .idUsuario(idUsuario)
                .items(Collections.emptyList())
                .build();

        when(carritoClient.obtenerPorIdUsuario(idUsuario)).thenReturn(carritoVacio);

        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> ventaService.crearVenta(request));
        assertTrue(ex.getMessage().contains("El carrito está vacío o no existe"));

        verify(productoClient, never()).ajustarStock(anyInt(), any());
        verify(ventaRepository, never()).save(any());
    }

    @Test
    @DisplayName("Debe revertir stock previamente descontado si ocurre quiebre de stock en un ítem subsiguiente")
    void testCrearVenta_RollbackManualPorQuiebreDeStock() {
        Integer idUsuario = 5;
        VentaRequestDTO request = new VentaRequestDTO();
        request.setIdUsuario(idUsuario);

        CarritoDetalleResponseDTO item1 = CarritoDetalleResponseDTO.builder()
                .idProducto(101)
                .cantidad(2)
                .precioUnitario(10000)
                .subtotal(20000)
                .build();
        CarritoDetalleResponseDTO item2 = CarritoDetalleResponseDTO.builder()
                .idProducto(102)
                .cantidad(3)
                .precioUnitario(15000)
                .subtotal(45000)
                .build();

        CarritoResponseDTO carrito = CarritoResponseDTO.builder()
                .idCarrito(1)
                .idUsuario(idUsuario)
                .items(List.of(item1, item2))
                .subtotal(65000)
                .iva(12350)
                .total(77350)
                .build();

        when(carritoClient.obtenerPorIdUsuario(idUsuario)).thenReturn(carrito);

        // Primer producto descuenta OK (-2), segundo producto lanza error (quiebre de stock)
        when(productoClient.ajustarStock(eq(101), any(ProductoStockUpdateDTO.class)))
                .thenReturn(ProductoResponseDTO.builder().id(101).build());
        when(productoClient.ajustarStock(eq(102), any(ProductoStockUpdateDTO.class)))
                .thenThrow(new RuntimeException("Stock insuficiente para el producto 102"));

        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> ventaService.crearVenta(request));
        assertTrue(ex.getMessage().contains("Quiebre de stock al procesar el producto ID: 102"));

        // Se debió intentar revertir el stock del item 101 con (+2)
        verify(productoClient, times(2)).ajustarStock(eq(101), any(ProductoStockUpdateDTO.class));
        // No se debe guardar la venta
        verify(ventaRepository, never()).save(any());
    }

    @Test
    @DisplayName("Debe completar la venta aunque falle el vaciado de carrito post-venta")
    void testCrearVenta_FalloVaciadoCarritoNoCancelaVenta() {
        Integer idUsuario = 3;
        VentaRequestDTO request = new VentaRequestDTO();
        request.setIdUsuario(idUsuario);

        CarritoDetalleResponseDTO item = CarritoDetalleResponseDTO.builder()
                .idProducto(200)
                .cantidad(1)
                .precioUnitario(30000)
                .subtotal(30000)
                .build();

        CarritoResponseDTO carrito = CarritoResponseDTO.builder()
                .idCarrito(1)
                .idUsuario(idUsuario)
                .items(List.of(item))
                .subtotal(30000)
                .iva(5700)
                .total(35700)
                .build();

        when(carritoClient.obtenerPorIdUsuario(idUsuario)).thenReturn(carrito);

        Venta ventaGuardada = crearVentaFicticia(10, idUsuario);
        when(ventaRepository.save(any(Venta.class))).thenReturn(ventaGuardada);
        when(ventaMapper.toDTO(ventaGuardada)).thenReturn(VentaResponseDTO.builder().idVenta(10).build());

        // Vaciado de carrito falla
        doThrow(new RuntimeException("Error en endpoint vaciar carrito")).when(carritoClient).vaciarCarrito(idUsuario);

        VentaResponseDTO resultado = ventaService.crearVenta(request);

        assertNotNull(resultado);
        assertEquals(10, resultado.getIdVenta());
        verify(ventaRepository, times(1)).save(any(Venta.class));
    }

    @Test
    @DisplayName("Debe actualizar el estado logístico de una venta existente correctamente")
    void testActualizarEstado_Exitoso() {
        Venta venta = crearVentaFicticia(1, 10);
        venta.setEstadoEnvio("Registrado");

        VentaUpdateDTO updateDTO = new VentaUpdateDTO();
        updateDTO.setEstadoEnvio("en proceso");

        when(ventaRepository.findById(1)).thenReturn(Optional.of(venta));
        when(ventaRepository.save(any(Venta.class))).thenAnswer(invocation -> invocation.getArgument(0));

        VentaResponseDTO dto = VentaResponseDTO.builder().idVenta(1).estadoEnvio("En Proceso").build();
        when(ventaMapper.toDTO(any(Venta.class))).thenReturn(dto);

        VentaResponseDTO resultado = ventaService.actualizarEstado(1, updateDTO);

        assertNotNull(resultado);
        assertEquals("En Proceso", resultado.getEstadoEnvio());

        ArgumentCaptor<Venta> ventaCaptor = ArgumentCaptor.forClass(Venta.class);
        verify(ventaRepository).save(ventaCaptor.capture());
        assertEquals("En Proceso", ventaCaptor.getValue().getEstadoEnvio());
    }

    @Test
    @DisplayName("Debe lanzar IllegalArgumentException al actualizar estado si la venta no existe")
    void testActualizarEstado_VentaNoExiste() {
        when(ventaRepository.findById(99)).thenReturn(Optional.empty());

        VentaUpdateDTO updateDTO = new VentaUpdateDTO();
        updateDTO.setEstadoEnvio("Enviado");

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> ventaService.actualizarEstado(99, updateDTO));

        assertTrue(ex.getMessage().contains("Venta no encontrada con ID: 99"));
        verify(ventaRepository, never()).save(any());
    }

    @Test
    @DisplayName("Debe lanzar IllegalStateException si se proporciona un estado no soportado")
    void testActualizarEstado_EstadoInvalido() {
        Venta venta = crearVentaFicticia(1, 10);
        when(ventaRepository.findById(1)).thenReturn(Optional.of(venta));

        VentaUpdateDTO updateDTO = new VentaUpdateDTO();
        updateDTO.setEstadoEnvio("Cancelado");

        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> ventaService.actualizarEstado(1, updateDTO));

        assertTrue(ex.getMessage().contains("Estado no válido"));
        verify(ventaRepository, never()).save(any());
    }

    @Test
    @DisplayName("Debe eliminar venta y restituir el stock de sus productos asociados")
    void testEliminar_ExitosoConRestitucion() {
        Integer idVenta = 1;
        Venta venta = crearVentaFicticia(idVenta, 10);

        VentaDetalle d1 = VentaDetalle.builder()
                .idProducto(101)
                .cantidad(2)
                .build();
        VentaDetalle d2 = VentaDetalle.builder()
                .idProducto(102)
                .cantidad(1)
                .build();
        venta.setDetalles(List.of(d1, d2));

        when(ventaRepository.findById(idVenta)).thenReturn(Optional.of(venta));

        boolean resultado = ventaService.eliminar(idVenta);

        assertTrue(resultado);
        // Debe restituir stock de producto 101 (+2) y 102 (+1)
        verify(productoClient, times(1)).ajustarStock(eq(101), any(ProductoStockUpdateDTO.class));
        verify(productoClient, times(1)).ajustarStock(eq(102), any(ProductoStockUpdateDTO.class));
        verify(ventaRepository, times(1)).deleteById(idVenta);
    }

    @Test
    @DisplayName("Debe eliminar venta sin detalles sin fallar al restituir stock")
    void testEliminar_SinDetalles() {
        Integer idVenta = 2;
        Venta venta = crearVentaFicticia(idVenta, 10);
        venta.setDetalles(Collections.emptyList());

        when(ventaRepository.findById(idVenta)).thenReturn(Optional.of(venta));

        boolean resultado = ventaService.eliminar(idVenta);

        assertTrue(resultado);
        verify(productoClient, never()).ajustarStock(anyInt(), any());
        verify(ventaRepository, times(1)).deleteById(idVenta);
    }

    @Test
    @DisplayName("Debe retornar false al intentar eliminar venta que no existe")
    void testEliminar_NoExiste() {
        when(ventaRepository.findById(999)).thenReturn(Optional.empty());

        boolean resultado = ventaService.eliminar(999);

        assertFalse(resultado);
        verify(ventaRepository, never()).deleteById(anyInt());
    }
}
