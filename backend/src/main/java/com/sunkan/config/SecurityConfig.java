package com.sunkan.config;

import com.sunkan.security.JwtAuthFilter;
import com.sunkan.security.JwtService;
import com.sunkan.usuario.UsuarioRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * Configuración de Spring Security.
 * EnableMethodSecurity activa las reglas PreAuthorize que llevan los controladores.
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    /** Define qué rutas son públicas, cuáles exigen sesión y cómo se valida la sesión. */
    @Bean
    SecurityFilterChain cadenaSeguridad(HttpSecurity http, JwtService jwtService, UsuarioRepository usuarios)
            throws Exception {
        http
            // La sesión viaja en una cookie con el JWT y la API solo acepta JSON. No se usa token CSRF.
            .csrf(csrf -> csrf.disable())
            // STATELESS: el servidor no guarda sesiones en memoria, cada petición se valida con el JWT.
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            // Solo login y logout son públicos. Todo lo demás exige sesión.
            .authorizeHttpRequests(a -> a
                .requestMatchers(HttpMethod.POST, "/api/auth/login", "/api/auth/logout").permitAll()
                .requestMatchers("/error").permitAll()
                .anyRequest().authenticated())
            // Sin sesión válida responde 401 en lugar de redirigir a un formulario.
            .exceptionHandling(e -> e.authenticationEntryPoint((req, res, ex) -> res.sendError(401)))
            // Nuestro filtro lee la cookie con el JWT antes del filtro estándar de usuario y contraseña.
            .addFilterBefore(new JwtAuthFilter(jwtService, usuarios), UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }

    /** Hash de contraseñas con BCrypt, que agrega una sal aleatoria a cada contraseña. */
    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
