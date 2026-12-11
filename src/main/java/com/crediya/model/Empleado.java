package com.crediya.model;

import com.crediya.excepciones.DatoInvalidoException;

// Empleado hereda de Persona y le agrega rol y salario
public class Empleado extends Persona {

    private final Rol rol;
    private final double salario;

    public Empleado(String nombre, String documento, String correo, Rol rol, double salario) {
        super(nombre, documento, correo); // primero se construye la parte de Persona
        if (rol == null) {
            throw new DatoInvalidoException("El rol es obligatorio");
        }
        this.rol = rol;
        this.salario = Dinero.redondear(Validador.positivo(salario, "salario"));
    }

    public Rol getRol() {
        return rol;
    }

    public double getSalario() {
        return salario;
    }

    // Sobrescribo el método abstracto de Persona con los datos del empleado
    @Override
    public String describir() {
        return String.format("#%d %s | doc. %s | %s | %s | salario %s",
                getId(), getNombre(), getDocumento(), rol, getCorreo(), Dinero.formatear(salario));
    }
}
