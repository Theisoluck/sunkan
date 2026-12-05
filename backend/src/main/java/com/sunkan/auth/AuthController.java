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
import java.util.Optional;
import java.util.UUID;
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

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    public record LoginRequest(
            @NotBlank @Email @Size(max = 160) String correo,
            @NotBlank @Size(max = 72) String password) {
    }

    private final UsuarioRepository usuarios;
    private final JwtService jwtService;
    private final PasswordEncoder encoder;
    private final boolean cookieSecure;
    /** Hash de referencia: se compara siempre, así el tiempo de respuesta no revela si el correo existe. */
    private final String hashSenuelo;

    public AuthController(UsuarioRepository usuarios,
                          JwtService jwtService,
                          PasswordEncoder encoder,
                          @Value("${sunkan.cookie-secure:true}") boolean cookieSecure) {
        this.usuarios = usuarios;
        this.jwtService = jwtService;
        this.encoder = encoder;
        this.cookieSecure = cookieSecure;
        this.hashSenuelo = encoder.encode(UUID.randomUUID().toString());
    }

    @PostMapping("/login")
    public ResponseEntity<UsuarioDto.Respuesta> login(@Valid @RequestBody LoginRequest r) {
        Optional<Usuario> candidato = usuarios.findByCorreoIgnoreCase(r.correo().trim());
        String hash = candidato.map(Usuario::getPasswordHash).orElse(hashSenuelo);
        boolean coincide = encoder.matches(r.password(), hash);
        Usuario u = candidato
                .filter(Usuario::isActivo)
                .filter(x -> coincide)
                .orElseThrow(() -> new BadCredentialsException("Credenciales inválidas"));

        String token = jwtService.generar(u.getId());
        ResponseCookie cookie = ResponseCookie.from(JwtAuthFilter.COOKIE, token)
                .httpOnly(true)
                .secure(cookieSecure)
                .sameSite("Strict")
                .path("/")
                .maxAge(Duration.ofMinutes(jwtService.minutos()))
                .build();
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cookie.toString())
                .body(UsuarioDto.Respuesta.de(u));
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout() {
        ResponseCookie expirada = ResponseCookie.from(JwtAuthFilter.COOKIE, "")
                .httpOnly(true)
                .secure(cookieSecure)
                .sameSite("Strict")
                .path("/")
                .maxAge(Duration.ZERO)
                .build();
        return ResponseEntity.noContent().header(HttpHeaders.SET_COOKIE, expirada.toString()).build();
    }

    @GetMapping("/me")
    public UsuarioDto.Respuesta me(@AuthenticationPrincipal UsuarioSesion sesion) {
        return usuarios.findById(sesion.id())
                .map(UsuarioDto.Respuesta::de)
                .orElseThrow(() -> new BadCredentialsException("Sesión no válida"));
    }
}
