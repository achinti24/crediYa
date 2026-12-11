package com.crediya.repositorio.mysql;

import com.crediya.excepciones.PersistenciaException;
import com.crediya.model.Pago;
import com.crediya.repositorio.Repositorio;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

// Pagos en MySQL. Un pago nunca se modifica, solo se inserta.
public class PagoMySql implements Repositorio<Pago> {

    private static final String INSERTAR = "INSERT INTO pagos (prestamo_id, fecha_pago, monto) VALUES (?, ?, ?)";
    private static final String BUSCAR_POR_ID = "SELECT id, prestamo_id, fecha_pago, monto FROM pagos WHERE id = ?";
    private static final String LISTAR = "SELECT id, prestamo_id, fecha_pago, monto FROM pagos ORDER BY id";

    @Override
    public Pago guardar(Pago pago) {
        try (Connection conexion = ConexionBD.getInstancia().getConexion();
             PreparedStatement sentencia = conexion.prepareStatement(INSERTAR, Statement.RETURN_GENERATED_KEYS)) {
            sentencia.setInt(1, pago.getPrestamoId());
            sentencia.setDate(2, Date.valueOf(pago.getFechaPago()));
            sentencia.setDouble(3, pago.getMonto());
            sentencia.executeUpdate();
            try (ResultSet llaves = sentencia.getGeneratedKeys()) {
                if (llaves.next()) {
                    pago.setId(llaves.getInt(1));
                }
            }
            return pago;
        } catch (SQLException e) {
            throw new PersistenciaException("Error al guardar el pago en MySQL: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Pago> buscarPorId(int id) {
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
            throw new PersistenciaException("Error al buscar el pago en MySQL: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Pago> listar() {
        List<Pago> lista = new ArrayList<>();
        try (Connection conexion = ConexionBD.getInstancia().getConexion();
             PreparedStatement sentencia = conexion.prepareStatement(LISTAR);
             ResultSet filas = sentencia.executeQuery()) {
            while (filas.next()) {
                lista.add(leerFila(filas));
            }
            return lista;
        } catch (SQLException e) {
            throw new PersistenciaException("Error al listar los pagos en MySQL: " + e.getMessage(), e);
        }
    }

    private Pago leerFila(ResultSet fila) throws SQLException {
        Pago pago = new Pago(fila.getInt("prestamo_id"), fila.getDate("fecha_pago").toLocalDate(),
                fila.getDouble("monto"));
        pago.setId(fila.getInt("id"));
        return pago;
    }
}
