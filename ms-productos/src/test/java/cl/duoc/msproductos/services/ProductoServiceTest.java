package cl.duoc.msproductos.services;

import cl.duoc.msproductos.dto.ProductoInputDTO;
import cl.duoc.msproductos.dto.ProductoResponseDTO;
import cl.duoc.msproductos.dto.ProductoUpdateDTO;
import cl.duoc.msproductos.mapper.ProductoMapper;
import cl.duoc.msproductos.models.CategoriaProducto;
import cl.duoc.msproductos.models.Producto;
import cl.duoc.msproductos.repositories.CategoriaProductoRepository;
import cl.duoc.msproductos.repositories.ProductoRepository;
import net.datafaker.Faker;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Pruebas Unitarias - ProductoService")
class ProductoServiceTest {

    @Mock
    private ProductoRepository productoRepository;

    @Mock
    private CategoriaProductoRepository categoriaProductoRepository;

    @Mock
    private ProductoMapper mapper;

    @InjectMocks
    private ProductoService productoService;

    private Faker faker;

    @BeforeEach
    void setUp() {
        faker = new Faker();
    }

    private Producto crearProductoFicticio(Integer id, boolean activo) {
        CategoriaProducto categoria = CategoriaProducto.builder()
                .idCategoriaProd(faker.number().positive())
                .nombreCategoriaProd("Instrumentos")
                .build();

        return Producto.builder()
                .idProducto(id)
                .nombre(faker.music().instrument())
                .descripcion(faker.lorem().sentence())
                .caracteristicas(List.of(faker.lorem().word(), faker.lorem().word()))
                .precio(faker.number().numberBetween(10000, 500000))
                .stock(faker.number().numberBetween(1, 20))
                .imagenUri(faker.internet().url())
                .activo(activo)
                .categoriaProducto(categoria)
                .build();
    }

    private ProductoResponseDTO crearResponseDTOFicticio(Producto prod) {
        return ProductoResponseDTO.builder()
                .id(prod.getIdProducto())
                .nombre(prod.getNombre())
                .descripcion(prod.getDescripcion())
                .caracteristicas(prod.getCaracteristicas())
                .precio(prod.getPrecio())
                .stock(prod.getStock())
                .imagenUri(prod.getImagenUri())
                .activo(prod.getActivo() ? "Disponible" : "No disponible")
                .categoriaProducto(prod.getCategoriaProducto().getNombreCategoriaProd())
                .build();
    }

    @Test
    @DisplayName("Debe listar todos los productos mapeados a ResponseDTO")
    void testObtenerTodos() {
        Producto p1 = crearProductoFicticio(1, true);
        Producto p2 = crearProductoFicticio(2, false);
        ProductoResponseDTO dto1 = crearResponseDTOFicticio(p1);
        ProductoResponseDTO dto2 = crearResponseDTOFicticio(p2);

        when(productoRepository.findAll()).thenReturn(List.of(p1, p2));
        when(mapper.toResponseDTO(p1)).thenReturn(dto1);
        when(mapper.toResponseDTO(p2)).thenReturn(dto2);

        List<ProductoResponseDTO> resultado = productoService.obtenerTodos();

        assertNotNull(resultado);
        assertEquals(2, resultado.size());
        assertEquals(dto1.getNombre(), resultado.get(0).getNombre());
        assertEquals(dto2.getNombre(), resultado.get(1).getNombre());
        verify(productoRepository, times(1)).findAll();
        verify(mapper, times(2)).toResponseDTO(any(Producto.class));
    }

    @Test
    @DisplayName("Debe listar únicamente los productos activos")
    void testObtenerActivos() {
        Producto p1 = crearProductoFicticio(1, true);
        ProductoResponseDTO dto1 = crearResponseDTOFicticio(p1);

        when(productoRepository.findByActivoTrue()).thenReturn(List.of(p1));
        when(mapper.toResponseDTO(p1)).thenReturn(dto1);

        List<ProductoResponseDTO> resultado = productoService.obtenerActivos();

        assertNotNull(resultado);
        assertEquals(1, resultado.size());
        assertEquals("Disponible", resultado.get(0).getActivo());
        verify(productoRepository, times(1)).findByActivoTrue();
    }

