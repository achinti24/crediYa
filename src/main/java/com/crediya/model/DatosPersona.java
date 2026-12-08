package com.crediya.model;

/** Datos de identificación comunes a empleados y clientes. */
public record DatosPersona(String nombre, String documento, String correo) {

    public DatosPersona {
        nombre = Validaciones.textoObligatorio(nombre, "nombre");
        documento = Validaciones.textoObligatorio(documento, "documento");
        correo = Validaciones.correo(correo);
    }
}
