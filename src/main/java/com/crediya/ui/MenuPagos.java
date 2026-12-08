package com.crediya.ui;

import com.crediya.model.Dinero;
import com.crediya.model.Pago;
import com.crediya.model.Prestamo;
import com.crediya.service.PagoService;
import com.crediya.service.PrestamoService;

import java.util.List;

public class MenuPagos extends Menu {

    private final PagoService pagos;
    private final PrestamoService prestamos;

    public MenuPagos(Consola consola, PagoService pagos, PrestamoService prestamos) {
        super("Pagos", consola);
        this.pagos = pagos;
        this.prestamos = prestamos;
    }

    @Override
    protected List<OpcionMenu> opciones() {
        return List.of(
                new OpcionMenu("Registrar abono", this::registrarAbono),
                new OpcionMenu("Histórico de pagos de un préstamo", this::historial));
    }

    private void registrarAbono() {
        Prestamo prestamo = prestamos.buscar(consola.leerEntero("Id del préstamo"));
        consola.mostrar("  Saldo pendiente: " + Dinero.formatear(prestamo.getSaldoPendiente())
                + " | cuota: " + Dinero.formatear(prestamo.getValorCuota()));
        Pago pago = pagos.registrarAbono(prestamo.getId(), consola.leerDecimal("Monto del abono"));
        Prestamo actualizado = prestamos.buscar(prestamo.getId());
        consola.exito("Abono registrado: " + pago);
        consola.mostrar("  Nuevo saldo: " + Dinero.formatear(actualizado.getSaldoPendiente())
                + " | estado: " + actualizado.getEstado());
    }

    private void historial() {
        Prestamo prestamo = prestamos.buscar(consola.leerEntero("Id del préstamo"));
        consola.listar(pagos.historial(prestamo.getId()), "el préstamo no tiene pagos");
        consola.mostrar("  Total abonado: " + Dinero.formatear(prestamo.totalAbonado())
                + " | saldo pendiente: " + Dinero.formatear(prestamo.getSaldoPendiente()));
    }
}
