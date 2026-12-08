package com.crediya.exception;

public class PersistenciaException extends CrediYaException {

    public PersistenciaException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
