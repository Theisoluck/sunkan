package com.sunkan.common;

/** El recurso no existe o el usuario no tiene acceso a verlo. Se responde 404 para no revelar existencia. */
public class RecursoNoEncontradoException extends RuntimeException {

    public RecursoNoEncontradoException() {
        super("Recurso no encontrado");
    }
}
