package com.crediya.model;

// Cliente hereda de Persona y le agrega el teléfono
public class Cliente extends Persona {

    private final String telefono;

    public Cliente(String nombre, String documento, String correo, String telefono) {
        super(nombre, documento, correo);
        this.telefono = Validador.texto(telefono, "teléfono");
    }

    public String getTelefono() {
        return telefono;
    }

    @Override
    public String describir() {
        return String.format("#%d %s | doc. %s | %s | tel. %s",
                getId(), getNombre(), getDocumento(), getCorreo(), telefono);
    }
}
