package com.crediya.model;

// Interés simple mensual:
//   total = monto * (1 + interes/100 * cuotas)
// Ejemplo: 1.000.000 al 2% en 10 cuotas -> 1.000.000 * (1 + 0.02 * 10) = 1.200.000
public class InteresSimple implements CalculadoraInteres {

    @Override
    public double calcularTotal(double monto, double interesMensual, int cuotas) {
        double interesTotal = interesMensual / 100 * cuotas;
        return Dinero.redondear(monto * (1 + interesTotal));
    }
}