    @Test
    @DisplayName("Debe obtener un producto por su ID cuando existe")
    void testObtenerPorId_Existente() {
        Integer id = faker.number().positive();
        Producto producto = crearProductoFicticio(id, true);
        ProductoResponseDTO dto = crearResponseDTOFicticio(producto);

        when(productoRepository.findById(id)).thenReturn(Optional.of(producto));
        when(mapper.toResponseDTO(producto)).thenReturn(dto);

        ProductoResponseDTO resultado = productoService.obtenerPorId(id);

        assertNotNull(resultado);
        assertEquals(id, resultado.getId());
        verify(productoRepository, times(1)).findById(id);
    }

    @Test
    @DisplayName("Debe retornar null cuando se consulta un producto por ID inexistente")
    void testObtenerPorId_NoExistente() {
        Integer id = faker.number().positive();
        when(productoRepository.findById(id)).thenReturn(Optional.empty());
        when(mapper.toResponseDTO(null)).thenReturn(null);

        ProductoResponseDTO resultado = productoService.obtenerPorId(id);

        assertNull(resultado);
        verify(productoRepository, times(1)).findById(id);
    }

    @Test
    @DisplayName("Debe guardar un nuevo producto cuando la categoría asociada existe")
    void testGuardar_Exitoso() {
        Integer idCategoria = faker.number().positive();
        CategoriaProducto categoria = CategoriaProducto.builder()
                .idCategoriaProd(idCategoria)
                .nombreCategoriaProd("Percusión")
                .build();

        ProductoInputDTO inputDTO = ProductoInputDTO.builder()
                .nombre(faker.music().instrument())
                .descripcion(faker.lorem().paragraph())
                .caracteristicas(List.of("Madera de arce", "7 piezas"))
                .precio(faker.number().numberBetween(100000, 800000))
                .stock(faker.number().numberBetween(1, 15))
                .imagenUri(faker.internet().url())
                .activo(true)
                .idCategoriaProducto(idCategoria)
                .build();

        Producto productoAGuardar = Producto.builder()
                .nombre(inputDTO.getNombre())
                .categoriaProducto(categoria)
                .build();

        Producto productoGuardado = Producto.builder()
                .idProducto(faker.number().positive())
                .nombre(inputDTO.getNombre())
                .categoriaProducto(categoria)
                .build();

        ProductoResponseDTO responseEsperado = ProductoResponseDTO.builder()
                .id(productoGuardado.getIdProducto())
                .nombre(productoGuardado.getNombre())
                .build();

        when(categoriaProductoRepository.findById(idCategoria)).thenReturn(Optional.of(categoria));
        when(mapper.toEntity(inputDTO, categoria)).thenReturn(productoAGuardar);
        when(productoRepository.save(productoAGuardar)).thenReturn(productoGuardado);
        when(mapper.toResponseDTO(productoGuardado)).thenReturn(responseEsperado);

        ProductoResponseDTO resultado = productoService.guardar(inputDTO);

        assertNotNull(resultado);
        assertEquals(responseEsperado.getId(), resultado.getId());
        verify(categoriaProductoRepository, times(1)).findById(idCategoria);
        verify(productoRepository, times(1)).save(productoAGuardar);
    }

    @Test
    @DisplayName("Debe lanzar IllegalArgumentException al guardar si la categoría no existe")
    void testGuardar_CategoriaNoExiste() {
        Integer idCategoriaInexistente = faker.number().positive();
        ProductoInputDTO inputDTO = ProductoInputDTO.builder()
                .nombre(faker.music().instrument())
                .idCategoriaProducto(idCategoriaInexistente)
                .build();

        when(categoriaProductoRepository.findById(idCategoriaInexistente)).thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () ->
                productoService.guardar(inputDTO)
        );

