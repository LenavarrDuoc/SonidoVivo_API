package cl.duoc.msauth.mappers;

import cl.duoc.msauth.dtos.AuthResponseDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class AuthMapper {

    public AuthResponseDTO toAuthResponseDTO(String jwtToken) {
        log.debug("Mapeando token a AuthResponseDTO");
        return new AuthResponseDTO(jwtToken);
    }

    /**
     * Ofusca el correo para no exponerlo completo en los logs.
     * Ejemplo: juan.perez@gmail.com -> ju***@gmail.com
     */
    public String ofuscarCorreo(String correo) {
        if (correo == null || !correo.contains("@")) {
            return "***";
        }
        try {
            String[] partes = correo.split("@");
            String nombre = partes[0];
            String dominio = partes[1];

            String nombreOfuscado = nombre.length() > 2
                    ? nombre.substring(0, 2) + "***"
                    : "***";

            return nombreOfuscado + "@" + dominio;
        } catch (Exception e) {
            log.warn("Error al intentar ofuscar el correo en el mapper");
            return "***@***";
        }
    }
}