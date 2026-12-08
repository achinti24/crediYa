package com.crediya.repository.archivo;

import com.crediya.model.Pago;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class FormatoPago implements FormatoLinea<Pago> {

    @Override
    public List<String> columnas() {
        return List.of("id", "prestamo_id", "fecha_pago", "monto");
    }

    @Override
    public List<String> aCampos(Pago pago) {
        return List.of(String.valueOf(pago.getId()), String.valueOf(pago.getPrestamoId()),
                pago.getFechaPago().toString(), pago.getMonto().toPlainString());
    }

    @Override
    public Pago desdeCampos(String[] campos) {
        Pago pago = new Pago(Integer.parseInt(campos[1]), LocalDate.parse(campos[2]), new BigDecimal(campos[3]));
        pago.asignarId(Integer.parseInt(campos[0]));
        return pago;
    }
}
