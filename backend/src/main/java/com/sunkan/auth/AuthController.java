package com.sunkan.auth;

import com.sunkan.security.JwtAuthFilter;
import com.sunkan.security.JwtService;
import com.sunkan.security.UsuarioSesion;
import com.sunkan.usuario.Usuario;
import com.sunkan.usuario.UsuarioDto;
import com.sunkan.usuario.UsuarioRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.Duration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Inicio y cierre de sesión bajo /api/auth.
 * La sesión es un JWT guardado en una cookie HttpOnly: el JavaScript del navegador no puede leerla.
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    /** Datos del formulario de acceso. */
    public record LoginRequest(
            @NotBlank @Email @Size(max = 160) String correo,
            @NotBlank @Size(max = 72) String password) {
    }

    private final UsuarioRepository usuarios;
    private final JwtService jwtService;
    private final PasswordEncoder encoder;
    private final boolean cookieSecure;
    private final String cookiePath;

    // cookieSecure y cookiePath vienen de application.yml (variables COOKIE_SECURE y COOKIE_PATH).
    public AuthController(UsuarioRepository usuarios,
                          JwtService jwtService,
                          PasswordEncoder encoder,
                          @Value("${sunkan.cookie-secure:true}") boolean cookieSecure,
                          @Value("${sunkan.cookie-path:/}") String cookiePath) {
        this.usuarios = usuarios;
        this.jwtService = jwtService;
        this.encoder = encoder;
        this.cookieSecure = cookieSecure;
        this.cookiePath = cookiePath;
    }

    /**
     * Valida correo y contraseña (contra el hash BCrypt), genera el JWT y lo envía en la cookie.
     * Si el correo no existe, la cuenta está inactiva o la contraseña no coincide, responde igual (401)
     * para no revelar cuál de las tres cosas falló.
     */
    @PostMapping("/login")
    public ResponseEntity<UsuarioDto.Respuesta> login(@Valid @RequestBody LoginRequest r) {
        Usuario u = usuarios.findByCorreoIgnoreCase(r.correo().trim())
                .filter(Usuario::isActivo)
                .filter(x -> encoder.matches(r.password(), x.getPasswordHash()))
                .orElseThrow(() -> new BadCredentialsException("Credenciales inválidas"));

        String token = jwtService.generar(u.getId());
        ResponseCookie cookie = ResponseCookie.from(JwtAuthFilter.COOKIE, token)
                .secure(cookieSecure)
                .httpOnly(true)
                .sameSite("Lax")
                .path(cookiePath)
                .maxAge(Duration.ofMinutes(jwtService.minutos()))
                .build();
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cookie.toString())
                .body(UsuarioDto.Respuesta.de(u));
    }

    /** Cierra sesión enviando la misma cookie vacía y con duración cero, así el navegador la borra. */
    @PostMapping("/logout")
    public ResponseEntity<Void> logout() {
        ResponseCookie expirada = ResponseCookie.from(JwtAuthFilter.COOKIE, "")
                .secure(cookieSecure)
                .httpOnly(true)
                .sameSite("Lax")
                .path(cookiePath)
                .maxAge(Duration.ZERO)
                .build();
        return ResponseEntity.noContent().header(HttpHeaders.SET_COOKIE, expirada.toString()).build();
    }

    /** Devuelve el usuario de la sesión. El frontend lo llama al abrir la app para saber si hay sesión. */
    @GetMapping("/me")
    public UsuarioDto.Respuesta me(@AuthenticationPrincipal UsuarioSesion sesion) {
        return usuarios.findById(sesion.id())
                .map(UsuarioDto.Respuesta::de)
                .orElseThrow(() -> new BadCredentialsException("Sesión no válida"));
    }
}
