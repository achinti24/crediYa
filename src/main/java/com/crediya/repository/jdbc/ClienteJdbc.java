package com.crediya.repository.jdbc;

import com.crediya.model.Cliente;
import com.crediya.model.DatosPersona;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class ClienteJdbc extends RepositorioJdbc<Cliente> {

    public ClienteJdbc(FabricaConexiones conexiones) {
        super(conexiones, "clientes", List.of("nombre", "documento", "correo", "telefono"));
    }

    @Override
    protected void vincular(PreparedStatement sentencia, Cliente cliente) throws SQLException {
        sentencia.setString(1, cliente.getNombre());
        sentencia.setString(2, cliente.getDocumento());
        sentencia.setString(3, cliente.getCorreo());
        sentencia.setString(4, cliente.getTelefono());
    }

    @Override
    protected Cliente mapear(ResultSet fila) throws SQLException {
        DatosPersona datos = new DatosPersona(fila.getString("nombre"), fila.getString("documento"),
                fila.getString("correo"));
        Cliente cliente = new Cliente(datos, fila.getString("telefono"));
        cliente.asignarId(fila.getInt("id"));
        return cliente;
    }
}
