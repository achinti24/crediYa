package com.crediya.consola;

import com.crediya.model.Cliente;
import com.crediya.servicio.PersonaService;
import com.crediya.servicio.PrestamoService;

public class MenuClientes extends Menu {

    private final PersonaService<Cliente> clientes;
    private final PrestamoService prestamos;

    public MenuClientes(Consola consola, PersonaService<Cliente> clientes, PrestamoService prestamos) {
        super("Clientes", consola);
        this.clientes = clientes;
        this.prestamos = prestamos;
    }

    @Override
    protected void mostrarOpciones() {
        System.out.println("1. Registrar cliente");
        System.out.println("2. Listar clientes");
        System.out.println("3. Consultar préstamos de un cliente");
    }

    @Override
    protected void ejecutar(int opcion) {
        switch (opcion) {
            case 1 -> registrar();
            case 2 -> consola.mostrarLista(clientes.listar(), "no hay clientes registrados");
            case 3 -> consultarPrestamos();
            default -> System.out.println("[!] Opción no válida");
        }
    }

    private void registrar() {
        String nombre = consola.leerTexto("Nombre completo");
        String documento = consola.leerTexto("Documento");
        String correo = consola.leerTexto("Correo");
        String telefono = consola.leerTexto("Teléfono");
        Cliente cliente = clientes.registrar(new Cliente(nombre, documento, correo, telefono));
        System.out.println("[OK] Cliente registrado: " + cliente);
    }

    private void consultarPrestamos() {
        Cliente cliente = clientes.buscar(consola.leerEntero("Id del cliente"));
        System.out.println("Préstamos de " + cliente.getNombre() + ":");
        consola.mostrarLista(prestamos.deCliente(cliente.getId()), "el cliente no tiene préstamos");
    }
}
