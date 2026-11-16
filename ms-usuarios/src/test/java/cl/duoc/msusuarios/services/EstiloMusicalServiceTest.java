package cl.duoc.msusuarios.services;

import cl.duoc.msusuarios.dtos.EstiloMusicalInputDTO;
import cl.duoc.msusuarios.dtos.EstiloMusicalResponseDTO;
import cl.duoc.msusuarios.dtos.EstiloMusicalUpdateDTO;
import cl.duoc.msusuarios.mappers.EstiloMusicalMapper;
import cl.duoc.msusuarios.models.EstiloMusical;
import cl.duoc.msusuarios.repositories.EstiloMusicalRepository;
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
@DisplayName("Pruebas Unitarias - EstiloMusicalService")
class EstiloMusicalServiceTest {

    @Mock
    private EstiloMusicalRepository estiloMusicalRepository;

    @Mock
    private EstiloMusicalMapper mapper;

    @InjectMocks
    private EstiloMusicalService estiloMusicalService;

    private Faker faker;

    @BeforeEach
    void setUp() {
        faker = new Faker();
    }

    @Test
    @DisplayName("Debe listar todos los estilos musicales mapeados a DTO")
    void testObtenerTodos() {
        EstiloMusical e1 = EstiloMusical.builder().idEstilo(1).nombreEstilo("Rock").build();
        EstiloMusical e2 = EstiloMusical.builder().idEstilo(2).nombreEstilo("Jazz").build();

        when(estiloMusicalRepository.findAll()).thenReturn(List.of(e1, e2));
        when(mapper.toResponseDTO(e1)).thenReturn(EstiloMusicalResponseDTO.builder().idEstilo(1).nombreEstilo("Rock").build());
        when(mapper.toResponseDTO(e2)).thenReturn(EstiloMusicalResponseDTO.builder().idEstilo(2).nombreEstilo("Jazz").build());

        List<EstiloMusicalResponseDTO> resultado = estiloMusicalService.obtenerTodos();

        assertNotNull(resultado);
        assertEquals(2, resultado.size());
        verify(estiloMusicalRepository, times(1)).findAll();
        verify(mapper, times(2)).toResponseDTO(any(EstiloMusical.class));
    }

    @Test
    @DisplayName("Debe obtener un estilo musical por ID cuando existe")
    void testObtenerPorId_Existe() {
        EstiloMusical estilo = EstiloMusical.builder().idEstilo(1).nombreEstilo("Rock").build();
        EstiloMusicalResponseDTO dto = EstiloMusicalResponseDTO.builder().idEstilo(1).nombreEstilo("Rock").build();

        when(estiloMusicalRepository.findById(1)).thenReturn(Optional.of(estilo));
        when(mapper.toResponseDTO(estilo)).thenReturn(dto);

        Optional<EstiloMusicalResponseDTO> resultado = estiloMusicalService.obtenerPorId(1);

        assertTrue(resultado.isPresent());
        assertEquals("Rock", resultado.get().getNombreEstilo());
        verify(estiloMusicalRepository, times(1)).findById(1);
    }

    @Test
    @DisplayName("Debe retornar Optional.empty() cuando el estilo musical por ID no existe")
    void testObtenerPorId_NoExiste() {
        when(estiloMusicalRepository.findById(99)).thenReturn(Optional.empty());

        Optional<EstiloMusicalResponseDTO> resultado = estiloMusicalService.obtenerPorId(99);

        assertFalse(resultado.isPresent());
        verify(estiloMusicalRepository, times(1)).findById(99);
    }

    @Test
    @DisplayName("Debe guardar un nuevo estilo musical exitosamente")
    void testGuardar() {
        String nombre = "Blues";
        EstiloMusicalInputDTO inputDTO = EstiloMusicalInputDTO.builder().nombreEstilo(nombre).build();
        EstiloMusical entidad = EstiloMusical.builder().nombreEstilo(nombre).build();
        EstiloMusical guardado = EstiloMusical.builder().idEstilo(3).nombreEstilo(nombre).build();
        EstiloMusicalResponseDTO responseDTO = EstiloMusicalResponseDTO.builder().idEstilo(3).nombreEstilo(nombre).build();

        when(mapper.toEntity(inputDTO)).thenReturn(entidad);
        when(estiloMusicalRepository.save(entidad)).thenReturn(guardado);
        when(mapper.toResponseDTO(guardado)).thenReturn(responseDTO);

        EstiloMusicalResponseDTO resultado = estiloMusicalService.guardar(inputDTO);

        assertNotNull(resultado);
        assertEquals(3, resultado.getIdEstilo());
        assertEquals(nombre, resultado.getNombreEstilo());
        verify(estiloMusicalRepository, times(1)).save(entidad);
    }

    @Test
    @DisplayName("Debe actualizar un estilo musical existente")
    void testActualizar_Existe() {
        Integer id = 1;
        EstiloMusical existente = EstiloMusical.builder().idEstilo(id).nombreEstilo("Clásico").build();
        EstiloMusicalUpdateDTO updateDTO = EstiloMusicalUpdateDTO.builder().nombreEstilo("Clásica").build();
        EstiloMusical actualizado = EstiloMusical.builder().idEstilo(id).nombreEstilo("Clásica").build();
        EstiloMusicalResponseDTO responseDTO = EstiloMusicalResponseDTO.builder().idEstilo(id).nombreEstilo("Clásica").build();

        when(estiloMusicalRepository.findById(id)).thenReturn(Optional.of(existente));
        when(estiloMusicalRepository.save(existente)).thenReturn(actualizado);
        when(mapper.toResponseDTO(actualizado)).thenReturn(responseDTO);

        Optional<EstiloMusicalResponseDTO> resultado = estiloMusicalService.actualizar(id, updateDTO);

        assertTrue(resultado.isPresent());
        assertEquals("Clásica", resultado.get().getNombreEstilo());
        verify(estiloMusicalRepository, times(1)).save(existente);
    }

    @Test
    @DisplayName("Debe retornar Optional.empty() al actualizar un estilo inexistente")
    void testActualizar_NoExiste() {
        Integer id = 99;
        EstiloMusicalUpdateDTO updateDTO = EstiloMusicalUpdateDTO.builder().nombreEstilo("Pop").build();

        when(estiloMusicalRepository.findById(id)).thenReturn(Optional.empty());

        Optional<EstiloMusicalResponseDTO> resultado = estiloMusicalService.actualizar(id, updateDTO);

        assertFalse(resultado.isPresent());
        verify(estiloMusicalRepository, never()).save(any());
    }

    @Test
    @DisplayName("Debe eliminar un estilo musical existente y retornar true")
    void testEliminar_Existe() {
        Integer id = 1;
        when(estiloMusicalRepository.existsById(id)).thenReturn(true);

        boolean resultado = estiloMusicalService.eliminar(id);

        assertTrue(resultado);
        verify(estiloMusicalRepository, times(1)).deleteById(id);
    }

    @Test
    @DisplayName("Debe retornar false al intentar eliminar un estilo inexistente")
    void testEliminar_NoExiste() {
        Integer id = 99;
        when(estiloMusicalRepository.existsById(id)).thenReturn(false);

        boolean resultado = estiloMusicalService.eliminar(id);

        assertFalse(resultado);
        verify(estiloMusicalRepository, never()).deleteById(any());
    }
}
