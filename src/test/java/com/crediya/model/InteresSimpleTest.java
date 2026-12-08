package com.crediya.model;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

class InteresSimpleTest {

    private final InteresSimple calculadora = new InteresSimple();

    @Test
    void aplicaLaTasaMensualPorCadaCuota() {
        Liquidacion liquidacion = calculadora.liquidar(condiciones("1000000", "2", 10));

        assertEquals(new BigDecimal("1200000.00"), liquidacion.montoTotal());
        assertEquals(new BigDecimal("120000.00"), liquidacion.valorCuota());
    }

    @Test
    void sinInteresElTotalEsElMonto() {
        Liquidacion liquidacion = calculadora.liquidar(condiciones("500000", "0", 5));

        assertEquals(new BigDecimal("500000.00"), liquidacion.montoTotal());
        assertEquals(new BigDecimal("100000.00"), liquidacion.valorCuota());
    }

    @Test
    void redondeaLaCuotaADosDecimales() {
        Liquidacion liquidacion = calculadora.liquidar(condiciones("100000", "0", 3));

        assertEquals(new BigDecimal("33333.33"), liquidacion.valorCuota());
    }

    @Test
    void admiteTasasConDecimales() {
        Liquidacion liquidacion = calculadora.liquidar(condiciones("2000000", "1.5", 12));

        assertEquals(new BigDecimal("2360000.00"), liquidacion.montoTotal());
        assertEquals(new BigDecimal("196666.67"), liquidacion.valorCuota());
    }

    private static CondicionesCredito condiciones(String monto, String interes, int cuotas) {
        return new CondicionesCredito(new BigDecimal(monto), new BigDecimal(interes), cuotas);
    }
}
