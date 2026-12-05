package com.sunkan.common;

/** El usuario autenticado no puede realizar la acción sobre el recurso. */
public class PermisoDenegadoException extends RuntimeException {

    public PermisoDenegadoException(String mensaje) {
        super(mensaje);
    }
}
