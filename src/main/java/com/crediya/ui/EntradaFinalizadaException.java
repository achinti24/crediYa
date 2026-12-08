package com.crediya.ui;

/** La entrada estándar se cerró (Ctrl+Z / Ctrl+D o fin de un archivo redirigido). */
public class EntradaFinalizadaException extends RuntimeException {

    public EntradaFinalizadaException() {
        super("La entrada estándar se cerró");
    }
}
