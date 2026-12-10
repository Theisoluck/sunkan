package com.sunkan.usuario;

/**
 * Roles del sistema.
 * SUPER_ADMIN: director, gestiona áreas y usuarios.
 * ADMIN_AREA: crea y gestiona los tickets de su área.
 * EMPLEADO: atiende los tickets que le asignan.
 */
public enum Rol {
    SUPER_ADMIN,
    ADMIN_AREA,
    EMPLEADO
}
