package com.crediya.model;

public class Cliente extends Persona {

    private final String telefono;

    public Cliente(DatosPersona datos, String telefono) {
        super(datos);
        this.telefono = Validaciones.textoObligatorio(telefono, "teléfono");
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
