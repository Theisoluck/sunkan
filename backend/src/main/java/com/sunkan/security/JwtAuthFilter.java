package com.sunkan.security;

import com.sunkan.usuario.Usuario;
import com.sunkan.usuario.UsuarioRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Lee el JWT de la cookie de sesión, valida la firma y recarga el usuario desde la base.
 * Si el usuario fue desactivado o cambió de rol, el cambio aplica de inmediato.
 */
public class JwtAuthFilter extends OncePerRequestFilter {

    /** Nombre de la cookie donde viaja el JWT. */
    public static final String COOKIE = "sunkan_sesion";

    private final JwtService jwtService;
    private final UsuarioRepository usuarios;

    public JwtAuthFilter(JwtService jwtService, UsuarioRepository usuarios) {
        this.jwtService = jwtService;
        this.usuarios = usuarios;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String token = leerCookie(request);
        if (token != null) {
            // Token válido, usuario existente y activo: se registra como autenticado en esta petición.
            jwtService.validar(token)
                    .flatMap(usuarios::findById)
                    .filter(Usuario::isActivo)
                    .ifPresent(u -> {
                        UsuarioSesion sesion = new UsuarioSesion(
                                u.getId(),
                                u.getRol(),
                                u.getArea() == null ? null : u.getArea().getId());
                        // El rol se convierte en ROLE_<ROL> para que funcione hasRole('...') en PreAuthorize.
                        var autenticacion = new UsernamePasswordAuthenticationToken(
                                sesion,
                                null,
                                List.of(new SimpleGrantedAuthority("ROLE_" + u.getRol().name())));
                        SecurityContextHolder.getContext().setAuthentication(autenticacion);
                    });
        }
        // Siempre continúa. Si no hubo sesión, Spring Security responde 401 en las rutas protegidas.
        chain.doFilter(request, response);
    }

    /** Devuelve el valor de la cookie de sesión o null si no viene. */
    private String leerCookie(HttpServletRequest request) {
        Cookie[] cookies = request.getCookies();
        if (cookies == null) {
            return null;
        }
        return Arrays.stream(cookies)
                .filter(c -> COOKIE.equals(c.getName()))
                .map(Cookie::getValue)
                .findFirst()
                .orElse(null);
    }
}
