package cl.duoc.mscarrito.mapper;

import cl.duoc.mscarrito.clients.ProductoClient;
import cl.duoc.mscarrito.clients.UsuarioClient;
import cl.duoc.mscarrito.dto.CarritoResponseDTO;
import cl.duoc.mscarrito.dto.ProductoResponseDTO;
import cl.duoc.mscarrito.dto.UsuarioResponseDTO;
import cl.duoc.mscarrito.models.Carrito;
import cl.duoc.mscarrito.models.CarritoDetalle;
import net.datafaker.Faker;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Pruebas Unitarias - CarritoMapper")
class CarritoMapperTest {

    @Mock
    private UsuarioClient usuarioClient;

    @Mock
    private ProductoClient productoClient;

    @InjectMocks
    private CarritoMapper carritoMapper;

    private Faker faker;

    @BeforeEach
    void setUp() {
        faker = new Faker();
        ReflectionTestUtils.setField(carritoMapper, "tasaIva", 0.19);
    }

    @Test
    @DisplayName("Debe mapear Carrito a CarritoResponseDTO calculando subtotal, IVA y consumiendo clientes Feign")
    void testToDTO_Exitoso() {
        Integer idCarrito = faker.number().positive();
        Integer idUsuario = faker.number().positive();
        Integer idProducto = faker.number().positive();
        int cantidad = 2;
        int precioUnitario = 100000;

        Carrito carrito = Carrito.builder()
                .idCarrito(idCarrito)
                .idUsuario(idUsuario)
                .fechaActualizacion(LocalDateTime.now())
                .detalles(new ArrayList<>())
                .build();

        CarritoDetalle detalle = CarritoDetalle.builder()
                .idCarritoItem(faker.number().positive())
                .carrito(carrito)
                .idProducto(idProducto)
                .cantidad(cantidad)
                .precioUnitario(precioUnitario)
                .build();

        carrito.getDetalles().add(detalle);

        UsuarioResponseDTO usuarioDTO = UsuarioResponseDTO.builder()
                .idUsuario(idUsuario)
                .pnombre(faker.name().firstName())
                .correo(faker.internet().emailAddress())
                .build();

        ProductoResponseDTO productoDTO = ProductoResponseDTO.builder()
                .id(idProducto)
                .nombre(faker.music().instrument())
                .precio(precioUnitario)
                .stock(10)
                .activo("Disponible")
                .build();

        when(usuarioClient.obtenerPorId(idUsuario)).thenReturn(usuarioDTO);
        when(productoClient.obtenerPorId(idProducto)).thenReturn(productoDTO);

        CarritoResponseDTO dto = carritoMapper.toDTO(carrito);

        assertNotNull(dto);
        assertAll("Validaciones de cálculo y mapeo en CarritoResponseDTO",
                () -> assertEquals(idCarrito, dto.getIdCarrito()),
                () -> assertEquals(idUsuario, dto.getIdUsuario()),
                () -> assertEquals(2, dto.getTotalItems()),
                () -> assertEquals(200000, dto.getTotal()),
                () -> assertEquals(168067, dto.getSubtotal()),
                () -> assertEquals(31933, dto.getIva()),
                () -> assertNotNull(dto.getUsuarioInfo()),
                () -> assertEquals(usuarioDTO.getCorreo(), dto.getUsuarioInfo().getCorreo()),
                () -> assertEquals(1, dto.getItems().size()),
                () -> assertEquals(200000, dto.getItems().get(0).getSubtotal()),
                () -> assertEquals(productoDTO.getNombre(), dto.getItems().get(0).getProductoInfo().getNombre())
        );

        verify(usuarioClient, times(1)).obtenerPorId(idUsuario);
        verify(productoClient, times(1)).obtenerPorId(idProducto);
    }

    @Test
    @DisplayName("Debe manejar fallos en clientes Feign sin interrumpir el mapeo del carrito")
    void testToDTO_FalloClientesFeign() {
        Integer idCarrito = faker.number().positive();
        Integer idUsuario = faker.number().positive();
        Integer idProducto = faker.number().positive();

        Carrito carrito = Carrito.builder()
                .idCarrito(idCarrito)
                .idUsuario(idUsuario)
                .detalles(List.of(
                        CarritoDetalle.builder()
                                .idCarritoItem(1)
                                .idProducto(idProducto)
                                .cantidad(1)
                                .precioUnitario(50000)
                                .build()
                ))
                .build();

        when(usuarioClient.obtenerPorId(idUsuario)).thenThrow(new RuntimeException("Servicio no disponible"));
        when(productoClient.obtenerPorId(idProducto)).thenThrow(new RuntimeException("Servicio no disponible"));

        CarritoResponseDTO dto = carritoMapper.toDTO(carrito);

        assertNotNull(dto);
        assertNull(dto.getUsuarioInfo());
        assertNull(dto.getItems().get(0).getProductoInfo());
        assertEquals(50000, dto.getTotal());
    }

    @Test
    @DisplayName("Debe retornar null cuando el Carrito provisto es nulo")
    void testToDTO_Null() {
        assertNull(carritoMapper.toDTO(null));
    }
}