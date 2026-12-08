package com.crediya.exception;

public class RecursoNoEncontradoException extends CrediYaException {

    public RecursoNoEncontradoException(String recurso, int id) {
        super("No existe " + recurso + " con id " + id);
    }
}
