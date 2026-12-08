package com.crediya.ui;

import com.crediya.model.DatosPersona;

final class LecturaPersona {

    private LecturaPersona() {
    }

    static DatosPersona leerDatos(Consola consola) {
        String nombre = consola.leerTexto("Nombre completo");
        String documento = consola.leerTexto("Documento");
        String correo = consola.leerTexto("Correo");
        return new DatosPersona(nombre, documento, correo);
    }
}
