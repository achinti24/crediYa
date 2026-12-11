package com.crediya.consola;

import com.crediya.excepciones.CrediYaException;

// Clase padre de todos los menús.
// Patrón Template Method (patrones de comportamiento): el ciclo del menú está escrito
// una sola vez aquí, y cada menú hijo solo dice qué opciones tiene y qué hace cada una.
public abstract class Menu {

    protected final Consola consola;
    private final String titulo;

    protected Menu(String titulo, Consola consola) {
        this.titulo = titulo;
        this.consola = consola;
    }

    public String getTitulo() {
        return titulo;
    }

    // Muestra el menú una y otra vez hasta que el usuario escriba 0
    public void iniciar() {
        int opcion;
        do {
            System.out.println();
            System.out.println("=== " + titulo + " ===");
            mostrarOpciones();
            System.out.println("0. " + textoParaSalir());
            opcion = consola.leerEntero("Opción");
            if (opcion != 0) {
                ejecutarSinCaerse(opcion);
            }
        } while (opcion != 0);
    }

    // Si algo sale mal (dato inválido, id que no existe...) muestro el mensaje
    // y el menú sigue funcionando en vez de cerrarse el programa
    private void ejecutarSinCaerse(int opcion) {
        try {
            ejecutar(opcion);
        } catch (CrediYaException e) {
            System.out.println("[!] " + e.getMessage());
        }
    }

    // Lo que cada menú hijo tiene que implementar
    protected abstract void mostrarOpciones();

    protected abstract void ejecutar(int opcion);

    // El menú principal lo sobrescribe para que diga "Salir"
    protected String textoParaSalir() {
        return "Volver";
    }
}
