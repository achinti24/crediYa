package com.crediya.repository.jdbc;

import com.crediya.exception.PersistenciaException;
import com.crediya.model.Identificable;
import com.crediya.repository.Repositorio;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * Plantilla (patrón Template Method) con el SQL común de inserción, actualización y consulta.
 * Cada subclase solo indica cómo vincular sus columnas y cómo reconstruir la entidad desde una fila.
 * Los nombres de tabla y columnas son constantes del código, nunca datos del usuario.
 */
public abstract class RepositorioJdbc<T extends Identificable> implements Repositorio<T> {

    private final FabricaConexiones conexiones;
    private final String tabla;
    private final List<String> columnas;

    protected RepositorioJdbc(FabricaConexiones conexiones, String tabla, List<String> columnas) {
        this.conexiones = conexiones;
        this.tabla = tabla;
        this.columnas = List.copyOf(columnas);
    }

    /** Asigna los valores de la entidad a los parámetros 1..n, en el orden de {@code columnas}. */
    protected abstract void vincular(PreparedStatement sentencia, T entidad) throws SQLException;

    protected abstract T mapear(ResultSet fila) throws SQLException;

    @Override
    public T guardar(T entidad) {
        try (Connection conexion = conexiones.abrir()) {
            if (entidad.esNueva()) {
                insertar(conexion, entidad);
            } else {
                actualizar(conexion, entidad);
            }
            return entidad;
        } catch (SQLException e) {
            throw new PersistenciaException("Error de MySQL al guardar en " + tabla + ": " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<T> buscarPorId(int id) {
        String sql = sqlSelect() + " WHERE id = ?";
        try (Connection conexion = conexiones.abrir();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setInt(1, id);
            try (ResultSet filas = sentencia.executeQuery()) {
                return filas.next() ? Optional.of(mapear(filas)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error de MySQL al consultar " + tabla + ": " + e.getMessage(), e);
        }
    }

    @Override
    public List<T> listarTodos() {
        try (Connection conexion = conexiones.abrir();
             PreparedStatement sentencia = conexion.prepareStatement(sqlSelect() + " ORDER BY id");
             ResultSet filas = sentencia.executeQuery()) {
            List<T> entidades = new ArrayList<>();
            while (filas.next()) {
                entidades.add(mapear(filas));
            }
            return entidades;
        } catch (SQLException e) {
            throw new PersistenciaException("Error de MySQL al listar " + tabla + ": " + e.getMessage(), e);
        }
    }

    private void insertar(Connection conexion, T entidad) throws SQLException {
        String marcadores = String.join(", ", Collections.nCopies(columnas.size(), "?"));
        String sql = "INSERT INTO " + tabla + " (" + String.join(", ", columnas) + ") VALUES (" + marcadores + ")";
        try (PreparedStatement sentencia = conexion.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            vincular(sentencia, entidad);
            sentencia.executeUpdate();
            try (ResultSet claves = sentencia.getGeneratedKeys()) {
                if (!claves.next()) {
                    throw new SQLException("MySQL no devolvió el id generado");
                }
                entidad.asignarId(claves.getInt(1));
            }
        }
    }

    private void actualizar(Connection conexion, T entidad) throws SQLException {
        String asignaciones = String.join(" = ?, ", columnas) + " = ?";
        String sql = "UPDATE " + tabla + " SET " + asignaciones + " WHERE id = ?";
        try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            vincular(sentencia, entidad);
            sentencia.setInt(columnas.size() + 1, entidad.getId());
            if (sentencia.executeUpdate() == 0) {
                throw new SQLException("no existe el registro con id " + entidad.getId());
            }
        }
    }

    private String sqlSelect() {
        return "SELECT id, " + String.join(", ", columnas) + " FROM " + tabla;
    }
}
