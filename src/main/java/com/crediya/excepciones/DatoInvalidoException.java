package com.crediya.excepciones;

// La lanzo cuando el usuario escribe algo que no cumple las reglas:
// un correo mal escrito, un monto negativo, un abono más grande que la deuda, etc.
public class DatoInvalidoException extends CrediYaException {

    public DatoInvalidoException(String mensaje) {
        super(mensaje);
    }
}
