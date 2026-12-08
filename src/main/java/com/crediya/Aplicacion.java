package com.crediya;

import com.crediya.config.ConfiguracionApp;
import com.crediya.config.FabricaRepositorios;
import com.crediya.model.Cliente;
import com.crediya.model.Empleado;
import com.crediya.model.InteresSimple;
import com.crediya.repository.Repositorios;
import com.crediya.service.PagoService;
import com.crediya.service.PrestamoService;
import com.crediya.service.ReporteService;
import com.crediya.service.ServicioPersonas;
import com.crediya.ui.Consola;
import com.crediya.ui.Menu;
import com.crediya.ui.MenuClientes;
import com.crediya.ui.MenuEmpleados;
import com.crediya.ui.MenuPagos;
import com.crediya.ui.MenuPrestamos;
import com.crediya.ui.MenuPrincipal;
import com.crediya.ui.MenuReportes;

import java.time.Clock;
import java.util.List;

/** Raíz de composición: construye e inyecta todas las dependencias de la aplicación. */
public final class Aplicacion {

    private final Consola consola;
    private final Repositorios repositorios;

    public Aplicacion(Consola consola, Repositorios repositorios) {
        this.consola = consola;
        this.repositorios = repositorios;
    }

    public static Aplicacion crear(Consola consola, ConfiguracionApp configuracion) {
        return new Aplicacion(consola, FabricaRepositorios.crear(configuracion));
    }

    public void iniciar() {
        consola.mostrar("Persistencia: " + repositorios.modoPersistencia());
        construirMenuPrincipal(Clock.systemDefaultZone()).abrir();
        consola.mostrar("Hasta pronto.");
    }

    private Menu construirMenuPrincipal(Clock reloj) {
        ServicioPersonas<Empleado> empleados = new ServicioPersonas<>(repositorios.empleados(), "empleado");
        ServicioPersonas<Cliente> clientes = new ServicioPersonas<>(repositorios.clientes(), "cliente");
        PrestamoService prestamos = new PrestamoService(repositorios.prestamos(), clientes, empleados,
                new InteresSimple(), reloj);
        PagoService pagos = new PagoService(repositorios.pagos(), repositorios.prestamos(), prestamos, reloj);
        ReporteService reportes = new ReporteService(repositorios, reloj);
        return new MenuPrincipal(consola, List.of(
                new MenuEmpleados(consola, empleados),
                new MenuClientes(consola, clientes, prestamos),
                new MenuPrestamos(consola, prestamos),
                new MenuPagos(consola, pagos, prestamos),
                new MenuReportes(consola, reportes)));
    }
}
