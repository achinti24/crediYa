package com.crediya.service;

import com.crediya.model.Cliente;

import java.math.BigDecimal;

/** Cliente con al menos un préstamo atrasado y el valor de las cuotas que ya debió pagar y no pagó. */
public record ClienteMoroso(Cliente cliente, long prestamosEnMora, BigDecimal valorAtrasado) {
}
