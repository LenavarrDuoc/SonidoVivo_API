package cl.duoc.msusuarios.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(auth -> auth
                        // 1. Permitir acceso libre a los endpoints de especificación OpenAPI y Swagger
                        .requestMatchers(
                                "/v3/api-docs/**",
                                "/swagger-ui/**",
                                "/swagger-ui.html",
                                "/api/v1/usuarios/v3/api-docs"
                        ).permitAll()

                        // 2. Rutas públicas del microservicio
                        .requestMatchers(
                                "/api/v1/usuarios/**",
                                "/api/v1/roles/**",
                                "/api/v1/estilos-musicales/**",
                                "/api/v1/categorias-instrumentos/**"
                        ).permitAll()

                        // 3. Cualquier otra petición
                        .anyRequest().permitAll() // Cambiar a .authenticated() en el futuro al implementar JWT
                );
        return http.build();
    }
}