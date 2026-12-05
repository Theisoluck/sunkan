package com.sunkan.common;

/** Se superó el número de intentos fallidos de inicio de sesión. */
public class DemasiadosIntentosException extends RuntimeException {

    public DemasiadosIntentosException() {
        super("Demasiados intentos fallidos. Intenta de nuevo en 15 minutos.");
    }
}
