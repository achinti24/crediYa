package com.crediya.repository.archivo;

import com.crediya.model.CondicionesCredito;
import com.crediya.model.EstadoPrestamo;
import com.crediya.model.Liquidacion;
import com.crediya.model.Prestamo;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class FormatoPrestamo implements FormatoLinea<Prestamo> {

    @Override
    public List<String> columnas() {
        return List.of("id", "cliente_id", "empleado_id", "monto", "interes", "cuotas", "fecha_inicio",
                "estado", "monto_total", "valor_cuota", "saldo_pendiente");
    }

    @Override
    public List<String> aCampos(Prestamo prestamo) {
        CondicionesCredito condiciones = prestamo.getCondiciones();
        return List.of(String.valueOf(prestamo.getId()), String.valueOf(prestamo.getClienteId()),
                String.valueOf(prestamo.getEmpleadoId()), condiciones.monto().toPlainString(),
                condiciones.interesMensual().toPlainString(), String.valueOf(condiciones.cuotas()),
                prestamo.getFechaInicio().toString(), prestamo.getEstado().name(),
                prestamo.getMontoTotal().toPlainString(), prestamo.getValorCuota().toPlainString(),
                prestamo.getSaldoPendiente().toPlainString());
    }

    @Override
    public Prestamo desdeCampos(String[] campos) {
        CondicionesCredito condiciones = new CondicionesCredito(
                new BigDecimal(campos[3]), new BigDecimal(campos[4]), Integer.parseInt(campos[5]));
        return Prestamo.builder()
                .id(Integer.parseInt(campos[0]))
                .clienteId(Integer.parseInt(campos[1]))
                .empleadoId(Integer.parseInt(campos[2]))
                .condiciones(condiciones)
                .fechaInicio(LocalDate.parse(campos[6]))
                .estado(EstadoPrestamo.valueOf(campos[7]))
                .liquidacion(new Liquidacion(new BigDecimal(campos[8]), new BigDecimal(campos[9])))
                .saldoPendiente(new BigDecimal(campos[10]))
                .build();
    }
}
