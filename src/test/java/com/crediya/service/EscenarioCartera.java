package com.crediya.service;

import com.crediya.config.FabricaRepositorios;
import com.crediya.model.Cliente;
import com.crediya.model.CondicionesCredito;
import com.crediya.model.DatosPersona;
import com.crediya.model.Empleado;
import com.crediya.model.InteresSimple;
import com.crediya.model.Prestamo;
import com.crediya.model.Rol;
import com.crediya.repository.Repositorios;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneOffset;

/** Servicios reales sobre archivos temporales, con relojes fijos para operar y para reportar. */
class EscenarioCartera {

    static final LocalDate HOY = LocalDate.of(2026, 3, 1);

    final Repositorios repositorios;
    final ServicioPersonas<Cliente> clientes;
    final ServicioPersonas<Empleado> empleados;
    final PrestamoService prestamos;
    final PagoService pagos;
    final ReporteService reportes;

    EscenarioCartera(Path directorio, LocalDate fechaDeOperacion, LocalDate fechaDeReporte) {
        repositorios = FabricaRepositorios.soloArchivos(directorio);
        clientes = new ServicioPersonas<>(repositorios.clientes(), "cliente");
        empleados = new ServicioPersonas<>(repositorios.empleados(), "empleado");
        prestamos = new PrestamoService(repositorios.prestamos(), clientes, empleados, new InteresSimple(),
                reloj(fechaDeOperacion));
        pagos = new PagoService(repositorios.pagos(), repositorios.prestamos(), prestamos, reloj(fechaDeOperacion));
        reportes = new ReporteService(repositorios, reloj(fechaDeReporte));
    }

    Cliente registrarCliente(String nombre, String documento) {
        return clientes.registrar(new Cliente(new DatosPersona(nombre, documento, "c" + documento + "@correo.com"),
                "3000000000"));
    }

    Empleado registrarEmpleado() {
        return empleados.registrar(new Empleado(new DatosPersona("Asesora", "E1", "asesora@crediya.com"),
                Rol.ASESOR, new BigDecimal("2500000")));
    }

    /** $1.000.000 al 2% en 10 cuotas de $120.000. */
    Prestamo otorgarUnMillon(Cliente cliente, Empleado empleado) {
        CondicionesCredito condiciones = new CondicionesCredito(new BigDecimal("1000000"), new BigDecimal("2"), 10);
        return prestamos.otorgar(new SolicitudPrestamo(cliente.getId(), empleado.getId(), condiciones));
    }

    private static Clock reloj(LocalDate fecha) {
        return Clock.fixed(fecha.atStartOfDay(ZoneOffset.UTC).toInstant(), ZoneOffset.UTC);
    }
}
