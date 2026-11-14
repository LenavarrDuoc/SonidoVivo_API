package cl.duoc.msauth.services;

import cl.duoc.msauth.dtos.UsuarioResponseDTO;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@Service
public class JwtService {

    @Value("${jwt.secret}")
    private String secretKey;

    @Value("${jwt.expiration}")
    private long jwtExpiration;

    public String generarToken(UsuarioResponseDTO usuario) {
        log.debug("Iniciando construcción de claims para el token del usuario ID: {}", usuario.getIdUsuario());

        Map<String, Object> extraClaims = new HashMap<>();
        extraClaims.put("rol", usuario.getNombreRol());
        extraClaims.put("id", usuario.getIdUsuario());

        try {
            log.debug("Firmando y compactando token JWT para el usuario ID: {}", usuario.getIdUsuario());
            String token = Jwts.builder()
                    .claims(extraClaims)
                    .subject(usuario.getCorreo())
                    .issuedAt(new Date(System.currentTimeMillis()))
                    .expiration(new Date(System.currentTimeMillis() + jwtExpiration))
                    .signWith(getSignInKey())
                    .compact();

            log.info("Token JWT generado exitosamente para el usuario ID: {}", usuario.getIdUsuario());
            return token;

        } catch (Exception e) {
            log.error("Error crítico al intentar generar el token JWT para el usuario ID: {}. Causa: {}",
                    usuario.getIdUsuario(), e.getMessage());
            throw new RuntimeException("Error al generar el token de seguridad");
        }
    }

    private SecretKey getSignInKey() {
        log.trace("Decodificando la clave secreta base64 para firma HMAC");
        byte[] keyBytes = Decoders.BASE64.decode(secretKey);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    public boolean isTokenValido(String token) {
        try {
            extraerClaims(token); // Si no lanza excepción, el token es válido y está firmado correctamente
            return true;
        } catch (Exception e) {
            log.error("Token inválido o expirado: {}", e.getMessage());
            return false;
        }
    }

    public String extraerCorreo(String token) {
        return extraerClaims(token).getSubject();
    }

    public String extraerRol(String token) {
        return extraerClaims(token).get("rol", String.class);
    }

    private io.jsonwebtoken.Claims extraerClaims(String token) {
        return Jwts.parser()
                .verifyWith(getSignInKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}