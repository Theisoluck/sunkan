package com.sunkan.common;

/** Error controlado por una regla de negocio. Su mensaje es seguro para mostrarse al usuario. */
public class ReglaNegocioException extends RuntimeException {

    public ReglaNegocioException(String mensaje) {
        super(mensaje);
    }
}
