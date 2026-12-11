package com.crediya.consola;

import com.crediya.model.Dinero;
import com.crediya.model.EstadoPrestamo;
import com.crediya.model.Prestamo;
import com.crediya.servicio.PrestamoService;

public class MenuPrestamos extends Menu {

    private final PrestamoService prestamos;

    public MenuPrestamos(Consola consola, PrestamoService prestamos) {
        super("Préstamos", consola);
        this.prestamos = prestamos;
    }

    @Override
    protected void mostrarOpciones() {
        System.out.println("1. Simular préstamo");
        System.out.println("2. Crear préstamo");
        System.out.println("3. Listar préstamos");
        System.out.println("4. Consultar préstamo por id");
        System.out.println("5. Cambiar estado (pendiente / pagado)");
    }

    @Override
    protected void ejecutar(int opcion) {
        switch (opcion) {
            case 1 -> simular();
            case 2 -> crear();
            case 3 -> consola.mostrarLista(prestamos.listar(), "no hay préstamos registrados");
            case 4 -> System.out.println(prestamos.buscar(consola.leerEntero("Id del préstamo")));
            case 5 -> cambiarEstado();
            default -> System.out.println("[!] Opción no válida");
        }
    }

    // Simular sirve para mostrarle al cliente cuánto pagaría, sin guardar nada
    private void simular() {
        Prestamo prestamo = leerCondiciones(Prestamo.builder()).build();
        mostrarValores(prestamos.simular(prestamo));
    }

    private void crear() {
        Prestamo.Builder builder = Prestamo.builder()
                .clienteId(consola.leerEntero("Id del cliente"))
                .empleadoId(consola.leerEntero("Id del empleado que lo otorga"));
        Prestamo prestamo = leerCondiciones(builder).build();
        // antes de crearlo le muestro los valores y pido confirmación
        mostrarValores(prestamos.simular(prestamo));
        if (!consola.confirmar("¿Crear el préstamo con estas condiciones?")) {
            System.out.println("Préstamo cancelado.");
            return;
        }
        System.out.println("[OK] Préstamo creado: " + prestamos.crear(prestamo));
    }

    private void cambiarEstado() {
        Prestamo prestamo = prestamos.buscar(consola.leerEntero("Id del préstamo"));
        System.out.println(prestamo);
        EstadoPrestamo nuevoEstado = consola.elegir("Nuevo estado", EstadoPrestamo.values());
        // si lo van a marcar PAGADO pero todavía debe plata, pido confirmación
        boolean todaviaDebe = prestamo.getSaldoPendiente() > 0;
        if (nuevoEstado == EstadoPrestamo.PAGADO && todaviaDebe) {
            String pregunta = "Aún debe " + Dinero.formatear(prestamo.getSaldoPendiente())
                    + ". ¿Cerrarlo de todas formas (condonar el saldo)?";
            if (!consola.confirmar(pregunta)) {
                System.out.println("No se hizo ningún cambio.");
                return;
            }
        }
        System.out.println("[OK] Estado actualizado: " + prestamos.cambiarEstado(prestamo.getId(), nuevoEstado));
    }

    // Los mismos tres datos se piden al simular y al crear, por eso los leo en un solo método
    private Prestamo.Builder leerCondiciones(Prestamo.Builder builder) {
        return builder
                .monto(consola.leerDecimal("Monto a prestar"))
                .interesMensual(consola.leerDecimal("Interés mensual (%)"))
                .cuotas(consola.leerEntero("Número de cuotas mensuales"));
    }

    private void mostrarValores(Prestamo prestamo) {
        System.out.println("  Total a pagar: " + Dinero.formatear(prestamo.getMontoTotal()));
        System.out.println("  Cuota mensual: " + Dinero.formatear(prestamo.getValorCuota()));
    }
}
