package com.crediya.excepciones;

// Errores al guardar o leer datos: problemas con MySQL o con los archivos .txt
// Guardo la causa original para no perder el detalle del error.
public class PersistenciaException extends CrediYaException {

    public PersistenciaException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
