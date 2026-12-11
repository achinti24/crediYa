package com.crediya.repositorio.mysql;

import com.crediya.excepciones.PersistenciaException;
import com.crediya.model.Cliente;
import com.crediya.repositorio.Repositorio;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

// Clientes en MySQL. Funciona igual que EmpleadoMySql.
public class ClienteMySql implements Repositorio<Cliente> {

    private static final String INSERTAR =
            "INSERT INTO clientes (nombre, documento, correo, telefono) VALUES (?, ?, ?, ?)";
    private static final String BUSCAR_POR_ID =
            "SELECT id, nombre, documento, correo, telefono FROM clientes WHERE id = ?";
    private static final String LISTAR =
            "SELECT id, nombre, documento, correo, telefono FROM clientes ORDER BY id";

    // Los clientes tampoco se editan, solo se registran
    @Override
    public Cliente guardar(Cliente cliente) {
        try (Connection conexion = ConexionBD.getInstancia().getConexion();
             PreparedStatement sentencia = conexion.prepareStatement(INSERTAR, Statement.RETURN_GENERATED_KEYS)) {
            sentencia.setString(1, cliente.getNombre());
            sentencia.setString(2, cliente.getDocumento());
            sentencia.setString(3, cliente.getCorreo());
            sentencia.setString(4, cliente.getTelefono());
            sentencia.executeUpdate();
            try (ResultSet llaves = sentencia.getGeneratedKeys()) {
                if (llaves.next()) {
                    cliente.setId(llaves.getInt(1));
                }
            }
            return cliente;
        } catch (SQLException e) {
            throw new PersistenciaException("Error al guardar el cliente en MySQL: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Cliente> buscarPorId(int id) {
        try (Connection conexion = ConexionBD.getInstancia().getConexion();
             PreparedStatement sentencia = conexion.prepareStatement(BUSCAR_POR_ID)) {
            sentencia.setInt(1, id);
            try (ResultSet fila = sentencia.executeQuery()) {
                if (fila.next()) {
                    return Optional.of(leerFila(fila));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al buscar el cliente en MySQL: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Cliente> listar() {
        List<Cliente> lista = new ArrayList<>();
        try (Connection conexion = ConexionBD.getInstancia().getConexion();
             PreparedStatement sentencia = conexion.prepareStatement(LISTAR);
             ResultSet filas = sentencia.executeQuery()) {
            while (filas.next()) {
                lista.add(leerFila(filas));
            }
            return lista;
        } catch (SQLException e) {
            throw new PersistenciaException("Error al listar los clientes en MySQL: " + e.getMessage(), e);
        }
    }

    private Cliente leerFila(ResultSet fila) throws SQLException {
        Cliente cliente = new Cliente(fila.getString("nombre"), fila.getString("documento"),
                fila.getString("correo"), fila.getString("telefono"));
        cliente.setId(fila.getInt("id"));
        return cliente;
    }
}
