package com.crediya.service;

import java.math.BigDecimal;

public record ResumenCartera(long prestamosActivos, long prestamosPagados, BigDecimal capitalPrestado,
                             BigDecimal saldoPorCobrar, BigDecimal totalRecaudado) {
}
