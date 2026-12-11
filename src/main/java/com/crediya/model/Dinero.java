package com.crediya.model;

// Pequeña clase de ayuda para la plata.
// Como uso double, redondeo a 2 decimales en cada operación para que no salgan
// cosas raras como 119999.99999998
public class Dinero {

    private Dinero() {
    }

    public static double redondear(double valor) {
        return Math.round(valor * 100) / 100.0;
    }

    // %,.2f pone separador de miles y 2 decimales, ej: $1.200.000,00
    public static String formatear(double valor) {
        return String.format("$%,.2f", valor);
    }
}
