package com.crediya.repository.archivo;

import com.crediya.model.DatosPersona;
import com.crediya.model.Empleado;
import com.crediya.model.Rol;

import java.math.BigDecimal;
import java.util.List;

public class FormatoEmpleado implements FormatoLinea<Empleado> {

    @Override
    public List<String> columnas() {
        return List.of("id", "nombre", "documento", "rol", "correo", "salario");
    }

    @Override
    public List<String> aCampos(Empleado empleado) {
        return List.of(String.valueOf(empleado.getId()), empleado.getNombre(), empleado.getDocumento(),
                empleado.getRol().name(), empleado.getCorreo(), empleado.getSalario().toPlainString());
    }

    @Override
    public Empleado desdeCampos(String[] campos) {
        DatosPersona datos = new DatosPersona(campos[1], campos[2], campos[4]);
        Empleado empleado = new Empleado(datos, Rol.valueOf(campos[3]), new BigDecimal(campos[5]));
        empleado.asignarId(Integer.parseInt(campos[0]));
        return empleado;
    }
}
