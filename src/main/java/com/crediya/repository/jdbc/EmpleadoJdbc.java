package com.crediya.repository.jdbc;

import com.crediya.model.DatosPersona;
import com.crediya.model.Empleado;
import com.crediya.model.Rol;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class EmpleadoJdbc extends RepositorioJdbc<Empleado> {

    public EmpleadoJdbc(FabricaConexiones conexiones) {
        super(conexiones, "empleados", List.of("nombre", "documento", "rol", "correo", "salario"));
    }

    @Override
    protected void vincular(PreparedStatement sentencia, Empleado empleado) throws SQLException {
        sentencia.setString(1, empleado.getNombre());
        sentencia.setString(2, empleado.getDocumento());
        sentencia.setString(3, empleado.getRol().name());
        sentencia.setString(4, empleado.getCorreo());
        sentencia.setBigDecimal(5, empleado.getSalario());
    }

    @Override
    protected Empleado mapear(ResultSet fila) throws SQLException {
        DatosPersona datos = new DatosPersona(fila.getString("nombre"), fila.getString("documento"),
                fila.getString("correo"));
        Empleado empleado = new Empleado(datos, Rol.valueOf(fila.getString("rol")), fila.getBigDecimal("salario"));
        empleado.asignarId(fila.getInt("id"));
        return empleado;
    }
}
