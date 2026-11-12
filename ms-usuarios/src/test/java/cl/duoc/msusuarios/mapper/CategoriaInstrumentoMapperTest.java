package cl.duoc.msusuarios.mapper;

import cl.duoc.msusuarios.dtos.CategoriaInstrumentoInputDTO;
import cl.duoc.msusuarios.dtos.CategoriaInstrumentoResponseDTO;
import cl.duoc.msusuarios.mappers.CategoriaInstrumentoMapper;
import cl.duoc.msusuarios.models.CategoriaInstrumento;
import net.datafaker.Faker;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CategoriaInstrumentoMapperTest {

    private CategoriaInstrumentoMapper mapper;
    private Faker faker;

    @BeforeEach
    void setUp() {
        mapper = new CategoriaInstrumentoMapper();
        faker = new Faker();
    }

    @Test
    @DisplayName("Debe mapear CategoriaInstrumento a CategoriaInstrumentoResponseDTO exitosamente")
    void testToResponseDTO_Exitoso() {
        Integer id = faker.number().positive();
        String nombre = faker.music().instrument();

        CategoriaInstrumento categoria = CategoriaInstrumento.builder()
                .idCategoriaInst(id)
                .nombreCategoriaInst(nombre)
                .build();

        CategoriaInstrumentoResponseDTO responseDTO = mapper.toResponseDTO(categoria);

        assertNotNull(responseDTO);
        assertEquals(id, responseDTO.getIdCategoriaInst());
        assertEquals(nombre, responseDTO.getNombreCategoriaInst());
    }

    @Test
    @DisplayName("Debe retornar null cuando CategoriaInstrumento es nulo")
    void testToResponseDTO_Null() { assertNull(mapper.toResponseDTO(null)); }

    @Test
    @DisplayName("Debe mapear CategoriaInstrumentoInputDTO a entidad CategoriaInstrumento exitosamente")
    void testToEntity_Exitoso() {
        String nombre = faker.music().instrument();

        CategoriaInstrumentoInputDTO inputDTO = CategoriaInstrumentoInputDTO.builder()
                .nombreCategoriaInst(nombre)
                .build();

        CategoriaInstrumento entidad = mapper.toEntity(inputDTO);

        assertNotNull(entidad);
        assertEquals(nombre, entidad.getNombreCategoriaInst());
    }

    @Test
    @DisplayName("Debe retornar null cuando CategoriaInstrumentoInputDTO es nulo")
    void testToEntity_Null() { assertNull(mapper.toEntity(null)); }

}
