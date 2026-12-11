package com.crediya.excepciones;

// La lanzo cuando buscan un id que no existe (un cliente, un préstamo...).
public class NoEncontradoException extends CrediYaException {

    // Recibo qué se buscaba y el id para armar un mensaje claro, ej: "No existe cliente con id 5"
    public NoEncontradoException(String queSeBuscaba, int id) {
        super("No existe " + queSeBuscaba + " con id " + id);
    }
}
