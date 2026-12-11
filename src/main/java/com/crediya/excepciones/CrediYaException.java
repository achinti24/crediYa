package com.crediya.excepciones;

// Esta es la excepción "padre" de todo el proyecto.
// Heredo de RuntimeException para no tener que poner "throws" en cada método.
// Así en los menús solo atrapo CrediYaException y ya cubro todos los errores míos.
public class CrediYaException extends RuntimeException {

    public CrediYaException(String mensaje) {
        super(mensaje);
    }

    // Este constructor lo uso cuando quiero guardar el error original (por ejemplo un SQLException)
    public CrediYaException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
