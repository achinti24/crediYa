package com.crediya.repositorio.mysql;

import com.crediya.excepciones.PersistenciaException;
import com.crediya.model.Empleado;
import com.crediya.model.Rol;
import com.crediya.repositorio.Repositorio;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

// Empleados en MySQL con JDBC.
// Siempre uso PreparedStatement con ? para que lo que escribe el usuario
// no se mezcle con el SQL (evita la inyección SQL).
public class EmpleadoMySql implements Repositorio<Empleado> {

    private static final String INSERTAR =
            "INSERT INTO empleados (nombre, documento, rol, correo, salario) VALUES (?, ?, ?, ?, ?)";
    private static final String BUSCAR_POR_ID =
            "SELECT id, nombre, documento, rol, correo, salario FROM empleados WHERE id = ?";
    private static final String LISTAR =
            "SELECT id, nombre, documento, rol, correo, salario FROM empleados ORDER BY id";

    // Los empleados solo se registran, en el sistema no hay opción de editarlos, por eso solo hago INSERT
    @Override
    public Empleado guardar(Empleado empleado) {
        try (Connection conexion = ConexionBD.getInstancia().getConexion();
             PreparedStatement sentencia = conexion.prepareStatement(INSERTAR, Statement.RETURN_GENERATED_KEYS)) {
            sentencia.setString(1, empleado.getNombre());
            sentencia.setString(2, empleado.getDocumento());
            sentencia.setString(3, empleado.getRol().name());
            sentencia.setString(4, empleado.getCorreo());
            sentencia.setDouble(5, empleado.getSalario());
            sentencia.executeUpdate();
            // MySQL genera el id con AUTO_INCREMENT, aquí lo recupero y se lo pongo al objeto
            try (ResultSet llaves = sentencia.getGeneratedKeys()) {
                if (llaves.next()) {
                    empleado.setId(llaves.getInt(1));
                }
            }
            return empleado;
        } catch (SQLException e) {
            throw new PersistenciaException("Error al guardar el empleado en MySQL: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Empleado> buscarPorId(int id) {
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
            throw new PersistenciaException("Error al buscar el empleado en MySQL: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Empleado> listar() {
        List<Empleado> lista = new ArrayList<>();
        try (Connection conexion = ConexionBD.getInstancia().getConexion();
             PreparedStatement sentencia = conexion.prepareStatement(LISTAR);
             ResultSet filas = sentencia.executeQuery()) {
            while (filas.next()) {
                lista.add(leerFila(filas));
            }
            return lista;
        } catch (SQLException e) {
            throw new PersistenciaException("Error al listar los empleados en MySQL: " + e.getMessage(), e);
        }
    }

    // Convierte la fila actual del ResultSet en un objeto Empleado
    private Empleado leerFila(ResultSet fila) throws SQLException {
        Empleado empleado = new Empleado(fila.getString("nombre"), fila.getString("documento"),
                fila.getString("correo"), Rol.valueOf(fila.getString("rol")), fila.getDouble("salario"));
        empleado.setId(fila.getInt("id"));
        return empleado;
    }
}
