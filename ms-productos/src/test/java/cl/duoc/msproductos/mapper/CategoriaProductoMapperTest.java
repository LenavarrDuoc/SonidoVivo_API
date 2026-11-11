package cl.duoc.msproductos.mapper;

import cl.duoc.msproductos.dto.CategoriaProductoInputDTO;
import cl.duoc.msproductos.dto.CategoriaProductoResponseDTO;
import cl.duoc.msproductos.models.CategoriaProducto;
import net.datafaker.Faker;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Pruebas Unitarias - CategoriaProductoMapper")
class CategoriaProductoMapperTest {

    private CategoriaProductoMapper mapper;
    private Faker faker;

    @BeforeEach
    void setUp() {
        mapper = new CategoriaProductoMapper();
        faker = new Faker();
    }

    @Test
    @DisplayName("Debe mapear CategoriaProducto a CategoriaProductoResponseDTO exitosamente")
    void testToResponseDTO_Exitoso() {
        Integer id = faker.number().positive();
        String nombre = faker.music().genre() + " Gear";

        CategoriaProducto categoria = CategoriaProducto.builder()
                .idCategoriaProd(id)
                .nombreCategoriaProd(nombre)
                .build();

        CategoriaProductoResponseDTO responseDTO = mapper.toResponseDTO(categoria);

        assertNotNull(responseDTO);
        assertEquals(id, responseDTO.getIdCategoriaProd());
        assertEquals(nombre, responseDTO.getNombreCategoriaProd());
    }

    @Test
    @DisplayName("Debe retornar null cuando CategoriaProducto es nulo")
    void testToResponseDTO_Null() {
        assertNull(mapper.toResponseDTO(null));
    }

    @Test
    @DisplayName("Debe mapear CategoriaProductoInputDTO a entidad CategoriaProducto exitosamente")
    void testToEntity_Exitoso() {
        String nombre = faker.music().genre() + " Accesorios";

        CategoriaProductoInputDTO inputDTO = CategoriaProductoInputDTO.builder()
                .nombreCategoriaProd(nombre)
                .build();

        CategoriaProducto entidad = mapper.toEntity(inputDTO);

        assertNotNull(entidad);
        assertEquals(nombre, entidad.getNombreCategoriaProd());
    }

    @Test
    @DisplayName("Debe retornar null cuando CategoriaProductoInputDTO es nulo")
    void testToEntity_Null() {
        assertNull(mapper.toEntity(null));
    }
}
