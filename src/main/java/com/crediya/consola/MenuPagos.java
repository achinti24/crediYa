package com.crediya.consola;

import com.crediya.model.Dinero;
import com.crediya.model.Pago;
import com.crediya.model.Prestamo;
import com.crediya.servicio.PagoService;
import com.crediya.servicio.PrestamoService;

public class MenuPagos extends Menu {

    private final PagoService pagos;
    private final PrestamoService prestamos;

    public MenuPagos(Consola consola, PagoService pagos, PrestamoService prestamos) {
        super("Pagos", consola);
        this.pagos = pagos;
        this.prestamos = prestamos;
    }

    @Override
    protected void mostrarOpciones() {
        System.out.println("1. Registrar abono");
        System.out.println("2. Histórico de pagos de un préstamo");
    }

    @Override
    protected void ejecutar(int opcion) {
        switch (opcion) {
            case 1 -> registrarAbono();
            case 2 -> historial();
            default -> System.out.println("[!] Opción no válida");
        }
    }

    private void registrarAbono() {
        Prestamo prestamo = prestamos.buscar(consola.leerEntero("Id del préstamo"));
        // muestro cuánto debe antes de pedir el abono
        System.out.println("  Saldo pendiente: " + Dinero.formatear(prestamo.getSaldoPendiente())
                + " | cuota: " + Dinero.formatear(prestamo.getValorCuota()));
        Pago pago = pagos.registrarAbono(prestamo.getId(), consola.leerDecimal("Monto del abono"));
        // vuelvo a buscar el préstamo para mostrar el saldo ya actualizado
        Prestamo actualizado = prestamos.buscar(prestamo.getId());
        System.out.println("[OK] Abono registrado: " + pago);
        System.out.println("  Nuevo saldo: " + Dinero.formatear(actualizado.getSaldoPendiente())
                + " | estado: " + actualizado.getEstado());
    }

    private void historial() {
        Prestamo prestamo = prestamos.buscar(consola.leerEntero("Id del préstamo"));
        consola.mostrarLista(pagos.historial(prestamo.getId()), "el préstamo no tiene pagos");
        System.out.println("  Total abonado: " + Dinero.formatear(prestamo.totalAbonado())
                + " | saldo pendiente: " + Dinero.formatear(prestamo.getSaldoPendiente()));
    }
}
