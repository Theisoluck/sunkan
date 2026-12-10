package com.sunkan;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.security.servlet.UserDetailsServiceAutoConfiguration;

/**
 * Punto de entrada del backend: arranca Spring Boot y carga controladores, servicios y seguridad.
 */
// Sin usuario en memoria por defecto: la autenticación es propia (JWT en cookie) y así no se escribe
// una contraseña generada en los logs.
@SpringBootApplication(exclude = UserDetailsServiceAutoConfiguration.class)
public class SunkanApplication {

    public static void main(String[] args) {
        SpringApplication.run(SunkanApplication.class, args);
    }
}
