package com.crediya.model;

import java.math.BigDecimal;

/** Resultado de aplicar el interés: lo que el cliente pagará en total y en cada cuota. */
public record Liquidacion(BigDecimal montoTotal, BigDecimal valorCuota) {
}
