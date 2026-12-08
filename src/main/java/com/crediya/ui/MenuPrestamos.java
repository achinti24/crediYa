package com.crediya.ui;

import com.crediya.model.CondicionesCredito;
import com.crediya.model.Dinero;
import com.crediya.model.EstadoPrestamo;
import com.crediya.model.Liquidacion;
import com.crediya.model.Prestamo;
import com.crediya.service.PrestamoService;
import com.crediya.service.SolicitudPrestamo;

import java.util.List;

public class MenuPrestamos extends Menu {

    private final PrestamoService prestamos;

    public MenuPrestamos(Consola consola, PrestamoService prestamos) {
        super("Préstamos", consola);
        this.prestamos = prestamos;
    }

    @Override
    protected List<OpcionMenu> opciones() {
        return List.of(
                new OpcionMenu("Simular préstamo", this::simular),
                new OpcionMenu("Crear préstamo", this::crear),
                new OpcionMenu("Listar préstamos", this::listar),
                new OpcionMenu("Consultar préstamo por id", this::consultar),
                new OpcionMenu("Cambiar estado (pendiente / pagado)", this::cambiarEstado));
    }

    private void simular() {
        mostrarLiquidacion(prestamos.simular(leerCondiciones()));
    }

    private void crear() {
        int clienteId = consola.leerEntero("Id del cliente");
        int empleadoId = consola.leerEntero("Id del empleado que lo otorga");
        CondicionesCredito condiciones = leerCondiciones();
        mostrarLiquidacion(prestamos.simular(condiciones));
        if (!consola.confirmar("¿Crear el préstamo con estas condiciones?")) {
            consola.mostrar("Préstamo cancelado.");
            return;
        }
        Prestamo prestamo = prestamos.otorgar(new SolicitudPrestamo(clienteId, empleadoId, condiciones));
        consola.exito("Préstamo creado: " + prestamo.describir());
    }

    private void listar() {
        consola.listar(prestamos.listar(), "no hay préstamos registrados");
    }

    private void consultar() {
        consola.mostrar(prestamos.buscar(consola.leerEntero("Id del préstamo")).describir());
    }

    private void cambiarEstado() {
        Prestamo prestamo = prestamos.buscar(consola.leerEntero("Id del préstamo"));
        consola.mostrar(prestamo.describir());
        EstadoPrestamo nuevoEstado = consola.elegir("Nuevo estado", EstadoPrestamo.class);
        boolean condonaSaldo = nuevoEstado == EstadoPrestamo.PAGADO && prestamo.getSaldoPendiente().signum() > 0;
        if (condonaSaldo && !consola.confirmar("Aún debe " + Dinero.formatear(prestamo.getSaldoPendiente())
                + ". ¿Cerrarlo de todos modos (condonar el saldo)?")) {
            consola.mostrar("Sin cambios.");
            return;
        }
        consola.exito("Estado actualizado: " + prestamos.cambiarEstado(prestamo.getId(), nuevoEstado).describir());
    }

    private CondicionesCredito leerCondiciones() {
        return new CondicionesCredito(
                consola.leerDecimal("Monto a prestar"),
                consola.leerDecimal("Interés mensual (%)"),
                consola.leerEntero("Número de cuotas mensuales"));
    }

    private void mostrarLiquidacion(Liquidacion liquidacion) {
        consola.mostrar("  Total a pagar: " + Dinero.formatear(liquidacion.montoTotal()));
        consola.mostrar("  Cuota mensual: " + Dinero.formatear(liquidacion.valorCuota()));
    }
}
