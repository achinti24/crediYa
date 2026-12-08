package com.crediya.model;

import com.crediya.exception.DatosInvalidosException;

import java.math.BigDecimal;

/**
 * Lo que el cliente solicita: monto, tasa de interés mensual en porcentaje y número de cuotas mensuales.
 */
public record CondicionesCredito(BigDecimal monto, BigDecimal interesMensual, int cuotas) {

    public static final int MAXIMO_CUOTAS = 120;
    private static final BigDecimal INTERES_MAXIMO = new BigDecimal("100");

    public CondicionesCredito {
        Validaciones.positivo(monto, "monto");
        Validaciones.noNegativo(interesMensual, "interés");
        if (interesMensual.compareTo(INTERES_MAXIMO) > 0) {
            throw new DatosInvalidosException("El interés mensual no puede superar el " + INTERES_MAXIMO + "%");
        }
        if (cuotas < 1 || cuotas > MAXIMO_CUOTAS) {
            throw new DatosInvalidosException("Las cuotas deben estar entre 1 y " + MAXIMO_CUOTAS);
        }
        monto = Dinero.redondear(monto);
        interesMensual = Dinero.redondear(interesMensual);
    }
}
