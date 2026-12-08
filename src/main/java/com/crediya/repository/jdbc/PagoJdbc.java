package com.crediya.repository.jdbc;

import com.crediya.model.Pago;

import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class PagoJdbc extends RepositorioJdbc<Pago> {

    public PagoJdbc(FabricaConexiones conexiones) {
        super(conexiones, "pagos", List.of("prestamo_id", "fecha_pago", "monto"));
    }

    @Override
    protected void vincular(PreparedStatement sentencia, Pago pago) throws SQLException {
        sentencia.setInt(1, pago.getPrestamoId());
        sentencia.setDate(2, Date.valueOf(pago.getFechaPago()));
        sentencia.setBigDecimal(3, pago.getMonto());
    }

    @Override
    protected Pago mapear(ResultSet fila) throws SQLException {
        Pago pago = new Pago(fila.getInt("prestamo_id"), fila.getDate("fecha_pago").toLocalDate(),
                fila.getBigDecimal("monto"));
        pago.asignarId(fila.getInt("id"));
        return pago;
    }
}
