package com.crediya.model;

import com.crediya.exception.DatosInvalidosException;
import com.crediya.exception.OperacionNoPermitidaException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PrestamoTest {

    private static final LocalDate INICIO = LocalDate.of(2026, 1, 15);

    /** $1.000.000 al 2% en 10 cuotas: total $1.200.000, cuota $120.000. */
    private static Prestamo prestamoDeUnMillon() {
        CondicionesCredito condiciones = new CondicionesCredito(new BigDecimal("1000000"), new BigDecimal("2"), 10);
        return Prestamo.builder()
                .clienteId(1)
                .empleadoId(1)
                .condiciones(condiciones)
                .liquidacion(new InteresSimple().liquidar(condiciones))
                .fechaInicio(INICIO)
                .build();
    }

    @Test
    void unPrestamoNuevoDebeElTotalYEstaPendiente() {
        Prestamo prestamo = prestamoDeUnMillon();

        assertEquals(new BigDecimal("1200000.00"), prestamo.getSaldoPendiente());
        assertEquals(EstadoPrestamo.PENDIENTE, prestamo.getEstado());
    }

    @Test
    void unAbonoReduceElSaldo() {
        Prestamo prestamo = prestamoDeUnMillon();

        prestamo.registrarAbono(new BigDecimal("120000"));

        assertEquals(new BigDecimal("1080000.00"), prestamo.getSaldoPendiente());
        assertEquals(new BigDecimal("120000.00"), prestamo.totalAbonado());
    }

    @Test
    void pagarElSaldoCompletoMarcaElPrestamoComoPagado() {
        Prestamo prestamo = prestamoDeUnMillon();

        prestamo.registrarAbono(new BigDecimal("1200000"));

        assertEquals(EstadoPrestamo.PAGADO, prestamo.getEstado());
        assertFalse(prestamo.estaActivo());
    }

    @Test
    void rechazaAbonosMayoresAlSaldo() {
        Prestamo prestamo = prestamoDeUnMillon();

        assertThrows(DatosInvalidosException.class, () -> prestamo.registrarAbono(new BigDecimal("1200000.01")));
    }

    @Test
    void rechazaAbonosEnPrestamosPagados() {
        Prestamo prestamo = prestamoDeUnMillon();
        prestamo.cambiarEstado(EstadoPrestamo.PAGADO);

        assertThrows(OperacionNoPermitidaException.class, () -> prestamo.registrarAbono(BigDecimal.TEN));
    }

    @Test
    void noSePuedeReabrirUnPrestamoSinSaldo() {
        Prestamo prestamo = prestamoDeUnMillon();
        prestamo.registrarAbono(new BigDecimal("1200000"));

        assertThrows(OperacionNoPermitidaException.class, () -> prestamo.cambiarEstado(EstadoPrestamo.PENDIENTE));
    }

    @Test
    void estaVencidoSoloDespuesDeLaUltimaCuota() {
        Prestamo prestamo = prestamoDeUnMillon();

        assertFalse(prestamo.estaVencido(INICIO.plusMonths(10)));
        assertTrue(prestamo.estaVencido(INICIO.plusMonths(10).plusDays(1)));
    }

    @Test
    void estaEnMoraSiLoAbonadoNoCubreLasCuotasExigibles() {
        Prestamo prestamo = prestamoDeUnMillon();
        prestamo.registrarAbono(new BigDecimal("120000"));

        assertTrue(prestamo.estaEnMora(INICIO.plusMonths(2)));
    }

    @Test
    void noEstaEnMoraSiVaAlDia() {
        Prestamo prestamo = prestamoDeUnMillon();
        prestamo.registrarAbono(new BigDecimal("240000"));

        assertFalse(prestamo.estaEnMora(INICIO.plusMonths(2)));
    }

    @Test
    void lasCuotasExigiblesNoSuperanElPlazo() {
        assertEquals(10, prestamoDeUnMillon().cuotasExigibles(INICIO.plusYears(5)));
    }
}
