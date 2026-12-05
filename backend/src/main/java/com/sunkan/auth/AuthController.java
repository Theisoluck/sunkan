package com.sunkan.auth;

import com.sunkan.common.DemasiadosIntentosException;
import com.sunkan.security.JwtAuthFilter;
import com.sunkan.security.JwtService;
import com.sunkan.security.UsuarioSesion;
import com.sunkan.usuario.Usuario;
import com.sunkan.usuario.UsuarioDto;
import com.sunkan.usuario.UsuarioRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.Duration;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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

    private static final Logger log = LoggerFactory.getLogger(AuthController.class);

    public record LoginRequest(
            @NotBlank @Email @Size(max = 160) String correo,
            @NotBlank @Size(max = 72) String password) {
    }

    private final UsuarioRepository usuarios;
    private final JwtService jwtService;
    private final PasswordEncoder encoder;
    private final boolean cookieSecure;
    private final ControlIntentosLogin intentos;
    /** Hash de referencia: se compara siempre, así el tiempo de respuesta no revela si el correo existe. */
    private final String hashSenuelo;

    public AuthController(UsuarioRepository usuarios,
                          JwtService jwtService,
                          PasswordEncoder encoder,
                          ControlIntentosLogin intentos,
                          @Value("${sunkan.cookie-secure:true}") boolean cookieSecure) {
        this.usuarios = usuarios;
        this.jwtService = jwtService;
        this.encoder = encoder;
        this.intentos = intentos;
        this.cookieSecure = cookieSecure;
        this.hashSenuelo = encoder.encode(UUID.randomUUID().toString());
    }

    @PostMapping("/login")
    public ResponseEntity<UsuarioDto.Respuesta> login(@Valid @RequestBody LoginRequest r, HttpServletRequest request) {
        String correo = r.correo().trim().toLowerCase(Locale.ROOT);
        String ip = ipCliente(request);
        if (intentos.bloqueado(correo, ip)) {
            throw new DemasiadosIntentosException();
        }

        Optional<Usuario> candidato = usuarios.findByCorreoIgnoreCase(correo);
        String hash = candidato.map(Usuario::getPasswordHash).orElse(hashSenuelo);
        boolean coincide = encoder.matches(r.password(), hash);
        Usuario u = candidato
                .filter(Usuario::isActivo)
                .filter(x -> coincide)
                .orElse(null);
        if (u == null) {
            if (intentos.registrarFallo(correo, ip)) {
                log.warn("Inicio de sesión bloqueado temporalmente por intentos fallidos");
            }
            throw new BadCredentialsException("Credenciales inválidas");
        }
        intentos.reiniciar(correo, ip);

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

    /**
     * IP real del cliente. El backend solo es alcanzable a través del proxy Nginx, que agrega la IP de
     * conexión al final de X-Forwarded-For. Se toma el último valor: los anteriores los puede inventar el cliente.
     */
    static String ipCliente(HttpServletRequest request) {
        String reenviada = request.getHeader("X-Forwarded-For");
        if (reenviada != null && !reenviada.isBlank()) {
            String[] partes = reenviada.split(",");
            String ultima = partes[partes.length - 1].trim();
            if (!ultima.isEmpty()) {
                return ultima;
            }
        }
        return request.getRemoteAddr();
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
