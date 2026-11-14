package cl.duoc.msauth.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AuthResponseDTO {
    private String token;
    // Opcional: puedes incluir tipo de token, expiración, etc.
    private String type = "Bearer";

    public AuthResponseDTO(String token) {
        this.token = token;
    }
}