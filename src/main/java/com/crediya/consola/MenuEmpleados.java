package com.crediya.consola;

import com.crediya.model.Empleado;
import com.crediya.model.Rol;
import com.crediya.servicio.PersonaService;

public class MenuEmpleados extends Menu {

    private final PersonaService<Empleado> empleados;

    public MenuEmpleados(Consola consola, PersonaService<Empleado> empleados) {
        super("Empleados", consola);
        this.empleados = empleados;
    }

    @Override
    protected void mostrarOpciones() {
        System.out.println("1. Registrar empleado");
        System.out.println("2. Listar empleados");
        System.out.println("3. Consultar empleado por id");
    }

    @Override
    protected void ejecutar(int opcion) {
        switch (opcion) {
            case 1 -> registrar();
            case 2 -> consola.mostrarLista(empleados.listar(), "no hay empleados registrados");
            case 3 -> System.out.println(empleados.buscar(consola.leerEntero("Id del empleado")));
            default -> System.out.println("[!] Opción no válida");
        }
    }

    private void registrar() {
        String nombre = consola.leerTexto("Nombre completo");
        String documento = consola.leerTexto("Documento");
        String correo = consola.leerTexto("Correo");
        Rol rol = consola.elegir("Rol", Rol.values());
        double salario = consola.leerDecimal("Salario");
        // si algún dato está mal, el constructor lanza DatoInvalidoException y el Menu muestra el mensaje
        Empleado empleado = empleados.registrar(new Empleado(nombre, documento, correo, rol, salario));
        System.out.println("[OK] Empleado registrado: " + empleado);
    }
}
