package com.crediya.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.NumberFormat;
import java.util.Locale;

/** Redondeo y formato de valores monetarios en pesos colombianos. */
public final class Dinero {

    public static final int DECIMALES = 2;
    private static final Locale COLOMBIA = Locale.forLanguageTag("es-CO");

    private Dinero() {
    }

    public static BigDecimal redondear(BigDecimal valor) {
        return valor.setScale(DECIMALES, RoundingMode.HALF_UP);
    }

    public static String formatear(BigDecimal valor) {
        NumberFormat formato = NumberFormat.getNumberInstance(COLOMBIA);
        formato.setMinimumFractionDigits(DECIMALES);
        formato.setMaximumFractionDigits(DECIMALES);
        return "$" + formato.format(valor);
    }
}
