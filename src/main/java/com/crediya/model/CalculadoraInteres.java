package com.crediya.model;

/** Estrategia para liquidar un crédito; permite cambiar el tipo de interés sin tocar los servicios. */
@FunctionalInterface
public interface CalculadoraInteres {

    Liquidacion liquidar(CondicionesCredito condiciones);
}
