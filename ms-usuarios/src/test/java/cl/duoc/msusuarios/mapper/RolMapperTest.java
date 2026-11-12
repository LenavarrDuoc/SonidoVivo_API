package cl.duoc.msusuarios.mapper;

import cl.duoc.msusuarios.dtos.RolInputDTO;
import cl.duoc.msusuarios.dtos.RolResponseDTO;
import cl.duoc.msusuarios.mappers.RolMapper;
import cl.duoc.msusuarios.models.Rol;
import net.datafaker.Faker;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RolMapperTest {

    private RolMapper mapper;
    private Faker faker;

    @BeforeEach
    void setUp() {
        mapper = new RolMapper();
        faker = new Faker();
    }

    @Test
    @DisplayName("Debe mapear Rol a RolResponseDTO exitosamente")
    void testToResponseDTO_Exitoso() {
        Integer id = faker.number().positive();
        String nombre = faker.options().option("Admin", "Vendedor", "Cliente");

        Rol categoria = Rol.builder()
                .idRol(id)
                .nombreRol(nombre)
                .build();

        RolResponseDTO responseDTO = mapper.toResponseDTO(categoria);

        assertNotNull(responseDTO);
        assertEquals(id, responseDTO.getIdRol());
        assertEquals(nombre, responseDTO.getNombreRol());
    }

    @Test
    @DisplayName("Debe retornar null cuando Rol es nulo")
    void testToResponseDTO_Null() { assertNull(mapper.toResponseDTO(null)); }

    @Test
    @DisplayName("Debe mapear RolInputDTO a entidad Rol exitosamente")
    void testToEntity_Exitoso() {
        String nombre = faker.options().option("Admin", "Vendedor", "Cliente");

        RolInputDTO inputDTO = RolInputDTO.builder()
                .nombreRol(nombre)
                .build();

        Rol entidad = mapper.toEntity(inputDTO);

        assertNotNull(entidad);
        assertEquals(nombre, entidad.getNombreRol());
    }

    @Test
    @DisplayName("Debe retornar null cuando RolInputDTO es nulo")
    void testToEntity_Null() { assertNull(mapper.toEntity(null)); }
    
}
