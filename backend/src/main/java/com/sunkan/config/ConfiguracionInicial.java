package com.sunkan.config;

import com.sunkan.usuario.Rol;
import com.sunkan.usuario.Usuario;
import com.sunkan.usuario.UsuarioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Crea el super administrador inicial a partir de variables de entorno, si aún no existe.
 * Las credenciales nunca viven en el código.
 */
@Component
public class ConfiguracionInicial implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(ConfiguracionInicial.class);

    private final UsuarioRepository usuarios;
    private final PasswordEncoder encoder;
    private final String correo;
    private final String password;

    public ConfiguracionInicial(UsuarioRepository usuarios,
                                PasswordEncoder encoder,
                                @Value("${sunkan.admin.correo:}") String correo,
                                @Value("${sunkan.admin.password:}") String password) {
        this.usuarios = usuarios;
        this.encoder = encoder;
        this.correo = correo;
        this.password = password;
    }

    /** Se ejecuta una sola vez, al arrancar la aplicación. */
    @Override
    public void run(ApplicationArguments args) {
        // Si ya hay super administrador, no hace nada.
        if (usuarios.existsByRol(Rol.SUPER_ADMIN)) {
            return;
        }
        if (correo.isBlank() || password.isBlank()) {
            log.warn("No existe super administrador y faltan SUPER_ADMIN_EMAIL o SUPER_ADMIN_PASSWORD");
            return;
        }
        if (password.length() < 8) {
            throw new IllegalStateException("SUPER_ADMIN_PASSWORD debe tener al menos 8 caracteres");
        }
        // La contraseña se guarda como hash BCrypt, nunca en texto plano.
        Usuario admin = new Usuario();
        admin.setNombre("Super administrador");
        admin.setCorreo(correo.trim().toLowerCase());
        admin.setPasswordHash(encoder.encode(password));
        admin.setRol(Rol.SUPER_ADMIN);
        admin.setActivo(true);
        usuarios.save(admin);
        log.info("Super administrador inicial creado");
    }
}
