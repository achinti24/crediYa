package com.crediya.repositorio.mysql;

import com.crediya.excepciones.PersistenciaException;
import com.crediya.model.EstadoPrestamo;
import com.crediya.model.Prestamo;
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

// Préstamos en MySQL. A diferencia de empleados y clientes, los préstamos sí se actualizan
// (cada abono cambia el saldo y el estado), por eso aquí hay INSERT y UPDATE.
public class PrestamoMySql implements Repositorio<Prestamo> {

    private static final String COLUMNAS = "id, cliente_id, empleado_id, monto, interes, cuotas, fecha_inicio, "
            + "estado, monto_total, valor_cuota, saldo_pendiente";
    private static final String INSERTAR = "INSERT INTO prestamos (cliente_id, empleado_id, monto, interes, cuotas, "
            + "fecha_inicio, estado, monto_total, valor_cuota, saldo_pendiente) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
    // de un préstamo solo cambian el estado y el saldo
    private static final String ACTUALIZAR = "UPDATE prestamos SET estado = ?, saldo_pendiente = ? WHERE id = ?";
    private static final String BUSCAR_POR_ID = "SELECT " + COLUMNAS + " FROM prestamos WHERE id = ?";
    private static final String LISTAR = "SELECT " + COLUMNAS + " FROM prestamos ORDER BY id";

    @Override
    public Prestamo guardar(Prestamo prestamo) {
        try (Connection conexion = ConexionBD.getInstancia().getConexion()) {
            if (prestamo.getId() == 0) {
                insertar(conexion, prestamo);
            } else {
                actualizar(conexion, prestamo);
            }
            return prestamo;
        } catch (SQLException e) {
            throw new PersistenciaException("Error al guardar el préstamo en MySQL: " + e.getMessage(), e);
        }
    }

    private void insertar(Connection conexion, Prestamo prestamo) throws SQLException {
        try (PreparedStatement sentencia = conexion.prepareStatement(INSERTAR, Statement.RETURN_GENERATED_KEYS)) {
            sentencia.setInt(1, prestamo.getClienteId());
            sentencia.setInt(2, prestamo.getEmpleadoId());
            sentencia.setDouble(3, prestamo.getMonto());
            sentencia.setDouble(4, prestamo.getInteresMensual());
            sentencia.setInt(5, prestamo.getCuotas());
            sentencia.setDate(6, Date.valueOf(prestamo.getFechaInicio())); // LocalDate -> fecha de SQL
            sentencia.setString(7, prestamo.getEstado().name());
            sentencia.setDouble(8, prestamo.getMontoTotal());
            sentencia.setDouble(9, prestamo.getValorCuota());
            sentencia.setDouble(10, prestamo.getSaldoPendiente());
            sentencia.executeUpdate();
            try (ResultSet llaves = sentencia.getGeneratedKeys()) {
                if (llaves.next()) {
                    prestamo.setId(llaves.getInt(1));
                }
            }
        }
    }

    private void actualizar(Connection conexion, Prestamo prestamo) throws SQLException {
        try (PreparedStatement sentencia = conexion.prepareStatement(ACTUALIZAR)) {
            sentencia.setString(1, prestamo.getEstado().name());
            sentencia.setDouble(2, prestamo.getSaldoPendiente());
            sentencia.setInt(3, prestamo.getId());
            sentencia.executeUpdate();
        }
    }

    @Override
    public Optional<Prestamo> buscarPorId(int id) {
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
            throw new PersistenciaException("Error al buscar el préstamo en MySQL: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Prestamo> listar() {
        List<Prestamo> lista = new ArrayList<>();
        try (Connection conexion = ConexionBD.getInstancia().getConexion();
             PreparedStatement sentencia = conexion.prepareStatement(LISTAR);
             ResultSet filas = sentencia.executeQuery()) {
            while (filas.next()) {
                lista.add(leerFila(filas));
            }
            return lista;
        } catch (SQLException e) {
            throw new PersistenciaException("Error al listar los préstamos en MySQL: " + e.getMessage(), e);
        }
    }

    private Prestamo leerFila(ResultSet fila) throws SQLException {
        return Prestamo.builder()
                .id(fila.getInt("id"))
                .clienteId(fila.getInt("cliente_id"))
                .empleadoId(fila.getInt("empleado_id"))
                .monto(fila.getDouble("monto"))
                .interesMensual(fila.getDouble("interes"))
                .cuotas(fila.getInt("cuotas"))
                .fechaInicio(fila.getDate("fecha_inicio").toLocalDate()) // fecha de SQL -> LocalDate
                .estado(EstadoPrestamo.valueOf(fila.getString("estado")))
                .montoTotal(fila.getDouble("monto_total"))
                .valorCuota(fila.getDouble("valor_cuota"))
                .saldoPendiente(fila.getDouble("saldo_pendiente"))
                .build();
    }
}
