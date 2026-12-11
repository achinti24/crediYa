package com.crediya.repositorio.archivo;

import com.crediya.model.Empleado;
import com.crediya.model.Rol;

// Formato de empleados.txt:  id|nombre|documento|rol|correo|salario
public class ConvertidorEmpleado implements ConvertidorLinea<Empleado> {

    @Override
    public String encabezado() {
        return "id|nombre|documento|rol|correo|salario";
    }

    @Override
    public String aLinea(Empleado empleado) {
        return RepositorioArchivo.unir(empleado.getId(), empleado.getNombre(), empleado.getDocumento(),
                empleado.getRol(), empleado.getCorreo(), empleado.getSalario());
    }

    @Override
    public Empleado desdeCampos(String[] campos) {
        // conversiones de String a int, enum y double
        Empleado empleado = new Empleado(campos[1], campos[2], campos[4],
                Rol.valueOf(campos[3]), Double.parseDouble(campos[5]));
        empleado.setId(Integer.parseInt(campos[0]));
        return empleado;
    }
}
