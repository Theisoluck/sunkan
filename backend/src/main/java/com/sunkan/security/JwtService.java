package com.sunkan.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.Optional;
import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * Genera y valida los JWT de sesión, firmados con HMAC-SHA y la llave JWT_SECRET.
 * El token solo guarda el id del usuario y sus fechas de emisión y expiración.
 */
@Service
public class JwtService {

    private static final int MINIMO_BYTES_SECRETO = 32;

    private final SecretKey llave;
    private final long minutos;

    // Si la llave falta o es corta, el backend no arranca. Así nunca corre con una firma débil.
    public JwtService(@Value("${sunkan.jwt.secret:}") String secreto,
                      @Value("${sunkan.jwt.expiration-minutes:480}") long minutos) {
        byte[] bytes = secreto.getBytes(StandardCharsets.UTF_8);
        if (bytes.length < MINIMO_BYTES_SECRETO) {
            throw new IllegalStateException("JWT_SECRET ausente o menor a 32 bytes");
        }
        this.llave = Keys.hmacShaKeyFor(bytes);
        this.minutos = minutos;
    }

    /** Crea un token con vigencia de JWT_EXPIRATION_MINUTES (480 por defecto, 8 horas). */
    public String generar(Long usuarioId) {
        Instant ahora = Instant.now();
        return Jwts.builder()
                .subject(String.valueOf(usuarioId))
                .issuedAt(Date.from(ahora))
                .expiration(Date.from(ahora.plus(minutos, ChronoUnit.MINUTES)))
                .signWith(llave)
                .compact();
    }

    /** Minutos de vigencia. También define la duración de la cookie. */
    public long minutos() {
        return minutos;
    }

    /** Verifica firma y expiración. Devuelve el id del usuario o vacío si el token no es válido. */
    public Optional<Long> validar(String token) {
        try {
            Claims claims = Jwts.parser().verifyWith(llave).build().parseSignedClaims(token).getPayload();
            return Optional.of(Long.valueOf(claims.getSubject()));
        } catch (JwtException | IllegalArgumentException e) {
            return Optional.empty();
        }
    }
}
