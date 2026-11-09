package cl.duoc.msusuarios.controllers;

import cl.duoc.msusuarios.dtos.CategoriaInstrumentoInputDTO;
import cl.duoc.msusuarios.dtos.CategoriaInstrumentoResponseDTO;
import cl.duoc.msusuarios.dtos.CategoriaInstrumentoUpdateDTO;
import cl.duoc.msusuarios.services.CategoriaInstrumentoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/v1/categorias-instrumentos")
@RequiredArgsConstructor
public class CategoriaInstrumentoRestController {

    private final CategoriaInstrumentoService categoriaInstrumentoService;

    @GetMapping
    public ResponseEntity<List<CategoriaInstrumentoResponseDTO>> listarTodos() {
        log.info("Petición REST recibida para listar todas las categorías de instrumentos");
        return ResponseEntity.ok(categoriaInstrumentoService.obtenerTodos());
    }

    @GetMapping("/{id}")
    public ResponseEntity<CategoriaInstrumentoResponseDTO> obtenerPorId(@PathVariable Integer id) {
        log.info("Petición REST recibida para consultar categoría de instrumento con ID: {}", id);
        return categoriaInstrumentoService.obtenerPorId(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> {
                    log.warn("Consulta fallida: Categoría de instrumento con ID: {} no encontrada", id);
                    return ResponseEntity.notFound().build();
                });
    }

    @PostMapping
    public ResponseEntity<CategoriaInstrumentoResponseDTO> crear(@Valid @RequestBody CategoriaInstrumentoInputDTO inputDTO) {
        log.info("Petición REST recibida para crear una nueva categoría de instrumento");
        CategoriaInstrumentoResponseDTO nuevaCategoria = categoriaInstrumentoService.guardar(inputDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(nuevaCategoria);
    }

    @PutMapping("/{id}")
    public ResponseEntity<CategoriaInstrumentoResponseDTO> actualizar(@PathVariable Integer id, @Valid @RequestBody CategoriaInstrumentoUpdateDTO updateDTO) {
        log.info("Petición REST recibida para actualizar categoría de instrumento con ID: {}", id);
        return categoriaInstrumentoService.actualizar(id, updateDTO)
                .map(ResponseEntity::ok)
                .orElseGet(() -> {
                    log.warn("Actualización fallida: Categoría de instrumento con ID: {} no encontrada", id);
                    return ResponseEntity.notFound().build();
                });
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        log.info("Petición REST recibida para eliminar categoría de instrumento con ID: {}", id);
        if (categoriaInstrumentoService.eliminar(id)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}