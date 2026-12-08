package com.crediya.service;

import com.crediya.model.Pago;
import com.crediya.model.Prestamo;
import com.crediya.repository.Repositorio;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

public class PagoService {

    private final Repositorio<Pago> pagos;
    private final Repositorio<Prestamo> prestamos;
    private final PrestamoService prestamoService;
    private final Clock reloj;

    public PagoService(Repositorio<Pago> pagos, Repositorio<Prestamo> prestamos,
                       PrestamoService prestamoService, Clock reloj) {
        this.pagos = pagos;
        this.prestamos = prestamos;
        this.prestamoService = prestamoService;
        this.reloj = reloj;
    }

    /** Aplica el abono al saldo del préstamo y deja constancia del pago. */
    public Pago registrarAbono(int prestamoId, BigDecimal monto) {
        Prestamo prestamo = prestamoService.buscar(prestamoId);
        prestamo.registrarAbono(monto);
        Pago pago = pagos.guardar(new Pago(prestamoId, LocalDate.now(reloj), monto));
        prestamos.guardar(prestamo);
        return pago;
    }

    public List<Pago> historial(int prestamoId) {
        prestamoService.buscar(prestamoId);
        return pagos.listarTodos().stream()
                .filter(pago -> pago.correspondeAPrestamo(prestamoId))
                .sorted(Comparator.comparing(Pago::getFechaPago).thenComparing(Pago::getId))
                .toList();
    }
}
