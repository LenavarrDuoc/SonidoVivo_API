package cl.duoc.msusuarios.controllers;

import cl.duoc.msusuarios.dtos.RolInputDTO;
import cl.duoc.msusuarios.dtos.RolResponseDTO;
import cl.duoc.msusuarios.dtos.RolUpdateDTO;
import cl.duoc.msusuarios.services.RolService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/v1/roles")
@RequiredArgsConstructor
@Tag(name = "Roles", description = "Endpoints para la gestión de roles de usuario")
public class RolRestController {

    private final RolService rolService;

    // Este endpoint debe ser consumido por el FrontEnd al cargar la lista de roles de usuario en "Pantalla Administrador".
    @Operation(
            summary = "Listar todos los roles",
            description = "Retorna el listado completo de roles de usuario registrados en el sistema."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Lista de roles recuperada exitosamente",
                    content = @Content(
                            mediaType = "application/json",
                            array = @ArraySchema(schema = @Schema(implementation = RolResponseDTO.class))
                    )
            ),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content)
    })
    @GetMapping
    public ResponseEntity<List<RolResponseDTO>> listarTodos() {
        log.info("Recibiendo solicitud para listar todos los roles.");
        List<RolResponseDTO> roles = rolService.obtenerTodos();
        log.info("Se encontraron {} roles.", roles.size());
        return ResponseEntity.ok(roles);
    }

    @Operation(
            summary = "Obtener rol por ID",
            description = "Retorna los detalles de un rol específico a partir de su identificador único."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Rol encontrado exitosamente",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = RolResponseDTO.class)
                    )
            ),
            @ApiResponse(responseCode = "404", description = "Rol no encontrado con el ID especificado", content = @Content),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content)
    })
    @GetMapping("/{id}")
    public ResponseEntity<RolResponseDTO> obtenerPorId(
            @Parameter(description = "Identificador único (ID) del rol", required = true, example = "1")
            @PathVariable Integer id) {
        log.info("Petición REST recibida para consultar rol con ID: {}", id);
        return rolService.obtenerPorId(id)
                .map(rol -> {
                    log.info("Rol con ID: {} encontrado exitosamente.", id);
                    return ResponseEntity.ok(rol);
                })
                .orElseGet(() -> {
                    log.warn("Rol con ID: {} no encontrado.", id);
                    return ResponseEntity.notFound().build();
                });
    }

    @Operation(
            summary = "Crear un nuevo rol",
            description = "Registra un nuevo rol de usuario en la base de datos."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "Rol creado exitosamente",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = RolResponseDTO.class)
                    )
            ),
            @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos", content = @Content),
            @ApiResponse(responseCode = "409", description = "Conflicto: Ya existe un rol con ese nombre", content = @Content),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content)
    })
    @PostMapping
    public ResponseEntity<RolResponseDTO> crear(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Datos para crear el nuevo rol",
                    required = true,
                    content = @Content(schema = @Schema(implementation = RolInputDTO.class))
            )
            @Valid @RequestBody RolInputDTO inputDTO) {
        log.info("Recibiendo solicitud para crear un nuevo rol: {}", inputDTO.getNombreRol());
        RolResponseDTO nuevoRol = rolService.guardar(inputDTO);
        log.info("Rol creado exitosamente con ID: {}", nuevoRol.getIdRol());
        return ResponseEntity.status(HttpStatus.CREATED).body(nuevoRol);
    }

    @Operation(
            summary = "Actualizar un rol existente",
            description = "Actualiza los datos de un rol de usuario identificado por su ID."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Rol actualizado exitosamente",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = RolResponseDTO.class)
                    )
            ),
            @ApiResponse(responseCode = "400", description = "Datos de actualización inválidos", content = @Content),
            @ApiResponse(responseCode = "404", description = "Rol no encontrado con el ID especificado", content = @Content),
            @ApiResponse(responseCode = "409", description = "Conflicto: El nombre de rol ya se encuentra en uso", content = @Content),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content)
    })
    @PutMapping("/{id}")
    public ResponseEntity<RolResponseDTO> actualizar(
            @Parameter(description = "Identificador único (ID) del rol a actualizar", required = true, example = "1")
            @PathVariable Integer id,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Nuevos datos del rol",
                    required = true,
                    content = @Content(schema = @Schema(implementation = RolUpdateDTO.class))
            )
            @Valid @RequestBody RolUpdateDTO updateDTO) {
        log.info("Recibiendo solicitud para actualizar el rol con ID: {}", id);
        return rolService.actualizar(id, updateDTO)
                .map(actualizado -> {
                    log.info("Rol con ID: {} actualizado exitosamente.", id);
                    return ResponseEntity.ok(actualizado);
                })
                .orElseGet(() -> {
                    log.warn("No se pudo actualizar. Rol con ID: {} no encontrado.", id);
                    return ResponseEntity.notFound().build();
                });
    }

    @Operation(
            summary = "Eliminar un rol",
            description = "Elimina permanentemente un rol del sistema mediante su ID."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Rol eliminado exitosamente"),
            @ApiResponse(responseCode = "404", description = "Rol no encontrado con el ID especificado", content = @Content),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content)
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(
            @Parameter(description = "Identificador único (ID) del rol a eliminar", required = true, example = "1")
            @PathVariable Integer id) {
        log.info("Recibiendo solicitud para eliminar el rol con ID: {}", id);
        if (rolService.eliminar(id)) {
            log.info("Rol con ID: {} eliminado exitosamente.", id);
            return ResponseEntity.noContent().build();
        }
        log.warn("No se pudo eliminar. Rol con ID: {} no encontrado.", id);
        return ResponseEntity.notFound().build();
    }
}
