package com.crediya.model;

import com.crediya.exception.DatosInvalidosException;

import java.math.BigDecimal;

public class Empleado extends Persona {

    private final Rol rol;
    private final BigDecimal salario;

    public Empleado(DatosPersona datos, Rol rol, BigDecimal salario) {
        super(datos);
        if (rol == null) {
            throw new DatosInvalidosException("El rol es obligatorio");
        }
        this.rol = rol;
        this.salario = Dinero.redondear(Validaciones.positivo(salario, "salario"));
    }

    public Rol getRol() {
        return rol;
    }

    public BigDecimal getSalario() {
        return salario;
    }

    @Override
    public String describir() {
        return String.format("#%d %s | doc. %s | %s | %s | salario %s",
                getId(), getNombre(), getDocumento(), rol, getCorreo(), Dinero.formatear(salario));
    }
}
