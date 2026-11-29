package cl.duoc.msusuarios.controllers;

import cl.duoc.msusuarios.dtos.*;
import cl.duoc.msusuarios.services.UsuarioService;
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
@RequestMapping("/api/v1/usuarios")
@RequiredArgsConstructor
@Tag(name = "Usuarios", description = "Endpoints para la gestión y administración de usuarios")
public class UsuarioRestController {

    private final UsuarioService usuarioService;

    //Méto.do verificado.
    @Operation(
            summary = "Listar todos los usuarios",
            description = "Obtiene una lista con todos los usuarios registrados en el sistema, incluyendo sus relaciones asociadas (rol, estilo musical y categoría de instrumento)."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Lista de usuarios recuperada exitosamente",
                    content = @Content(
                            mediaType = "application/json",
                            array = @ArraySchema(schema = @Schema(implementation = UsuarioResponseDTO.class))
                    )
            ),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content)
    })
    @GetMapping
    public ResponseEntity<List<UsuarioResponseDTO>> listarTodos() {
        log.info("Recibida petición para listar todos los usuarios");
        return ResponseEntity.ok(usuarioService.obtenerTodos());
    }

    //Méto.do verificado.
    @Operation(
            summary = "Obtener un usuario por ID",
            description = "Retorna la información detallada de un usuario específico según su identificador único."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Usuario encontrado",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = UsuarioResponseDTO.class)
                    )
            ),
            @ApiResponse(responseCode = "404", description = "Usuario no encontrado", content = @Content),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content)
    })
    @GetMapping("/{id}")
    public ResponseEntity<UsuarioResponseDTO> obtenerPorId(
            @Parameter(description = "Identificador único (ID) del usuario", required = true, example = "1")
            @PathVariable Integer id) {
        log.info("Recibida petición para obtener usuario con ID: {}", id);
        return usuarioService.obtenerPorId(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> {
                    log.warn("Usuario con ID {} no encontrado", id);
                    return ResponseEntity.notFound().build();
                });
    }

    //Méto.do verificado.
    @Operation(
            summary = "Crear un nuevo usuario",
            description = "Registra un nuevo usuario en la base de datos con contraseña encriptada y validación de campos obligatorios."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "Usuario creado exitosamente",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = UsuarioResponseDTO.class)
                    )
            ),
            @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos o faltantes", content = @Content),
            @ApiResponse(responseCode = "409", description = "Conflicto: RUN o correo electrónico ya registrado", content = @Content),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content)
    })
    @PostMapping
    public ResponseEntity<UsuarioResponseDTO> crear(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Datos requeridos para el registro del usuario",
                    required = true,
                    content = @Content(schema = @Schema(implementation = UsuarioInputDTO.class))
            )
            @Valid @RequestBody UsuarioInputDTO usuarioInputDTO) {
        log.info("Recibida petición para crear nuevo usuario con RUN: {}", usuarioInputDTO.getRun());
        UsuarioResponseDTO nuevoUsuario = usuarioService.guardar(usuarioInputDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(nuevoUsuario);

    }


    //Méto.do verificado.
    @Operation(
            summary = "Verificar disponibilidad de correo electrónico",
            description = "Verifica si una dirección de correo electrónico ya se encuentra registrada en el sistema."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Consulta realizada correctamente. Retorna true si el correo ya existe, false en caso contrario.",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = Boolean.class, example = "false")
                    )
            ),
            @ApiResponse(responseCode = "400", description = "Formato de correo electrónico inválido", content = @Content),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content)
    })
    @PostMapping("/check-email")
    public ResponseEntity<Boolean> verificarCorreo(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "DTO con la dirección de correo a verificar",
                    required = true,
                    content = @Content(schema = @Schema(implementation = ValidacionCorreoDTO.class))
            )
            @Valid @RequestBody ValidacionCorreoDTO dto) {
        log.info("Recibida petición para verificar un correo de usuario");
        return ResponseEntity.ok(usuarioService.existsByCorreo(dto.correo()));
        //Se recibe correo por body a través de un JSON y se recibe con un DTO para no exponer datos sensibles en query URL ni en logs.
    }

    //Méto.do verificado.
    @Operation(
            summary = "Actualizar datos de un usuario",
            description = "Actualiza los datos personales y asignaciones de un usuario existente identificado por su ID."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Usuario actualizado exitosamente",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = UsuarioResponseDTO.class)
                    )
            ),
            @ApiResponse(responseCode = "400", description = "Datos de actualización inválidos", content = @Content),
            @ApiResponse(responseCode = "404", description = "Usuario no encontrado con el ID especificado", content = @Content),
            @ApiResponse(responseCode = "409", description = "Conflicto: Correo electrónico duplicado con otro usuario", content = @Content),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content)
    })
    @PutMapping("/{id}")
    public ResponseEntity<UsuarioResponseDTO> actualizar(
            @Parameter(description = "Identificador único (ID) del usuario a actualizar", required = true, example = "8")
            @PathVariable Integer id,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Nuevos datos del usuario a actualizar",
                    required = true,
                    content = @Content(schema = @Schema(implementation = UsuarioUpdateDTO.class))
            )
            @Valid @RequestBody UsuarioUpdateDTO usuarioUpdateDTO) {
        log.info("Recibida petición para actualizar datos del usuario ID: {}", id);
        return usuarioService.actualizar(id, usuarioUpdateDTO)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    //Méto.do verificado.
    @Operation(
            summary = "Actualizar contraseña de un usuario",
            description = "Permite modificar la contraseña de acceso de un usuario previa validación de su contraseña actual."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Contraseña actualizada exitosamente"),
            @ApiResponse(responseCode = "400", description = "Contraseña actual incorrecta o nueva contraseña no cumple con los requisitos de seguridad", content = @Content),
            @ApiResponse(responseCode = "404", description = "Usuario no encontrado", content = @Content),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content)
    })
    @PatchMapping("/{id}/password-update")
    public ResponseEntity<Void> actualizarPassword(
            @Parameter(description = "Identificador único (ID) del usuario", required = true, example = "1")
            @PathVariable Integer id,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Objeto con la contraseña actual y la nueva contraseña",
                    required = true,
                    content = @Content(schema = @Schema(implementation = UpdatePasswordDTO.class))
            )
            @Valid @RequestBody UpdatePasswordDTO updatePasswordDTO) {
        log.info("Recibida petición para cambiar contraseña de usuario ID: {}", id);
        usuarioService.actualizarPassword(id, updatePasswordDTO);
        return ResponseEntity.noContent().build();
    }

    //Méto.do verificado.
    @Operation(
            summary = "Eliminar un usuario",
            description = "Elimina permanentemente del sistema al usuario correspondiente al ID proporcionado."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Usuario eliminado exitosamente"),
            @ApiResponse(responseCode = "404", description = "Usuario no encontrado con el ID proporcionado", content = @Content),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content)
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(
            @Parameter(description = "Identificador único (ID) del usuario a eliminar", required = true, example = "1")
            @PathVariable Integer id) {
        log.info("Recibida petición para eliminar usuario con ID: {}", id);
        if (usuarioService.eliminar(id)) {
            log.info("Usuario con ID {} eliminado exitosamente", id);
            return ResponseEntity.noContent().build();
        }
        log.warn("No se pudo eliminar. Usuario con ID {} no encontrado", id);
        return ResponseEntity.notFound().build();
    }
// Antiguo intento de sistema de Login:
/*    @PostMapping("/login")
    @Operation(summary = "Autenticar usuario", description = "Valida las credenciales de correo y contraseña")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Autenticación exitosa"),
            @ApiResponse(responseCode = "401", description = "Credenciales inválidas")
    })
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequestDTO loginDto) {

        return usuarioService.autenticarUsuario(loginDto)
                .map(usuario -> ResponseEntity.ok().body(usuario))
                .orElseGet(() -> ResponseEntity.status(HttpStatus.UNAUTHORIZED).build());
    }*/
}
