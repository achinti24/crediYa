package com.crediya.model;

// Patrón Strategy (patrones de comportamiento):
// el préstamo no sabe CÓMO se calcula el interés, solo le pide el total a una calculadora.
// Si mañana CrediYa quiere interés compuesto, creo otra clase que implemente esta interfaz
// y no tengo que tocar Prestamo ni el servicio (principio abierto/cerrado de SOLID).
// Tiene un solo método, así que también se podría usar con una lambda.
@FunctionalInterface
public interface CalculadoraInteres {

    double calcularTotal(double monto, double interesMensual, int cuotas);
}
