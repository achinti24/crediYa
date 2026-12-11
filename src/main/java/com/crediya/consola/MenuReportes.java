package com.crediya.consola;

import com.crediya.model.Cliente;
import com.crediya.model.Dinero;
import com.crediya.servicio.ReporteService;

import java.util.Map;

public class MenuReportes extends Menu {

    private final ReporteService reportes;

    public MenuReportes(Consola consola, ReporteService reportes) {
        super("Reportes", consola);
        this.reportes = reportes;
    }

    @Override
    protected void mostrarOpciones() {
        System.out.println("1. Préstamos activos");
        System.out.println("2. Préstamos vencidos");
        System.out.println("3. Clientes morosos");
        System.out.println("4. Resumen de cartera");
        System.out.println("5. Préstamos por empleado");
    }

    @Override
    protected void ejecutar(int opcion) {
        switch (opcion) {
            case 1 -> consola.mostrarLista(reportes.prestamosActivos(), "no hay préstamos activos");
            case 2 -> consola.mostrarLista(reportes.prestamosVencidos(), "no hay préstamos vencidos");
            case 3 -> mostrarMorosos();
            case 4 -> mostrarResumen();
            case 5 -> mostrarPorEmpleado();
            default -> System.out.println("[!] Opción no válida");
        }
    }

    private void mostrarMorosos() {
        Map<Cliente, Double> morosos = reportes.clientesMorosos();
        if (morosos.isEmpty()) {
            System.out.println("  (no hay clientes en mora)");
            return;
        }
        // forEach de un Map recibe la llave y el valor en la lambda
        morosos.forEach((cliente, atrasado) ->
                System.out.println("  " + cliente + " | valor atrasado: " + Dinero.formatear(atrasado)));
    }

    private void mostrarResumen() {
        System.out.println("  Préstamos activos: " + reportes.cantidadActivos());
        System.out.println("  Préstamos pagados: " + reportes.cantidadPagados());
        System.out.println("  Capital prestado (activos): " + Dinero.formatear(reportes.capitalPrestado()));
        System.out.println("  Saldo por cobrar: " + Dinero.formatear(reportes.saldoPorCobrar()));
        System.out.println("  Total recaudado: " + Dinero.formatear(reportes.totalRecaudado()));
    }

    private void mostrarPorEmpleado() {
        Map<String, Long> porEmpleado = reportes.prestamosPorEmpleado();
        if (porEmpleado.isEmpty()) {
            System.out.println("  (no hay préstamos registrados)");
            return;
        }
        porEmpleado.forEach((empleado, cantidad) -> System.out.println("  " + empleado + ": " + cantidad));
    }
}
