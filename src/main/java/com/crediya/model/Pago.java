package com.crediya.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

public class Pago extends EntidadIdentificable {

    private final int prestamoId;
    private final LocalDate fechaPago;
    private final BigDecimal monto;

    public Pago(int prestamoId, LocalDate fechaPago, BigDecimal monto) {
        this.prestamoId = prestamoId;
        this.fechaPago = Objects.requireNonNull(fechaPago, "fechaPago");
        this.monto = Dinero.redondear(Validaciones.positivo(monto, "monto del pago"));
    }

    public int getPrestamoId() {
        return prestamoId;
    }

    public LocalDate getFechaPago() {
        return fechaPago;
    }

    public BigDecimal getMonto() {
        return monto;
    }

    public boolean correspondeAPrestamo(int idPrestamo) {
        return prestamoId == idPrestamo;
    }

    @Override
    public String toString() {
        return String.format("#%d préstamo #%d | %s | %s", getId(), prestamoId, fechaPago, Dinero.formatear(monto));
    }
}
