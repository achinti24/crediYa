package com.crediya.service;

import com.crediya.model.Cliente;
import com.crediya.model.Empleado;
import com.crediya.model.Prestamo;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ReporteServiceTest {

    private static final LocalDate OTORGAMIENTO = LocalDate.of(2026, 1, 1);

    @TempDir
    Path directorio;

    @Test
    void losPrestamosPagadosNoSonActivos() {
        EscenarioCartera escenario = escenario(OTORGAMIENTO);
        Empleado empleado = escenario.registrarEmpleado();
        Prestamo pagado = escenario.otorgarUnMillon(escenario.registrarCliente("Ana", "1"), empleado);
        escenario.otorgarUnMillon(escenario.registrarCliente("Luis", "2"), empleado);
        escenario.pagos.registrarAbono(pagado.getId(), new BigDecimal("1200000"));

        assertEquals(1, escenario.reportes.prestamosActivos().size());
    }

    @Test
    void unPrestamoEsVencidoCuandoPasaSuPlazoConSaldo() {
        EscenarioCartera escenario = escenario(OTORGAMIENTO.plusMonths(11));
        escenario.otorgarUnMillon(escenario.registrarCliente("Ana", "1"), escenario.registrarEmpleado());

        assertEquals(1, escenario.reportes.prestamosVencidos().size());
    }

    @Test
    void reportaMorososConElValorAtrasado() {
        EscenarioCartera escenario = escenario(OTORGAMIENTO.plusMonths(3));
        Empleado empleado = escenario.registrarEmpleado();
        Cliente moroso = escenario.registrarCliente("Ana", "1");
        Prestamo atrasado = escenario.otorgarUnMillon(moroso, empleado);
        Prestamo alDia = escenario.otorgarUnMillon(escenario.registrarCliente("Luis", "2"), empleado);
        escenario.pagos.registrarAbono(atrasado.getId(), new BigDecimal("120000"));
        escenario.pagos.registrarAbono(alDia.getId(), new BigDecimal("360000"));

        List<ClienteMoroso> morosos = escenario.reportes.clientesMorosos();

        assertEquals(1, morosos.size());
        assertEquals(moroso.getId(), morosos.get(0).cliente().getId());
        assertEquals(new BigDecimal("240000.00"), morosos.get(0).valorAtrasado());
    }

    @Test
    void resumeLaCartera() {
        EscenarioCartera escenario = escenario(OTORGAMIENTO);
        Prestamo prestamo = escenario.otorgarUnMillon(escenario.registrarCliente("Ana", "1"),
                escenario.registrarEmpleado());
        escenario.pagos.registrarAbono(prestamo.getId(), new BigDecimal("200000"));

        ResumenCartera resumen = escenario.reportes.resumenCartera();

        assertEquals(1, resumen.prestamosActivos());
        assertEquals(new BigDecimal("1000000.00"), resumen.capitalPrestado());
        assertEquals(new BigDecimal("1000000.00"), resumen.saldoPorCobrar());
        assertEquals(new BigDecimal("200000.00"), resumen.totalRecaudado());
    }

    @Test
    void cuentaLosPrestamosPorEmpleado() {
        EscenarioCartera escenario = escenario(OTORGAMIENTO);
        Empleado empleado = escenario.registrarEmpleado();
        escenario.otorgarUnMillon(escenario.registrarCliente("Ana", "1"), empleado);
        escenario.otorgarUnMillon(escenario.registrarCliente("Luis", "2"), empleado);

        assertEquals(Map.of("Asesora (#1)", 2L), escenario.reportes.prestamosPorEmpleado());
    }

    private EscenarioCartera escenario(LocalDate fechaDeReporte) {
        return new EscenarioCartera(directorio, OTORGAMIENTO, fechaDeReporte);
    }
}
