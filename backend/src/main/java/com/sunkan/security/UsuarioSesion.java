package com.sunkan.security;

import com.sunkan.usuario.Rol;

/** Identidad del usuario autenticado en la petición actual. Se recarga desde la base en cada petición. */
public record UsuarioSesion(Long id, Rol rol, Long areaId) {
}
