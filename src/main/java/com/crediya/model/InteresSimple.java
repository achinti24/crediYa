package com.crediya.model;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Interés simple mensual: total = monto × (1 + tasa/100 × cuotas) y cuota = total / cuotas.
 * Ejemplo: $1.000.000 al 2% mensual en 10 cuotas → total $1.200.000 y cuota $120.000.
 */
public class InteresSimple implements CalculadoraInteres {

    private static final BigDecimal CIEN = BigDecimal.valueOf(100);

    @Override
    public Liquidacion liquidar(CondicionesCredito condiciones) {
        BigDecimal cuotas = BigDecimal.valueOf(condiciones.cuotas());
        BigDecimal interesTotal = condiciones.interesMensual()
                .divide(CIEN)
                .multiply(cuotas);
        BigDecimal montoTotal = Dinero.redondear(condiciones.monto().multiply(BigDecimal.ONE.add(interesTotal)));
        BigDecimal valorCuota = montoTotal.divide(cuotas, Dinero.DECIMALES, RoundingMode.HALF_UP);
        return new Liquidacion(montoTotal, valorCuota);
    }
}
