package cl.duoc.msusuarios.services;

import cl.duoc.msusuarios.dtos.RolInputDTO;
import cl.duoc.msusuarios.dtos.RolResponseDTO;
import cl.duoc.msusuarios.dtos.RolUpdateDTO;
import cl.duoc.msusuarios.mappers.RolMapper;
import cl.duoc.msusuarios.models.Rol;
import cl.duoc.msusuarios.repositories.RolRepository;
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
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Pruebas Unitarias - RolService")
class RolServiceTest {

    @Mock
    private RolRepository rolRepository;

    @Mock
    private RolMapper mapper;

    @InjectMocks
    private RolService rolService;

    private Faker faker;

    @BeforeEach
    void setUp() {
        faker = new Faker();
    }

    @Test
    @DisplayName("Debe listar todos los roles mapeados a DTO")
    void testObtenerTodos() {
        Rol r1 = Rol.builder().idRol(1).nombreRol("ROLE_ADMIN").build();
        Rol r2 = Rol.builder().idRol(2).nombreRol("ROLE_CLIENTE").build();

        when(rolRepository.findAll()).thenReturn(List.of(r1, r2));
        when(mapper.toResponseDTO(r1)).thenReturn(RolResponseDTO.builder().idRol(1).nombreRol("ROLE_ADMIN").build());
        when(mapper.toResponseDTO(r2)).thenReturn(RolResponseDTO.builder().idRol(2).nombreRol("ROLE_CLIENTE").build());

        List<RolResponseDTO> resultado = rolService.obtenerTodos();

        assertNotNull(resultado);
        assertEquals(2, resultado.size());
        verify(rolRepository, times(1)).findAll();
        verify(mapper, times(2)).toResponseDTO(any(Rol.class));
    }

    @Test
    @DisplayName("Debe obtener un rol por ID cuando existe")
    void testObtenerPorId_Existe() {
        Rol rol = Rol.builder().idRol(1).nombreRol("ROLE_ADMIN").build();
        RolResponseDTO dto = RolResponseDTO.builder().idRol(1).nombreRol("ROLE_ADMIN").build();

        when(rolRepository.findById(1)).thenReturn(Optional.of(rol));
        when(mapper.toResponseDTO(rol)).thenReturn(dto);

        Optional<RolResponseDTO> resultado = rolService.obtenerPorId(1);

        assertTrue(resultado.isPresent());
        assertEquals("ROLE_ADMIN", resultado.get().getNombreRol());
        verify(rolRepository, times(1)).findById(1);
    }

    @Test
    @DisplayName("Debe retornar Optional.empty() cuando el rol por ID no existe")
    void testObtenerPorId_NoExiste() {
        when(rolRepository.findById(99)).thenReturn(Optional.empty());

        Optional<RolResponseDTO> resultado = rolService.obtenerPorId(99);

        assertFalse(resultado.isPresent());
        verify(rolRepository, times(1)).findById(99);
    }

    @Test
    @DisplayName("Debe guardar un nuevo rol exitosamente")
    void testGuardar() {
        String nombre = "ROLE_MODERADOR";
        RolInputDTO inputDTO = RolInputDTO.builder().nombreRol(nombre).build();
        Rol rolEntidad = Rol.builder().nombreRol(nombre).build();
        Rol rolGuardado = Rol.builder().idRol(3).nombreRol(nombre).build();
        RolResponseDTO responseDTO = RolResponseDTO.builder().idRol(3).nombreRol(nombre).build();

        when(mapper.toEntity(inputDTO)).thenReturn(rolEntidad);
        when(rolRepository.save(rolEntidad)).thenReturn(rolGuardado);
        when(mapper.toResponseDTO(rolGuardado)).thenReturn(responseDTO);

        RolResponseDTO resultado = rolService.guardar(inputDTO);

        assertNotNull(resultado);
        assertEquals(3, resultado.getIdRol());
        assertEquals(nombre, resultado.getNombreRol());
        verify(rolRepository, times(1)).save(rolEntidad);
    }

    @Test
    @DisplayName("Debe actualizar un rol existente")
    void testActualizar_Existe() {
        Integer id = 1;
        Rol rolExistente = Rol.builder().idRol(id).nombreRol("ROLE_OLD").build();
        RolUpdateDTO updateDTO = RolUpdateDTO.builder().nombreRol("ROLE_NEW").build();
        Rol rolActualizado = Rol.builder().idRol(id).nombreRol("ROLE_NEW").build();
        RolResponseDTO responseDTO = RolResponseDTO.builder().idRol(id).nombreRol("ROLE_NEW").build();

        when(rolRepository.findById(id)).thenReturn(Optional.of(rolExistente));
        when(rolRepository.save(rolExistente)).thenReturn(rolActualizado);
        when(mapper.toResponseDTO(rolActualizado)).thenReturn(responseDTO);

        Optional<RolResponseDTO> resultado = rolService.actualizar(id, updateDTO);

        assertTrue(resultado.isPresent());
        assertEquals("ROLE_NEW", resultado.get().getNombreRol());
        verify(rolRepository, times(1)).save(rolExistente);
    }

    @Test
    @DisplayName("Debe retornar Optional.empty() al actualizar un rol inexistente")
    void testActualizar_NoExiste() {
        Integer id = 99;
        RolUpdateDTO updateDTO = RolUpdateDTO.builder().nombreRol("ROLE_NEW").build();

        when(rolRepository.findById(id)).thenReturn(Optional.empty());

        Optional<RolResponseDTO> resultado = rolService.actualizar(id, updateDTO);

        assertFalse(resultado.isPresent());
        verify(rolRepository, never()).save(any());
    }

    @Test
    @DisplayName("Debe eliminar un rol existente y retornar true")
    void testEliminar_Existe() {
        Integer id = 1;
        when(rolRepository.existsById(id)).thenReturn(true);

        boolean resultado = rolService.eliminar(id);

        assertTrue(resultado);
        verify(rolRepository, times(1)).deleteById(id);
    }

    @Test
    @DisplayName("Debe retornar false al intentar eliminar un rol inexistente")
    void testEliminar_NoExiste() {
        Integer id = 99;
        when(rolRepository.existsById(id)).thenReturn(false);

        boolean resultado = rolService.eliminar(id);

        assertFalse(resultado);
        verify(rolRepository, never()).deleteById(any());
    }
}
