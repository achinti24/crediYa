package com.crediya.ui;

import com.crediya.model.Cliente;
import com.crediya.model.DatosPersona;
import com.crediya.service.PrestamoService;
import com.crediya.service.ServicioPersonas;

import java.util.List;

public class MenuClientes extends Menu {

    private final ServicioPersonas<Cliente> clientes;
    private final PrestamoService prestamos;

    public MenuClientes(Consola consola, ServicioPersonas<Cliente> clientes, PrestamoService prestamos) {
        super("Clientes", consola);
        this.clientes = clientes;
        this.prestamos = prestamos;
    }

    @Override
    protected List<OpcionMenu> opciones() {
        return List.of(
                new OpcionMenu("Registrar cliente", this::registrar),
                new OpcionMenu("Listar clientes", this::listar),
                new OpcionMenu("Consultar préstamos de un cliente", this::consultarPrestamos));
    }

    private void registrar() {
        DatosPersona datos = LecturaPersona.leerDatos(consola);
        Cliente cliente = new Cliente(datos, consola.leerTexto("Teléfono"));
        consola.exito("Cliente registrado: " + clientes.registrar(cliente).describir());
    }

    private void listar() {
        consola.listar(clientes.listar(), "no hay clientes registrados");
    }

    private void consultarPrestamos() {
        Cliente cliente = clientes.buscar(consola.leerEntero("Id del cliente"));
        consola.mostrar("Préstamos de " + cliente.getNombre() + ":");
        consola.listar(prestamos.deCliente(cliente.getId()), "el cliente no tiene préstamos");
    }
}
