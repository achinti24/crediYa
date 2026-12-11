package com.crediya.repositorio.archivo;

import com.crediya.model.EstadoPrestamo;
import com.crediya.model.Prestamo;

import java.time.LocalDate;

// Formato de prestamos.txt (las mismas columnas que la tabla prestamos de MySQL):
// id|cliente_id|empleado_id|monto|interes|cuotas|fecha_inicio|estado|monto_total|valor_cuota|saldo_pendiente
public class ConvertidorPrestamo implements ConvertidorLinea<Prestamo> {

    @Override
    public String encabezado() {
        return "id|cliente_id|empleado_id|monto|interes|cuotas|fecha_inicio|estado|monto_total|valor_cuota|saldo_pendiente";
    }

    @Override
    public String aLinea(Prestamo p) {
        return RepositorioArchivo.unir(p.getId(), p.getClienteId(), p.getEmpleadoId(), p.getMonto(),
                p.getInteresMensual(), p.getCuotas(), p.getFechaInicio(), p.getEstado(),
                p.getMontoTotal(), p.getValorCuota(), p.getSaldoPendiente());
    }

    @Override
    public Prestamo desdeCampos(String[] campos) {
        return Prestamo.builder()
                .id(Integer.parseInt(campos[0]))
                .clienteId(Integer.parseInt(campos[1]))
                .empleadoId(Integer.parseInt(campos[2]))
                .monto(Double.parseDouble(campos[3]))
                .interesMensual(Double.parseDouble(campos[4]))
                .cuotas(Integer.parseInt(campos[5]))
                .fechaInicio(LocalDate.parse(campos[6])) // la fecha está guardada como 2026-12-07
                .estado(EstadoPrestamo.valueOf(campos[7]))
                .montoTotal(Double.parseDouble(campos[8]))
                .valorCuota(Double.parseDouble(campos[9]))
                .saldoPendiente(Double.parseDouble(campos[10]))
                .build();
    }
}
