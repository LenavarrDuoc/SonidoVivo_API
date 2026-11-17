package cl.duoc.msusuarios.mapper;

import cl.duoc.msusuarios.dtos.UsuarioInputDTO;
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

@DisplayName("Pruebas Unitarias - UsuarioMapper")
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
        String nombreEstilo = faker.music().genre();
        String nombreCategoriaInst = faker.options().option("Cuerdas", "Vientos", "Percusión", "Teclados", "Electrónicos");

        Usuario usuario = Usuario.builder()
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

        UsuarioResponseDTO responseDTO = mapper.toResponseDTO(usuario);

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
    void testToResponseDTO_Null() {
        assertNull(mapper.toResponseDTO(null));
    }

    @Test
    @DisplayName("Debe mapear Usuario con relaciones y fechas nulas sin error")
    void testToResponseDTO_RelacionesNull() {
        Usuario usuario = Usuario.builder()
                .idUsuario(1)
                .run("12345678-9")
                .pnombre("Pedro")
                .apaterno("Soto")
                .correo("pedro.soto@example.com")
                .fechaNacimiento(null)
                .fechaRegistro(null)
                .rol(null)
                .estiloMusical(null)
                .categoriaInstrumento(null)
                .build();

        UsuarioResponseDTO dto = mapper.toResponseDTO(usuario);

        assertNotNull(dto);
        assertEquals(1, dto.getIdUsuario());
        assertNull(dto.getFechaNacimiento());
        assertNull(dto.getFechaRegistro());
        assertNull(dto.getNombreRol());
        assertNull(dto.getNombreEstilo());
        assertNull(dto.getNombreCategoriaInst());
    }

    @Test
    @DisplayName("Debe mapear UsuarioInputDTO a entidad Usuario exitosamente")
    void testToEntity_Exitoso() {
        LocalDate fechaNac = LocalDate.of(1995, 5, 15);
        Rol rol = Rol.builder().idRol(2).nombreRol("ROLE_CLIENTE").build();
        EstiloMusical estilo = EstiloMusical.builder().idEstilo(1).nombreEstilo("Rock").build();
        CategoriaInstrumento cat = CategoriaInstrumento.builder().idCategoriaInst(1).nombreCategoriaInst("Cuerdas").build();

        UsuarioInputDTO inputDTO = UsuarioInputDTO.builder()
                .run("19876543-2")
                .pnombre("Juan")
                .snombre("Carlos")
                .apaterno("Pérez")
                .amaterno("González")
                .correo("juan.perez@example.com")
                .password("ClaveSegura123!")
                .fechaNacimiento(fechaNac)
                .direccion("Av. Siempre Viva 742")
                .comuna("Providencia")
                .idRol(2)
                .idEstilo(1)
                .idCategoriaInst(1)
                .build();

        Usuario entidad = mapper.toEntity(inputDTO, rol, estilo, cat);

        assertNotNull(entidad);
        assertEquals("19876543-2", entidad.getRun());
        assertEquals("Juan", entidad.getPnombre());
        assertEquals("Carlos", entidad.getSnombre());
        assertEquals("Pérez", entidad.getApaterno());
        assertEquals("González", entidad.getAmaterno());
        assertEquals("juan.perez@example.com", entidad.getCorreo());
        assertEquals("ClaveSegura123!", entidad.getPasswordHash());
        assertEquals(fechaNac, entidad.getFechaNacimiento());
        assertEquals("Av. Siempre Viva 742", entidad.getDireccion());
        assertEquals("Providencia", entidad.getComuna());
        assertEquals(rol, entidad.getRol());
        assertEquals(estilo, entidad.getEstiloMusical());
        assertEquals(cat, entidad.getCategoriaInstrumento());
    }

    @Test
    @DisplayName("Debe retornar null cuando UsuarioInputDTO es nulo")
    void testToEntity_Null() {
        assertNull(mapper.toEntity(null, null, null, null));
    }
}
