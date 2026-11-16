package cl.duoc.msventas.services;

import cl.duoc.msventas.models.Venta;
import cl.duoc.msventas.models.VentaDetalle;
import cl.duoc.msventas.repositories.VentaDetalleRepository;
import net.datafaker.Faker;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Pruebas Unitarias - VentaDetalleService")
class VentaDetalleServiceTest {

    @Mock
    private VentaDetalleRepository ventaDetalleRepository;

    @InjectMocks
    private VentaDetalleService ventaDetalleService;

    private Faker faker;

    @BeforeEach
    void setUp() {
        faker = new Faker();
    }

    private VentaDetalle crearDetalle(Integer idDetalle, Integer idVenta, Integer idProducto) {
        Venta venta = Venta.builder().idVenta(idVenta).build();
        return VentaDetalle.builder()
                .idDetalle(idDetalle)
                .venta(venta)
                .idProducto(idProducto)
                .precioUnitario(50000)
                .cantidad(2)
                .subtotalLinea(100000)
                .build();
    }

    @Test
    @DisplayName("Debe listar todos los detalles de venta registrados")
    void testObtenerTodos() {
        VentaDetalle d1 = crearDetalle(1, 10, 101);
        VentaDetalle d2 = crearDetalle(2, 10, 102);

        when(ventaDetalleRepository.findAll()).thenReturn(List.of(d1, d2));

        List<VentaDetalle> resultado = ventaDetalleService.obtenerTodos();

        assertNotNull(resultado);
        assertEquals(2, resultado.size());
        verify(ventaDetalleRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("Debe obtener lista de detalles filtrados por ID de venta")
    void testObtenerPorVentaId_ConResultados() {
        Integer idVenta = 10;
        VentaDetalle d1 = crearDetalle(1, idVenta, 101);

        when(ventaDetalleRepository.findByVentaIdVenta(idVenta)).thenReturn(List.of(d1));

        List<VentaDetalle> resultado = ventaDetalleService.obtenerPorVentaId(idVenta);

        assertNotNull(resultado);
        assertEquals(1, resultado.size());
        assertEquals(idVenta, resultado.get(0).getVenta().getIdVenta());
        verify(ventaDetalleRepository, times(1)).findByVentaIdVenta(idVenta);
    }

    @Test
    @DisplayName("Debe retornar lista vacía al buscar detalles por ID de venta inexistente")
    void testObtenerPorVentaId_Vacio() {
        Integer idVenta = 999;
        when(ventaDetalleRepository.findByVentaIdVenta(idVenta)).thenReturn(Collections.emptyList());

        List<VentaDetalle> resultado = ventaDetalleService.obtenerPorVentaId(idVenta);

        assertNotNull(resultado);
        assertTrue(resultado.isEmpty());
        verify(ventaDetalleRepository, times(1)).findByVentaIdVenta(idVenta);
    }

    @Test
    @DisplayName("Debe obtener un detalle de venta específico por ID")
    void testObtenerPorId_Existe() {
        VentaDetalle detalle = crearDetalle(1, 10, 101);

        when(ventaDetalleRepository.findById(1)).thenReturn(Optional.of(detalle));

        Optional<VentaDetalle> resultado = ventaDetalleService.obtenerPorId(1);

        assertTrue(resultado.isPresent());
        assertEquals(1, resultado.get().getIdDetalle());
        verify(ventaDetalleRepository, times(1)).findById(1);
    }

    @Test
    @DisplayName("Debe retornar Optional.empty() cuando el detalle por ID no existe")
    void testObtenerPorId_NoExiste() {
        when(ventaDetalleRepository.findById(99)).thenReturn(Optional.empty());

        Optional<VentaDetalle> resultado = ventaDetalleService.obtenerPorId(99);

        assertFalse(resultado.isPresent());
        verify(ventaDetalleRepository, times(1)).findById(99);
    }
}