        assertEquals("La categoría ingresada no existe", exception.getMessage());
        verify(productoRepository, never()).save(any());
    }

    @Test
    @DisplayName("Debe actualizar producto cuando el producto y la categoría existen")
    void testActualizar_Exitoso() {
        Integer idProducto = faker.number().positive();
        Integer idCategoria = faker.number().positive();

        CategoriaProducto categoriaNueva = CategoriaProducto.builder()
                .idCategoriaProd(idCategoria)
                .nombreCategoriaProd("Cuerdas Frotadas")
                .build();

        ProductoUpdateDTO updateDTO = ProductoUpdateDTO.builder()
                .nombre(faker.music().instrument())
                .descripcion(faker.lorem().paragraph())
                .caracteristicas(List.of(faker.lorem().word()))
                .precio(faker.number().numberBetween(50000, 300000))
                .stock(faker.number().numberBetween(1, 10))
                .imagenUri(faker.internet().url())
                .activo(true)
                .idCategoriaProducto(idCategoria)
                .build();

        Producto productoExistente = crearProductoFicticio(idProducto, false);
        Producto productoActualizado = crearProductoFicticio(idProducto, true);
        ProductoResponseDTO responseDTO = crearResponseDTOFicticio(productoActualizado);

        when(productoRepository.findById(idProducto)).thenReturn(Optional.of(productoExistente));
        when(categoriaProductoRepository.findById(idCategoria)).thenReturn(Optional.of(categoriaNueva));
        when(productoRepository.save(productoExistente)).thenReturn(productoActualizado);
        when(mapper.toResponseDTO(productoActualizado)).thenReturn(responseDTO);

        Optional<ProductoResponseDTO> resultado = productoService.actualizar(idProducto, updateDTO);

        assertTrue(resultado.isPresent());
        assertEquals(responseDTO.getId(), resultado.get().getId());
        verify(productoRepository, times(1)).save(productoExistente);
    }

    @Test
    @DisplayName("Debe retornar Optional.empty al actualizar un producto que no existe")
    void testActualizar_ProductoNoExiste() {
        Integer idInexistente = faker.number().positive();
        ProductoUpdateDTO updateDTO = ProductoUpdateDTO.builder().build();

        when(productoRepository.findById(idInexistente)).thenReturn(Optional.empty());

        Optional<ProductoResponseDTO> resultado = productoService.actualizar(idInexistente, updateDTO);

        assertTrue(resultado.isEmpty());
        verify(productoRepository, never()).save(any());
        verify(categoriaProductoRepository, never()).findById(any());
    }

    @Test
    @DisplayName("Debe lanzar IllegalArgumentException al actualizar si la nueva categoría no existe")
    void testActualizar_CategoriaNoExiste() {
        Integer idProducto = faker.number().positive();
        Integer idCategoriaInexistente = faker.number().positive();

        ProductoUpdateDTO updateDTO = ProductoUpdateDTO.builder()
                .idCategoriaProducto(idCategoriaInexistente)
                .build();

        Producto productoExistente = crearProductoFicticio(idProducto, true);

        when(productoRepository.findById(idProducto)).thenReturn(Optional.of(productoExistente));
        when(categoriaProductoRepository.findById(idCategoriaInexistente)).thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () ->
                productoService.actualizar(idProducto, updateDTO)
        );

        assertEquals("La categoría ingresada no existe", exception.getMessage());
        verify(productoRepository, never()).save(any());
    }

    @Test
    @DisplayName("Debe eliminar producto y retornar true cuando el producto existe")
    void testEliminar_Existe() {
        Integer id = faker.number().positive();
        when(productoRepository.existsById(id)).thenReturn(true);
        doNothing().when(productoRepository).deleteById(id);

        boolean eliminado = productoService.eliminar(id);

        assertTrue(eliminado);
        verify(productoRepository, times(1)).existsById(id);
        verify(productoRepository, times(1)).deleteById(id);
    }

    @Test
    @DisplayName("Debe retornar false al eliminar cuando el producto no existe")
    void testEliminar_NoExiste() {
        Integer id = faker.number().positive();
        when(productoRepository.existsById(id)).thenReturn(false);

        boolean eliminado = productoService.eliminar(id);

        assertFalse(eliminado);
        verify(productoRepository, times(1)).existsById(id);
        verify(productoRepository, never()).deleteById(any());
    }
}
