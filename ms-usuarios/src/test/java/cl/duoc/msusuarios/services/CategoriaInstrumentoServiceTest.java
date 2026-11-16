package cl.duoc.msusuarios.services;

import cl.duoc.msusuarios.dtos.CategoriaInstrumentoInputDTO;
import cl.duoc.msusuarios.dtos.CategoriaInstrumentoResponseDTO;
import cl.duoc.msusuarios.dtos.CategoriaInstrumentoUpdateDTO;
import cl.duoc.msusuarios.mappers.CategoriaInstrumentoMapper;
import cl.duoc.msusuarios.models.CategoriaInstrumento;
import cl.duoc.msusuarios.repositories.CategoriaInstrumentoRepository;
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
@DisplayName("Pruebas Unitarias - CategoriaInstrumentoService")
class CategoriaInstrumentoServiceTest {

    @Mock
    private CategoriaInstrumentoRepository categoriaInstrumentoRepository;

    @Mock
    private CategoriaInstrumentoMapper mapper;

    @InjectMocks
    private CategoriaInstrumentoService categoriaInstrumentoService;

    private Faker faker;

    @BeforeEach
    void setUp() {
        faker = new Faker();
    }

    @Test
    @DisplayName("Debe listar todas las categorías de instrumentos mapeadas a DTO")
    void testObtenerTodos() {
        CategoriaInstrumento c1 = CategoriaInstrumento.builder().idCategoriaInst(1).nombreCategoriaInst("Cuerdas").build();
        CategoriaInstrumento c2 = CategoriaInstrumento.builder().idCategoriaInst(2).nombreCategoriaInst("Vientos").build();

        when(categoriaInstrumentoRepository.findAll()).thenReturn(List.of(c1, c2));
        when(mapper.toResponseDTO(c1)).thenReturn(CategoriaInstrumentoResponseDTO.builder().idCategoriaInst(1).nombreCategoriaInst("Cuerdas").build());
        when(mapper.toResponseDTO(c2)).thenReturn(CategoriaInstrumentoResponseDTO.builder().idCategoriaInst(2).nombreCategoriaInst("Vientos").build());

        List<CategoriaInstrumentoResponseDTO> resultado = categoriaInstrumentoService.obtenerTodos();

        assertNotNull(resultado);
        assertEquals(2, resultado.size());
        verify(categoriaInstrumentoRepository, times(1)).findAll();
        verify(mapper, times(2)).toResponseDTO(any(CategoriaInstrumento.class));
    }

    @Test
    @DisplayName("Debe obtener una categoría de instrumento por ID cuando existe")
    void testObtenerPorId_Existe() {
        CategoriaInstrumento cat = CategoriaInstrumento.builder().idCategoriaInst(1).nombreCategoriaInst("Cuerdas").build();
        CategoriaInstrumentoResponseDTO dto = CategoriaInstrumentoResponseDTO.builder().idCategoriaInst(1).nombreCategoriaInst("Cuerdas").build();

        when(categoriaInstrumentoRepository.findById(1)).thenReturn(Optional.of(cat));
        when(mapper.toResponseDTO(cat)).thenReturn(dto);

        Optional<CategoriaInstrumentoResponseDTO> resultado = categoriaInstrumentoService.obtenerPorId(1);

        assertTrue(resultado.isPresent());
        assertEquals("Cuerdas", resultado.get().getNombreCategoriaInst());
        verify(categoriaInstrumentoRepository, times(1)).findById(1);
    }

    @Test
    @DisplayName("Debe retornar Optional.empty() cuando la categoría por ID no existe")
    void testObtenerPorId_NoExiste() {
        when(categoriaInstrumentoRepository.findById(99)).thenReturn(Optional.empty());

        Optional<CategoriaInstrumentoResponseDTO> resultado = categoriaInstrumentoService.obtenerPorId(99);

        assertFalse(resultado.isPresent());
        verify(categoriaInstrumentoRepository, times(1)).findById(99);
    }

