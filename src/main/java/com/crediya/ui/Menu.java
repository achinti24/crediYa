package com.crediya.ui;

import com.crediya.exception.CrediYaException;

import java.util.List;

/**
 * Menú de consola: muestra opciones numeradas y ejecuta la elegida hasta que el usuario sale con 0.
 * Los errores de negocio se muestran sin cerrar el menú.
 */
public abstract class Menu {

    private static final int SALIR = 0;

    protected final Consola consola;
    private final String titulo;

    protected Menu(String titulo, Consola consola) {
        this.titulo = titulo;
        this.consola = consola;
    }

    protected abstract List<OpcionMenu> opciones();

    protected String textoSalida() {
        return "Volver";
    }

    public String getTitulo() {
        return titulo;
    }

    public void abrir() {
        List<OpcionMenu> opciones = opciones();
        int eleccion = pedirOpcion(opciones);
        while (eleccion != SALIR) {
            ejecutar(opciones.get(eleccion - 1));
            eleccion = pedirOpcion(opciones);
        }
    }

    private int pedirOpcion(List<OpcionMenu> opciones) {
        consola.titulo(titulo);
        for (int i = 0; i < opciones.size(); i++) {
            consola.mostrar((i + 1) + ". " + opciones.get(i).descripcion());
        }
        consola.mostrar(SALIR + ". " + textoSalida());
        int eleccion = consola.leerEntero("Opción");
        while (eleccion < SALIR || eleccion > opciones.size()) {
            consola.error("Opción no válida");
            eleccion = consola.leerEntero("Opción");
        }
        return eleccion;
    }

    private void ejecutar(OpcionMenu opcion) {
        try {
            opcion.accion().run();
        } catch (CrediYaException e) {
            consola.error(e.getMessage());
        }
    }
}
