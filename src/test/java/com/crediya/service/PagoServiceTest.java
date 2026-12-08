package com.crediya.service;

import com.crediya.exception.RecursoNoEncontradoException;
import com.crediya.model.EstadoPrestamo;
import com.crediya.model.Pago;
import com.crediya.model.Prestamo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PagoServiceTest {

    @TempDir
    Path directorio;

    private EscenarioCartera escenario;
    private Prestamo prestamo;

    @BeforeEach
    void prepararPrestamo() {
        escenario = new EscenarioCartera(directorio, EscenarioCartera.HOY, EscenarioCartera.HOY);
        prestamo = escenario.otorgarUnMillon(escenario.registrarCliente("Ana", "1"), escenario.registrarEmpleado());
    }

    @Test
    void elAbonoActualizaElSaldoPersistido() {
        escenario.pagos.registrarAbono(prestamo.getId(), new BigDecimal("120000"));

        assertEquals(new BigDecimal("1080000.00"), escenario.prestamos.buscar(prestamo.getId()).getSaldoPendiente());
    }

    @Test
    void elUltimoAbonoDejaElPrestamoPagado() {
        escenario.pagos.registrarAbono(prestamo.getId(), new BigDecimal("1200000"));

        assertEquals(EstadoPrestamo.PAGADO, escenario.prestamos.buscar(prestamo.getId()).getEstado());
    }

    @Test
    void elHistorialMuestraLosPagosDelPrestamoEnOrden() {
        escenario.pagos.registrarAbono(prestamo.getId(), new BigDecimal("100000"));
        escenario.pagos.registrarAbono(prestamo.getId(), new BigDecimal("50000"));

        List<Pago> historial = escenario.pagos.historial(prestamo.getId());

        assertEquals(List.of(new BigDecimal("100000.00"), new BigDecimal("50000.00")),
                historial.stream().map(Pago::getMonto).toList());
    }

    @Test
    void rechazaAbonosAPrestamosInexistentes() {
        assertThrows(RecursoNoEncontradoException.class,
                () -> escenario.pagos.registrarAbono(999, BigDecimal.TEN));
    }
}