    @Test
    @DisplayName("Debe guardar una nueva categoría de instrumento exitosamente")
    void testGuardar() {
        String nombre = "Percusión";
        CategoriaInstrumentoInputDTO inputDTO = CategoriaInstrumentoInputDTO.builder().nombreCategoriaInst(nombre).build();
        CategoriaInstrumento entidad = CategoriaInstrumento.builder().nombreCategoriaInst(nombre).build();
        CategoriaInstrumento guardada = CategoriaInstrumento.builder().idCategoriaInst(3).nombreCategoriaInst(nombre).build();
        CategoriaInstrumentoResponseDTO responseDTO = CategoriaInstrumentoResponseDTO.builder().idCategoriaInst(3).nombreCategoriaInst(nombre).build();

        when(mapper.toEntity(inputDTO)).thenReturn(entidad);
        when(categoriaInstrumentoRepository.save(entidad)).thenReturn(guardada);
        when(mapper.toResponseDTO(guardada)).thenReturn(responseDTO);

        CategoriaInstrumentoResponseDTO resultado = categoriaInstrumentoService.guardar(inputDTO);

        assertNotNull(resultado);
        assertEquals(3, resultado.getIdCategoriaInst());
        assertEquals(nombre, resultado.getNombreCategoriaInst());
        verify(categoriaInstrumentoRepository, times(1)).save(entidad);
    }

    @Test
    @DisplayName("Debe actualizar una categoría de instrumento existente")
    void testActualizar_Existe() {
        Integer id = 1;
        CategoriaInstrumento existente = CategoriaInstrumento.builder().idCategoriaInst(id).nombreCategoriaInst("Cuerda").build();
        CategoriaInstrumentoUpdateDTO updateDTO = CategoriaInstrumentoUpdateDTO.builder().nombreCategoriaInst("Cuerdas").build();
        CategoriaInstrumento actualizada = CategoriaInstrumento.builder().idCategoriaInst(id).nombreCategoriaInst("Cuerdas").build();
        CategoriaInstrumentoResponseDTO responseDTO = CategoriaInstrumentoResponseDTO.builder().idCategoriaInst(id).nombreCategoriaInst("Cuerdas").build();

        when(categoriaInstrumentoRepository.findById(id)).thenReturn(Optional.of(existente));
        when(categoriaInstrumentoRepository.save(existente)).thenReturn(actualizada);
        when(mapper.toResponseDTO(actualizada)).thenReturn(responseDTO);

        Optional<CategoriaInstrumentoResponseDTO> resultado = categoriaInstrumentoService.actualizar(id, updateDTO);

        assertTrue(resultado.isPresent());
        assertEquals("Cuerdas", resultado.get().getNombreCategoriaInst());
        verify(categoriaInstrumentoRepository, times(1)).save(existente);
    }

    @Test
    @DisplayName("Debe retornar Optional.empty() al actualizar una categoría inexistente")
    void testActualizar_NoExiste() {
        Integer id = 99;
        CategoriaInstrumentoUpdateDTO updateDTO = CategoriaInstrumentoUpdateDTO.builder().nombreCategoriaInst("Teclados").build();

        when(categoriaInstrumentoRepository.findById(id)).thenReturn(Optional.empty());

        Optional<CategoriaInstrumentoResponseDTO> resultado = categoriaInstrumentoService.actualizar(id, updateDTO);

        assertFalse(resultado.isPresent());
        verify(categoriaInstrumentoRepository, never()).save(any());
    }

    @Test
    @DisplayName("Debe eliminar una categoría existente y retornar true")
    void testEliminar_Existe() {
        Integer id = 1;
        when(categoriaInstrumentoRepository.existsById(id)).thenReturn(true);

        boolean resultado = categoriaInstrumentoService.eliminar(id);

        assertTrue(resultado);
        verify(categoriaInstrumentoRepository, times(1)).deleteById(id);
    }

    @Test
    @DisplayName("Debe retornar false al intentar eliminar una categoría inexistente")
    void testEliminar_NoExiste() {
        Integer id = 99;
        when(categoriaInstrumentoRepository.existsById(id)).thenReturn(false);

        boolean resultado = categoriaInstrumentoService.eliminar(id);

        assertFalse(resultado);
        verify(categoriaInstrumentoRepository, never()).deleteById(any());
    }
}
