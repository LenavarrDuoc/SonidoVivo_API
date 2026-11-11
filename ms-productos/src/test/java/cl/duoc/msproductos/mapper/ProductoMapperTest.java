package cl.duoc.msproductos.mapper;

import cl.duoc.msproductos.dto.ProductoInputDTO;
import cl.duoc.msproductos.dto.ProductoResponseDTO;
import cl.duoc.msproductos.models.CategoriaProducto;
import cl.duoc.msproductos.models.Producto;
import net.datafaker.Faker;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Pruebas Unitarias - ProductoMapper")
class ProductoMapperTest {

    private ProductoMapper productoMapper;
    private Faker faker;

    @BeforeEach
    void setUp() {
        productoMapper = new ProductoMapper();
        faker = new Faker();
    }

    @Test
    @DisplayName("Debe mapear Producto a ProductoResponseDTO con datos completos y estado Disponible")
    void testToResponseDTO_Exitoso_Disponible() {
        // Datos generados dinámicamente con DataFaker
        Integer id = faker.number().positive();
        String nombre = faker.music().instrument();
        String descripcion = faker.lorem().paragraph();
        List<String> caracteristicas = List.of(faker.lorem().word(), faker.lorem().word());
        int precio = faker.number().numberBetween(50000, 1000000);
        int stock = faker.number().numberBetween(1, 50);
        String imagenUri = faker.internet().url();
        LocalDateTime fechaCreacion = LocalDateTime.now();

        CategoriaProducto categoria = CategoriaProducto.builder()
                .idCategoriaProd(faker.number().positive())
                .nombreCategoriaProd("Guitarras")
                .build();

        Producto producto = Producto.builder()
                .idProducto(id)
                .nombre(nombre)
                .descripcion(descripcion)
                .caracteristicas(caracteristicas)
                .precio(precio)
                .stock(stock)
                .imagenUri(imagenUri)
                .activo(true)
                .fechaCreacion(fechaCreacion)
                .categoriaProducto(categoria)
                .build();

        ProductoResponseDTO dto = productoMapper.toResponseDTO(producto);

        assertNotNull(dto);
        assertAll("Validación de mapeo Producto a ResponseDTO",
                () -> assertEquals(id, dto.getId()),
                () -> assertEquals(nombre, dto.getNombre()),
                () -> assertEquals(descripcion, dto.getDescripcion()),
                () -> assertEquals(caracteristicas, dto.getCaracteristicas()),
                () -> assertEquals(precio, dto.getPrecio()),
                () -> assertEquals(stock, dto.getStock()),
                () -> assertEquals(imagenUri, dto.getImagenUri()),
                () -> assertEquals("Disponible", dto.getActivo()),
                () -> assertEquals("Guitarras", dto.getCategoriaProducto()),
                () -> assertEquals(fechaCreacion.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss")), dto.getFechaCreacion())
        );
    }

    @Test
    @DisplayName("Debe mapear Producto a ProductoResponseDTO con estado No disponible cuando activo es false")
    void testToResponseDTO_NoDisponible() {
        Producto producto = Producto.builder()
                .idProducto(faker.number().positive())
                .nombre(faker.music().instrument())
                .precio(faker.number().numberBetween(1000, 10000))
                .stock(0)
                .activo(false)
                .build();

        ProductoResponseDTO dto = productoMapper.toResponseDTO(producto);

        assertNotNull(dto);
        assertEquals("No disponible", dto.getActivo());
        assertNull(dto.getCategoriaProducto());
        assertNull(dto.getFechaCreacion());
    }

    @Test
    @DisplayName("Debe retornar null cuando Producto es nulo")
    void testToResponseDTO_Null() {
        assertNull(productoMapper.toResponseDTO(null));
    }

    @Test
    @DisplayName("Debe mapear ProductoInputDTO a entidad Producto correctamente")
    void testToEntity_Exitoso() {
        String nombre = faker.music().instrument();
        String descripcion = faker.lorem().paragraph();
        List<String> caracteristicas = List.of(faker.lorem().word(), faker.lorem().word());
        int precio = faker.number().numberBetween(20000, 500000);
        int stock = faker.number().numberBetween(5, 20);
        String imagenUri = faker.internet().url();

        ProductoInputDTO inputDTO = ProductoInputDTO.builder()
                .nombre(nombre)
                .descripcion(descripcion)
                .caracteristicas(caracteristicas)
                .precio(precio)
                .stock(stock)
                .imagenUri(imagenUri)
                .activo(true)
                .idCategoriaProducto(1)
                .build();

        CategoriaProducto categoria = CategoriaProducto.builder()
                .idCategoriaProd(1)
                .nombreCategoriaProd("Baterías y Percusión")
                .build();

        Producto entidad = productoMapper.toEntity(inputDTO, categoria);

        assertNotNull(entidad);
        assertAll("Validación de mapeo InputDTO a Entidad",
                () -> assertEquals(nombre, entidad.getNombre()),
                () -> assertEquals(descripcion, entidad.getDescripcion()),
                () -> assertEquals(caracteristicas, entidad.getCaracteristicas()),
                () -> assertEquals(precio, entidad.getPrecio()),
                () -> assertEquals(stock, entidad.getStock()),
                () -> assertEquals(imagenUri, entidad.getImagenUri()),
                () -> assertTrue(entidad.getActivo()),
                () -> assertEquals(categoria, entidad.getCategoriaProducto())
        );
    }

    @Test
    @DisplayName("Debe retornar null al intentar mapear un ProductoInputDTO nulo")
    void testToEntity_Null() {
        assertNull(productoMapper.toEntity(null, null));
    }
}
