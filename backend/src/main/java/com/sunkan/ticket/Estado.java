package com.sunkan.ticket;

/** Estados de un ticket. Solo el administrador de área o el super administrador lo cierran o reabren. */
public enum Estado {
    ABIERTO,
    EN_PROCESO,
    CERRADO
}
