package com.crediya.servicio;

import com.crediya.model.Pago;
import com.crediya.model.Prestamo;
import com.crediya.repositorio.Repositorio;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

public class PagoService {

    private final Repositorio<Pago> pagos;
    private final Repositorio<Prestamo> prestamos;
    private final PrestamoService prestamoService;

    public PagoService(Repositorio<Pago> pagos, Repositorio<Prestamo> prestamos, PrestamoService prestamoService) {
        this.pagos = pagos;
        this.prestamos = prestamos;
        this.prestamoService = prestamoService;
    }

    public Pago registrarAbono(int prestamoId, double monto) {
        Prestamo prestamo = prestamoService.buscar(prestamoId);
        // registrarAbono valida que el monto no supere el saldo; si falla, no se guarda nada
        prestamo.registrarAbono(monto);
        Pago pago = pagos.guardar(new Pago(prestamoId, LocalDate.now(), monto));
        prestamos.guardar(prestamo); // guardo el préstamo con el saldo nuevo
        return pago;
    }

    // Histórico de pagos de un préstamo, del más viejo al más nuevo
    public List<Pago> historial(int prestamoId) {
        prestamoService.buscar(prestamoId);
        return pagos.listar().stream()
                .filter(pago -> pago.getPrestamoId() == prestamoId)
                .sorted(Comparator.comparing(Pago::getFechaPago).thenComparing(Pago::getId))
                .toList();
    }
}
