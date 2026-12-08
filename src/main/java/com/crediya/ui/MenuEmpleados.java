package com.crediya.ui;

import com.crediya.model.DatosPersona;
import com.crediya.model.Empleado;
import com.crediya.model.Rol;
import com.crediya.service.ServicioPersonas;

import java.util.List;

public class MenuEmpleados extends Menu {

    private final ServicioPersonas<Empleado> empleados;

    public MenuEmpleados(Consola consola, ServicioPersonas<Empleado> empleados) {
        super("Empleados", consola);
        this.empleados = empleados;
    }

    @Override
    protected List<OpcionMenu> opciones() {
        return List.of(
                new OpcionMenu("Registrar empleado", this::registrar),
                new OpcionMenu("Listar empleados", this::listar),
                new OpcionMenu("Consultar empleado por id", this::consultar));
    }

    private void registrar() {
        DatosPersona datos = LecturaPersona.leerDatos(consola);
        Rol rol = consola.elegir("Rol", Rol.class);
        Empleado empleado = new Empleado(datos, rol, consola.leerDecimal("Salario"));
        consola.exito("Empleado registrado: " + empleados.registrar(empleado).describir());
    }

    private void listar() {
        consola.listar(empleados.listar(), "no hay empleados registrados");
    }

    private void consultar() {
        consola.mostrar(empleados.buscar(consola.leerEntero("Id del empleado")).describir());
    }
}
