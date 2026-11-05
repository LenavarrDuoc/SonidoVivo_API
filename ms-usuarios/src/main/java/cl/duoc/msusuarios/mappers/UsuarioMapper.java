package cl.duoc.msusuarios.mappers;

import cl.duoc.msusuarios.dtos.UsuarioInputDTO;
import cl.duoc.msusuarios.dtos.UsuarioResponseDTO;
import cl.duoc.msusuarios.models.CategoriaInstrumento;
import cl.duoc.msusuarios.models.EstiloMusical;
import cl.duoc.msusuarios.models.Rol;
import cl.duoc.msusuarios.models.Usuario;
import org.springframework.stereotype.Component;

import java.time.format.DateTimeFormatter;

@Component
public class UsuarioMapper {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public UsuarioResponseDTO toResponseDTO(Usuario usuario) {
        if (usuario == null) {
            return null;
        }

        String fechaNacimientoStr = usuario.getFechaNacimiento() != null
                ? usuario.getFechaNacimiento().format(DATE_FORMATTER)
                : null;

        String fechaRegistroStr = usuario.getFechaRegistro() != null
                ? usuario.getFechaRegistro().format(DATE_TIME_FORMATTER)
                : null;

        return UsuarioResponseDTO.builder()
                .idUsuario(usuario.getIdUsuario())
                .run(usuario.getRun())
                .pnombre(usuario.getPnombre())
                .snombre(usuario.getSnombre())
                .apaterno(usuario.getApaterno())
                .amaterno(usuario.getAmaterno())
                .correo(usuario.getCorreo())
                .fechaNacimiento(fechaNacimientoStr)
                .direccion(usuario.getDireccion())
                .comuna(usuario.getComuna())
                .fechaRegistro(fechaRegistroStr)
                .nombreRol(usuario.getRol() != null ? usuario.getRol().getNombreRol() : null)
                .nombreEstilo(usuario.getEstiloMusical() != null ? usuario.getEstiloMusical().getNombreEstilo() : null)
                .nombreCategoriaInst(usuario.getCategoriaInstrumento() != null ? usuario.getCategoriaInstrumento().getNombreCategoriaInst() : null)
                .build();
    }

    public Usuario toEntity(UsuarioInputDTO dto, Rol rol, EstiloMusical estilo, CategoriaInstrumento categoriaInst) {
        if (dto == null) {
            return null;
        }

        return Usuario.builder()
                .run(dto.getRun())
                .pnombre(dto.getPnombre())
                .snombre(dto.getSnombre())
                .apaterno(dto.getApaterno())
                .amaterno(dto.getAmaterno())
                .correo(dto.getCorreo())
                .passwordHash(dto.getPasswordHash())
                .fechaNacimiento(dto.getFechaNacimiento())
                .direccion(dto.getDireccion())
                .comuna(dto.getComuna())
                .rol(rol)
                .estiloMusical(estilo)
                .categoriaInstrumento(categoriaInst)
                .build();
    }
}