package com.crediya.repository.jdbc;

import com.crediya.model.CondicionesCredito;
import com.crediya.model.EstadoPrestamo;
import com.crediya.model.Liquidacion;
import com.crediya.model.Prestamo;

import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class PrestamoJdbc extends RepositorioJdbc<Prestamo> {

    public PrestamoJdbc(FabricaConexiones conexiones) {
        super(conexiones, "prestamos", List.of("cliente_id", "empleado_id", "monto", "interes", "cuotas",
                "fecha_inicio", "estado", "monto_total", "valor_cuota", "saldo_pendiente"));
    }

    @Override
    protected void vincular(PreparedStatement sentencia, Prestamo prestamo) throws SQLException {
        CondicionesCredito condiciones = prestamo.getCondiciones();
        sentencia.setInt(1, prestamo.getClienteId());
        sentencia.setInt(2, prestamo.getEmpleadoId());
        sentencia.setBigDecimal(3, condiciones.monto());
        sentencia.setBigDecimal(4, condiciones.interesMensual());
        sentencia.setInt(5, condiciones.cuotas());
        sentencia.setDate(6, Date.valueOf(prestamo.getFechaInicio()));
        sentencia.setString(7, prestamo.getEstado().name());
        sentencia.setBigDecimal(8, prestamo.getMontoTotal());
        sentencia.setBigDecimal(9, prestamo.getValorCuota());
        sentencia.setBigDecimal(10, prestamo.getSaldoPendiente());
    }

    @Override
    protected Prestamo mapear(ResultSet fila) throws SQLException {
        CondicionesCredito condiciones = new CondicionesCredito(fila.getBigDecimal("monto"),
                fila.getBigDecimal("interes"), fila.getInt("cuotas"));
        return Prestamo.builder()
                .id(fila.getInt("id"))
                .clienteId(fila.getInt("cliente_id"))
                .empleadoId(fila.getInt("empleado_id"))
                .condiciones(condiciones)
                .fechaInicio(fila.getDate("fecha_inicio").toLocalDate())
                .estado(EstadoPrestamo.valueOf(fila.getString("estado")))
                .liquidacion(new Liquidacion(fila.getBigDecimal("monto_total"), fila.getBigDecimal("valor_cuota")))
                .saldoPendiente(fila.getBigDecimal("saldo_pendiente"))
                .build();
    }
}
