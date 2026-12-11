package com.crediya.model;

import java.time.LocalDate;

// Un pago es un abono que hace el cliente a un préstamo
public class Pago implements Identificable {

    private int id;
    private final int prestamoId;
    private final LocalDate fechaPago;
    private final double monto;

    public Pago(int prestamoId, LocalDate fechaPago, double monto) {
        this.prestamoId = prestamoId;
        this.fechaPago = fechaPago;
        this.monto = Dinero.redondear(Validador.positivo(monto, "monto del pago"));
    }

    @Override
    public int getId() {
        return id;
    }

    @Override
    public void setId(int id) {
        this.id = id;
    }

    public int getPrestamoId() {
        return prestamoId;
    }

    public LocalDate getFechaPago() {
        return fechaPago;
    }

    public double getMonto() {
        return monto;
    }

    @Override
    public String toString() {
        return String.format("#%d préstamo #%d | %s | %s", id, prestamoId, fechaPago, Dinero.formatear(monto));
    }
}
