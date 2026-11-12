package cl.duoc.msusuarios.mapper;

//import cl.duoc.msusuarios.dtos.UsuarioInputDTO;
import cl.duoc.msusuarios.dtos.UsuarioResponseDTO;
import cl.duoc.msusuarios.mappers.UsuarioMapper;
import cl.duoc.msusuarios.models.CategoriaInstrumento;
import cl.duoc.msusuarios.models.EstiloMusical;
import cl.duoc.msusuarios.models.Rol;
import cl.duoc.msusuarios.models.Usuario;
import net.datafaker.Faker;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import static org.junit.jupiter.api.Assertions.*;

class UsuarioMapperTest {

    private UsuarioMapper mapper;
    private Faker faker;

    @BeforeEach
    void setUp() {
        mapper = new UsuarioMapper();
        faker = new Faker();
    }

    @Test
    @DisplayName("Debe mapear Usuario a UsuarioResponseDTO exitosamente")
    void testToResponseDTO_Exitoso() {
        Integer id = faker.number().positive();
        String run = faker.regexify("[1-2][0-9]{7}-[0-9K]");

        String pnombre = faker.name().firstName();
        String snombre = faker.name().firstName();
        String apaterno = faker.name().lastName();
        String amaterno = faker.name().lastName();

        String correo = faker.internet().emailAddress();

        LocalDate fechaNacEntity = faker.timeAndDate().birthday(18, 75);
        String fechaNacimiento = fechaNacEntity.toString();

        String direccion = faker.address().streetAddress();
        String comuna = faker.options().option("Providencia", "Santiago", "Maipú", "Puente Alto", "Las Condes", "Ñuñoa");

        LocalDateTime fechaRegEntity = LocalDateTime.now().minusDays(faker.number().numberBetween(1, 365));
        String fechaRegistro = fechaRegEntity.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

        String nombreRol = faker.options().option("Admin", "Vendedor", "Cliente");
        String nombreEstilo = faker.music().genre(); // Genera géneros como "Rock", "Jazz", "Blues", etc.
        String nombreCategoriaInst = faker.options().option("Cuerdas", "Vientos", "Percusión", "Teclados", "Electrónicos");

        Usuario categoria = Usuario.builder()
                .idUsuario(id)
                .run(run)
                .pnombre(pnombre)
                .snombre(snombre)
                .apaterno(apaterno)
                .amaterno(amaterno)
                .correo(correo)
                .passwordHash(faker.internet().password(60, 64))
                .fechaNacimiento(fechaNacEntity)
                .direccion(direccion)
                .comuna(comuna)
                .fechaRegistro(fechaRegEntity)
                .rol(Rol.builder().nombreRol(nombreRol).build())
                .estiloMusical(EstiloMusical.builder().nombreEstilo(nombreEstilo).build())
                .categoriaInstrumento(CategoriaInstrumento.builder().nombreCategoriaInst(nombreCategoriaInst).build())
                .build();

        UsuarioResponseDTO responseDTO = mapper.toResponseDTO(categoria);

        assertNotNull(responseDTO);
        assertEquals(id, responseDTO.getIdUsuario());
        assertEquals(pnombre, responseDTO.getPnombre());
        assertEquals(snombre, responseDTO.getSnombre());
        assertEquals(apaterno, responseDTO.getApaterno());
        assertEquals(amaterno, responseDTO.getAmaterno());
        assertEquals(correo, responseDTO.getCorreo());
        assertEquals(fechaNacimiento, responseDTO.getFechaNacimiento());
        assertEquals(direccion, responseDTO.getDireccion());
        assertEquals(comuna, responseDTO.getComuna());
        assertEquals(fechaRegistro, responseDTO.getFechaRegistro());
        assertEquals(nombreRol, responseDTO.getNombreRol());
        assertEquals(nombreEstilo, responseDTO.getNombreEstilo());
        assertEquals(nombreCategoriaInst, responseDTO.getNombreCategoriaInst());
    }

    @Test
    @DisplayName("Debe retornar null cuando Usuario es nulo")
    void testToResponseDTO_Null() { assertNull(mapper.toResponseDTO(null)); }

    /*
    @Test
    @DisplayName("Debe mapear UsuarioInputDTO a entidad Usuario exitosamente")
    void testToEntity_Exitoso() {
        String nombre = faker.options().option("Admin", "Vendedor", "Cliente");

        UsuarioInputDTO inputDTO = UsuarioInputDTO.builder()
                .run()
                .pnombre()
                .snombre()
                .apaterno()
                .amaterno()
                .correo()
                .password()
                .fechaNacimiento()
                .direccion()
                .comuna()
                .idRol()
                .idEstilo()
                .idCategoriaInst()
                .build();

        Usuario entidad = mapper.toEntity(inputDTO);

        assertNotNull(entidad);
        assertEquals(nombre, entidad.getNombreUsuario());
    }
    */

    /*
    @Test
    @DisplayName("Debe retornar null cuando UsuarioInputDTO es nulo")
    void testToEntity_Null() { assertNull(mapper.toEntity(null)); }
    */

}
