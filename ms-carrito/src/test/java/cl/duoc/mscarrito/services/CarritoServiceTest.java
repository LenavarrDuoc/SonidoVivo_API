package cl.duoc.mscarrito.services;

import cl.duoc.mscarrito.clients.ProductoClient;
import cl.duoc.mscarrito.clients.UsuarioClient;
import cl.duoc.mscarrito.dto.CarritoDetalleInputDTO;
import cl.duoc.mscarrito.dto.CarritoInputDTO;
import cl.duoc.mscarrito.dto.CarritoResponseDTO;
import cl.duoc.mscarrito.dto.ProductoResponseDTO;
import cl.duoc.mscarrito.dto.UsuarioResponseDTO;
import cl.duoc.mscarrito.mapper.CarritoMapper;
import cl.duoc.mscarrito.models.Carrito;
import cl.duoc.mscarrito.models.CarritoDetalle;
import cl.duoc.mscarrito.repositories.CarritoDetalleRepository;
import cl.duoc.mscarrito.repositories.CarritoRepository;
import feign.FeignException;
import net.datafaker.Faker;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Pruebas Unitarias - CarritoService")
class CarritoServiceTest {

    @Mock
    private CarritoRepository carritoRepository;

    @Mock
    private CarritoDetalleRepository detalleRepository;

    @Mock
    private CarritoMapper mapper;

    @Mock
    private ProductoClient productoClient;

    @Mock
    private UsuarioClient usuarioClient;

    @InjectMocks
    private CarritoService carritoService;

    private Faker faker;

    @BeforeEach
    void setUp() {
        faker = new Faker();
    }

    private Carrito crearCarritoFicticio(Integer idCarrito, Integer idUsuario) {
        return Carrito.builder()
                .idCarrito(idCarrito)
                .idUsuario(idUsuario)
                .detalles(new ArrayList<>())
                .build();
    }

    @Test
    @DisplayName("Debe listar todos los carritos mapeados a DTO")
    void testObtenerTodosDTO() {
        Carrito c1 = crearCarritoFicticio(1, 10);
        Carrito c2 = crearCarritoFicticio(2, 20);

        when(carritoRepository.findAll()).thenReturn(List.of(c1, c2));
        when(mapper.toDTO(c1)).thenReturn(CarritoResponseDTO.builder().idCarrito(1).build());
        when(mapper.toDTO(c2)).thenReturn(CarritoResponseDTO.builder().idCarrito(2).build());

        List<CarritoResponseDTO> resultado = carritoService.obtenerTodosDTO();

        assertNotNull(resultado);
        assertEquals(2, resultado.size());
        verify(carritoRepository, times(1)).findAll();
        verify(mapper, times(2)).toDTO(any(Carrito.class));
    }

    @Test
    @DisplayName("Debe guardar un nuevo carrito si el usuario existe en ms-usuarios y no posee carrito")
    void testGuardar_NuevoCarrito() {
        Integer idUsuario = faker.number().positive();
        CarritoInputDTO inputDTO = new CarritoInputDTO();
        inputDTO.setIdUsuario(idUsuario);

        UsuarioResponseDTO usuarioDTO = UsuarioResponseDTO.builder().idUsuario(idUsuario).build();
        Carrito carritoGuardado = crearCarritoFicticio(100, idUsuario);
        CarritoResponseDTO responseDTO = CarritoResponseDTO.builder().idCarrito(100).idUsuario(idUsuario).build();

        when(usuarioClient.obtenerPorId(idUsuario)).thenReturn(usuarioDTO);
        when(carritoRepository.findByIdUsuario(idUsuario)).thenReturn(Optional.empty());
        when(carritoRepository.save(any(Carrito.class))).thenReturn(carritoGuardado);
        when(mapper.toDTO(carritoGuardado)).thenReturn(responseDTO);

        CarritoResponseDTO resultado = carritoService.guardar(inputDTO);

        assertNotNull(resultado);
        assertEquals(100, resultado.getIdCarrito());
        verify(usuarioClient, times(1)).obtenerPorId(idUsuario);
        verify(carritoRepository, times(1)).save(any(Carrito.class));
    }

    @Test
    @DisplayName("Debe retornar el carrito existente si el usuario ya posee uno registrado")
    void testGuardar_CarritoExistente() {
        Integer idUsuario = faker.number().positive();
        CarritoInputDTO inputDTO = new CarritoInputDTO();
        inputDTO.setIdUsuario(idUsuario);

        Carrito carritoExistente = crearCarritoFicticio(50, idUsuario);
        CarritoResponseDTO responseDTO = CarritoResponseDTO.builder().idCarrito(50).idUsuario(idUsuario).build();

        when(usuarioClient.obtenerPorId(idUsuario)).thenReturn(new UsuarioResponseDTO());
        when(carritoRepository.findByIdUsuario(idUsuario)).thenReturn(Optional.of(carritoExistente));
        when(mapper.toDTO(carritoExistente)).thenReturn(responseDTO);

        CarritoResponseDTO resultado = carritoService.guardar(inputDTO);

        assertNotNull(resultado);
        assertEquals(50, resultado.getIdCarrito());
        verify(carritoRepository, never()).save(any());
    }

