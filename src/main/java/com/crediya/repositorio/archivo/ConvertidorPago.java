package com.crediya.repositorio.archivo;

import com.crediya.model.Pago;

import java.time.LocalDate;

// Formato de pagos.txt:  id|prestamo_id|fecha_pago|monto
public class ConvertidorPago implements ConvertidorLinea<Pago> {

    @Override
    public String encabezado() {
        return "id|prestamo_id|fecha_pago|monto";
    }

    @Override
    public String aLinea(Pago pago) {
        return RepositorioArchivo.unir(pago.getId(), pago.getPrestamoId(), pago.getFechaPago(), pago.getMonto());
    }

    @Override
    public Pago desdeCampos(String[] campos) {
        Pago pago = new Pago(Integer.parseInt(campos[1]), LocalDate.parse(campos[2]), Double.parseDouble(campos[3]));
        pago.setId(Integer.parseInt(campos[0]));
        return pago;
    }
}
