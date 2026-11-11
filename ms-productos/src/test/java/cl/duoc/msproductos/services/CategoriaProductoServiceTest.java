package cl.duoc.msproductos.services;

import cl.duoc.msproductos.dto.CategoriaProductoInputDTO;
import cl.duoc.msproductos.dto.CategoriaProductoResponseDTO;
import cl.duoc.msproductos.dto.CategoriaProductoUpdateDTO;
import cl.duoc.msproductos.mapper.CategoriaProductoMapper;
import cl.duoc.msproductos.models.CategoriaProducto;
import cl.duoc.msproductos.repositories.CategoriaProductoRepository;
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
@DisplayName("Pruebas Unitarias - CategoriaProductoService")
class CategoriaProductoServiceTest {

    @Mock
    private CategoriaProductoRepository categoriaProductoRepository;

    @Mock
    private CategoriaProductoMapper mapper;

    @InjectMocks
    private CategoriaProductoService categoriaProductoService;

    private Faker faker;

    @BeforeEach
    void setUp() {
        faker = new Faker();
    }

    @Test
    @DisplayName("Debe listar todas las categorías mapeadas a ResponseDTO")
    void testObtenerTodos() {
        CategoriaProducto cat1 = CategoriaProducto.builder().idCategoriaProd(1).nombreCategoriaProd("Teclados").build();
        CategoriaProducto cat2 = CategoriaProducto.builder().idCategoriaProd(2).nombreCategoriaProd("Vientos").build();

        CategoriaProductoResponseDTO dto1 = CategoriaProductoResponseDTO.builder().idCategoriaProd(1).nombreCategoriaProd("Teclados").build();
        CategoriaProductoResponseDTO dto2 = CategoriaProductoResponseDTO.builder().idCategoriaProd(2).nombreCategoriaProd("Vientos").build();

        when(categoriaProductoRepository.findAll()).thenReturn(List.of(cat1, cat2));
        when(mapper.toResponseDTO(cat1)).thenReturn(dto1);
        when(mapper.toResponseDTO(cat2)).thenReturn(dto2);

        List<CategoriaProductoResponseDTO> resultado = categoriaProductoService.obtenerTodos();

        assertNotNull(resultado);
        assertEquals(2, resultado.size());
        assertEquals("Teclados", resultado.get(0).getNombreCategoriaProd());
        assertEquals("Vientos", resultado.get(1).getNombreCategoriaProd());
        verify(categoriaProductoRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("Debe obtener categoría por ID cuando existe")
    void testObtenerPorId_Existente() {
        Integer id = faker.number().positive();
        String nombre = faker.music().genre() + " Gear";
        CategoriaProducto categoria = CategoriaProducto.builder().idCategoriaProd(id).nombreCategoriaProd(nombre).build();
        CategoriaProductoResponseDTO dto = CategoriaProductoResponseDTO.builder().idCategoriaProd(id).nombreCategoriaProd(nombre).build();

        when(categoriaProductoRepository.findById(id)).thenReturn(Optional.of(categoria));
        when(mapper.toResponseDTO(categoria)).thenReturn(dto);

        Optional<CategoriaProductoResponseDTO> resultado = categoriaProductoService.obtenerPorId(id);

        assertTrue(resultado.isPresent());
        assertEquals(id, resultado.get().getIdCategoriaProd());
        assertEquals(nombre, resultado.get().getNombreCategoriaProd());
        verify(categoriaProductoRepository, times(1)).findById(id);
    }

    @Test
    @DisplayName("Debe retornar Optional.empty al buscar categoría por ID inexistente")
    void testObtenerPorId_NoExistente() {
        Integer id = faker.number().positive();
        when(categoriaProductoRepository.findById(id)).thenReturn(Optional.empty());

        Optional<CategoriaProductoResponseDTO> resultado = categoriaProductoService.obtenerPorId(id);

        assertTrue(resultado.isEmpty());
        verify(categoriaProductoRepository, times(1)).findById(id);
        verify(mapper, never()).toResponseDTO(any());
    }

    @Test
    @DisplayName("Debe guardar categoría exitosamente")
    void testGuardar_Exitoso() {
        String nombre = faker.music().genre();
        CategoriaProductoInputDTO inputDTO = CategoriaProductoInputDTO.builder()
                .nombreCategoriaProd(nombre)
                .build();

        CategoriaProducto categoriaAGuardar = CategoriaProducto.builder()
                .nombreCategoriaProd(nombre)
                .build();

        CategoriaProducto categoriaGuardada = CategoriaProducto.builder()
                .idCategoriaProd(faker.number().positive())
                .nombreCategoriaProd(nombre)
                .build();

        CategoriaProductoResponseDTO responseDTO = CategoriaProductoResponseDTO.builder()
                .idCategoriaProd(categoriaGuardada.getIdCategoriaProd())
                .nombreCategoriaProd(nombre)
                .build();

        when(mapper.toEntity(inputDTO)).thenReturn(categoriaAGuardar);
        when(categoriaProductoRepository.save(categoriaAGuardar)).thenReturn(categoriaGuardada);
        when(mapper.toResponseDTO(categoriaGuardada)).thenReturn(responseDTO);

        CategoriaProductoResponseDTO resultado = categoriaProductoService.guardar(inputDTO);

        assertNotNull(resultado);
        assertEquals(categoriaGuardada.getIdCategoriaProd(), resultado.getIdCategoriaProd());
        assertEquals(nombre, resultado.getNombreCategoriaProd());
        verify(categoriaProductoRepository, times(1)).save(categoriaAGuardar);
    }

    @Test
    @DisplayName("Debe actualizar categoría cuando el ID existe")
    void testActualizar_Exitoso() {
        Integer id = faker.number().positive();
        String nuevoNombre = faker.music().genre() + " Edición Especial";

        CategoriaProductoUpdateDTO updateDTO = CategoriaProductoUpdateDTO.builder()
                .nombreCategoriaProd(nuevoNombre)
                .build();

        CategoriaProducto categoriaExistente = CategoriaProducto.builder()
                .idCategoriaProd(id)
                .nombreCategoriaProd("Nombre Antiguo")
                .build();

        CategoriaProducto categoriaActualizada = CategoriaProducto.builder()
                .idCategoriaProd(id)
                .nombreCategoriaProd(nuevoNombre)
                .build();

        CategoriaProductoResponseDTO responseDTO = CategoriaProductoResponseDTO.builder()
                .idCategoriaProd(id)
                .nombreCategoriaProd(nuevoNombre)
                .build();

        when(categoriaProductoRepository.findById(id)).thenReturn(Optional.of(categoriaExistente));
        when(categoriaProductoRepository.save(categoriaExistente)).thenReturn(categoriaActualizada);
        when(mapper.toResponseDTO(categoriaActualizada)).thenReturn(responseDTO);

        Optional<CategoriaProductoResponseDTO> resultado = categoriaProductoService.actualizar(id, updateDTO);

        assertTrue(resultado.isPresent());
        assertEquals(nuevoNombre, resultado.get().getNombreCategoriaProd());
        verify(categoriaProductoRepository, times(1)).save(categoriaExistente);
    }

    @Test
    @DisplayName("Debe retornar Optional.empty al actualizar categoría inexistente")
    void testActualizar_NoExiste() {
        Integer id = faker.number().positive();
        CategoriaProductoUpdateDTO updateDTO = CategoriaProductoUpdateDTO.builder()
                .nombreCategoriaProd("Cables")
                .build();

        when(categoriaProductoRepository.findById(id)).thenReturn(Optional.empty());

        Optional<CategoriaProductoResponseDTO> resultado = categoriaProductoService.actualizar(id, updateDTO);

        assertTrue(resultado.isEmpty());
        verify(categoriaProductoRepository, never()).save(any());
    }

    @Test
    @DisplayName("Debe eliminar categoría y retornar true cuando existe")
    void testEliminar_Existe() {
        Integer id = faker.number().positive();
        when(categoriaProductoRepository.existsById(id)).thenReturn(true);
        doNothing().when(categoriaProductoRepository).deleteById(id);

        boolean resultado = categoriaProductoService.eliminar(id);

        assertTrue(resultado);
        verify(categoriaProductoRepository, times(1)).deleteById(id);
    }

    @Test
    @DisplayName("Debe retornar false al eliminar categoría cuando no existe")
    void testEliminar_NoExiste() {
        Integer id = faker.number().positive();
        when(categoriaProductoRepository.existsById(id)).thenReturn(false);

        boolean resultado = categoriaProductoService.eliminar(id);

        assertFalse(resultado);
        verify(categoriaProductoRepository, never()).deleteById(any());
    }
}
