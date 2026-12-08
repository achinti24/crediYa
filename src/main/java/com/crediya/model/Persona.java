package com.crediya.model;

public abstract class Persona extends EntidadIdentificable {

    private final DatosPersona datos;

    protected Persona(DatosPersona datos) {
        this.datos = datos;
    }

    public String getNombre() {
        return datos.nombre();
    }

    public String getDocumento() {
        return datos.documento();
    }

    public String getCorreo() {
        return datos.correo();
    }

    public DatosPersona getDatos() {
        return datos;
    }

    public boolean tieneDocumento(String documento) {
        return datos.documento().equalsIgnoreCase(documento.strip());
    }

    /** Ficha de una línea para mostrar en listados; cada tipo de persona añade sus propios datos. */
    public abstract String describir();

    @Override
    public String toString() {
        return describir();
    }
}
