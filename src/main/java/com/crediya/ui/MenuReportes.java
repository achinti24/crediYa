package com.crediya.ui;

import com.crediya.model.Dinero;
import com.crediya.service.ClienteMoroso;
import com.crediya.service.ReporteService;
import com.crediya.service.ResumenCartera;

import java.util.List;

public class MenuReportes extends Menu {

    private final ReporteService reportes;

    public MenuReportes(Consola consola, ReporteService reportes) {
        super("Reportes", consola);
        this.reportes = reportes;
    }

    @Override
    protected List<OpcionMenu> opciones() {
        return List.of(
                new OpcionMenu("Préstamos activos", this::activos),
                new OpcionMenu("Préstamos vencidos", this::vencidos),
                new OpcionMenu("Clientes morosos", this::morosos),
                new OpcionMenu("Resumen de cartera", this::resumen),
                new OpcionMenu("Préstamos por empleado", this::porEmpleado));
    }

    private void activos() {
        consola.listar(reportes.prestamosActivos(), "no hay préstamos activos");
    }

    private void vencidos() {
        consola.listar(reportes.prestamosVencidos(), "no hay préstamos vencidos");
    }

    private void morosos() {
        List<String> filas = reportes.clientesMorosos().stream()
                .map(MenuReportes::describir)
                .toList();
        consola.listar(filas, "no hay clientes en mora");
    }

    private void resumen() {
        ResumenCartera resumen = reportes.resumenCartera();
        consola.mostrar("  Préstamos activos:  " + resumen.prestamosActivos());
        consola.mostrar("  Préstamos pagados:  " + resumen.prestamosPagados());
        consola.mostrar("  Capital prestado (activos): " + Dinero.formatear(resumen.capitalPrestado()));
        consola.mostrar("  Saldo por cobrar:   " + Dinero.formatear(resumen.saldoPorCobrar()));
        consola.mostrar("  Total recaudado:    " + Dinero.formatear(resumen.totalRecaudado()));
    }

    private void porEmpleado() {
        List<String> filas = reportes.prestamosPorEmpleado().entrySet().stream()
                .map(entrada -> entrada.getKey() + ": " + entrada.getValue())
                .toList();
        consola.listar(filas, "no hay préstamos registrados");
    }

    private static String describir(ClienteMoroso moroso) {
        return moroso.cliente().describir() + " | préstamos en mora: " + moroso.prestamosEnMora()
                + " | valor atrasado: " + Dinero.formatear(moroso.valorAtrasado());
    }
}