    @Test
    @DisplayName("Debe lanzar IllegalArgumentException al guardar si el usuario no existe en ms-usuarios")
    void testGuardar_UsuarioNoExiste() {
        Integer idUsuario = faker.number().positive();
        CarritoInputDTO inputDTO = new CarritoInputDTO();
        inputDTO.setIdUsuario(idUsuario);

        FeignException.NotFound notFoundException = mock(FeignException.NotFound.class);
        when(usuarioClient.obtenerPorId(idUsuario)).thenThrow(notFoundException);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
                carritoService.guardar(inputDTO)
        );

        assertEquals("El usuario especificado no existe.", ex.getMessage());
        verify(carritoRepository, never()).save(any());
    }

    @Test
    @DisplayName("Debe agregar un nuevo item al carrito cuando hay stock suficiente")
    void testAgregarItem_Nuevo() {
        Integer idCarrito = faker.number().positive();
        Integer idProducto = faker.number().positive();

        CarritoDetalleInputDTO itemDTO = new CarritoDetalleInputDTO();
        itemDTO.setIdProducto(idProducto);
        itemDTO.setCantidad(2);

        Carrito carrito = crearCarritoFicticio(idCarrito, 1);
        ProductoResponseDTO producto = ProductoResponseDTO.builder()
                .id(idProducto)
                .precio(150000)
                .stock(10)
                .build();

        when(carritoRepository.findById(idCarrito)).thenReturn(Optional.of(carrito));
        when(productoClient.obtenerPorId(idProducto)).thenReturn(producto);
        when(detalleRepository.findByCarritoIdCarritoAndIdProducto(idCarrito, idProducto)).thenReturn(Optional.empty());

        carritoService.agregarItem(idCarrito, itemDTO);

        verify(detalleRepository, times(1)).save(any(CarritoDetalle.class));
        verify(carritoRepository, times(1)).save(carrito);
    }

    @Test
    @DisplayName("Debe lanzar IllegalArgumentException al agregar item si el stock es insuficiente")
    void testAgregarItem_SinStock() {
        Integer idCarrito = faker.number().positive();
        Integer idProducto = faker.number().positive();

        CarritoDetalleInputDTO itemDTO = new CarritoDetalleInputDTO();
        itemDTO.setIdProducto(idProducto);
        itemDTO.setCantidad(5);

        Carrito carrito = crearCarritoFicticio(idCarrito, 1);
        ProductoResponseDTO producto = ProductoResponseDTO.builder()
                .id(idProducto)
                .precio(10000)
                .stock(2)
                .build();

        when(carritoRepository.findById(idCarrito)).thenReturn(Optional.of(carrito));
        when(productoClient.obtenerPorId(idProducto)).thenReturn(producto);
        when(detalleRepository.findByCarritoIdCarritoAndIdProducto(idCarrito, idProducto)).thenReturn(Optional.empty());

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
                carritoService.agregarItem(idCarrito, itemDTO)
        );

        assertTrue(ex.getMessage().contains("No hay stock suficiente"));
        verify(detalleRepository, never()).save(any());
    }

    @Test
    @DisplayName("Debe actualizar la cantidad de un producto existente en el carrito")
    void testActualizarCantidad_Exitoso() {
        Integer idCarrito = faker.number().positive();
        Integer idProducto = faker.number().positive();

        CarritoDetalle detalle = CarritoDetalle.builder()
                .idCarritoItem(1)
                .idProducto(idProducto)
                .cantidad(2)
                .build();

        ProductoResponseDTO producto = ProductoResponseDTO.builder().id(idProducto).stock(15).build();

        when(detalleRepository.findByCarritoIdCarritoAndIdProducto(idCarrito, idProducto)).thenReturn(Optional.of(detalle));
        when(productoClient.obtenerPorId(idProducto)).thenReturn(producto);

        carritoService.actualizarCantidad(idCarrito, idProducto, 5);

        assertEquals(5, detalle.getCantidad());
        verify(detalleRepository, times(1)).save(detalle);
    }

    @Test
    @DisplayName("Debe redirigir a eliminación cuando la cantidad actualizada es 0")
    void testActualizarCantidad_CeroElimina() {
        Integer idCarrito = faker.number().positive();
        Integer idProducto = faker.number().positive();

        CarritoDetalle detalle = CarritoDetalle.builder().idCarritoItem(1).idProducto(idProducto).build();

        when(detalleRepository.findByCarritoIdCarritoAndIdProducto(idCarrito, idProducto)).thenReturn(Optional.of(detalle));

        carritoService.actualizarCantidad(idCarrito, idProducto, 0);

        verify(detalleRepository, times(1)).delete(detalle);
        verify(productoClient, never()).obtenerPorId(any());
    }

    @Test
    @DisplayName("Debe eliminar un carrito por ID si existe")
    void testEliminar_Existe() {
        Integer idCarrito = faker.number().positive();
        when(carritoRepository.existsById(idCarrito)).thenReturn(true);

        boolean resultado = carritoService.eliminar(idCarrito);

        assertTrue(resultado);
        verify(carritoRepository, times(1)).deleteById(idCarrito);
    }
}