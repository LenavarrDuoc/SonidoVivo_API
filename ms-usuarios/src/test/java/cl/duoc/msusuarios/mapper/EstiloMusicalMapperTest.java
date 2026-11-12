package cl.duoc.msusuarios.mapper;

import cl.duoc.msusuarios.dtos.EstiloMusicalInputDTO;
import cl.duoc.msusuarios.dtos.EstiloMusicalResponseDTO;
import cl.duoc.msusuarios.mappers.EstiloMusicalMapper;
import cl.duoc.msusuarios.models.EstiloMusical;
import net.datafaker.Faker;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EstiloMusicalMapperTest {

    private EstiloMusicalMapper mapper;
    private Faker faker;


    @BeforeEach
    void setUp() {
        mapper = new EstiloMusicalMapper();
        faker = new Faker();
    }

    @Test
    @DisplayName("Debe mapear EstiloMusical a EstiloMusicalResponseDTO exitosamente")
    void testToResponseDTO_Exitoso() {
        Integer id = faker.number().positive();
        String nombre = faker.music().genre();

        EstiloMusical categoria = EstiloMusical.builder()
                .idEstilo(id)
                .nombreEstilo(nombre)
                .build();

        EstiloMusicalResponseDTO responseDTO = mapper.toResponseDTO(categoria);

        assertNotNull(responseDTO);
        assertEquals(id, responseDTO.getIdEstilo());
        assertEquals(nombre, responseDTO.getNombreEstilo());
    }

    @Test
    @DisplayName("Debe retornar null cuando EstiloMusical es nulo")
    void testToResponseDTO_Null() { assertNull(mapper.toResponseDTO(null)); }

    @Test
    @DisplayName("Debe mapear EstiloMusicalInputDTO a entidad EstiloMusical exitosamente")
    void testToEntity_Exitoso() {
        String nombre = faker.music().genre();

        EstiloMusicalInputDTO inputDTO = EstiloMusicalInputDTO.builder()
                .nombreEstilo(nombre)
                .build();

        EstiloMusical entidad = mapper.toEntity(inputDTO);

        assertNotNull(entidad);
        assertEquals(nombre, entidad.getNombreEstilo());
    }

    @Test
    @DisplayName("Debe retornar null cuando EstiloMusicalInputDTO es nulo")
    void testToEntity_Null() { assertNull(mapper.toEntity(null)); }
    
}
