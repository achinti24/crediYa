package com.crediya.consola;

import java.util.List;

// El menú principal no tiene lógica propia: solo abre los otros menús.
// Guardo los submenús en una lista y como todos son Menu, les llamo iniciar() igual (polimorfismo).
public class MenuPrincipal extends Menu {

    private final List<Menu> modulos;

    public MenuPrincipal(Consola consola, List<Menu> modulos) {
        super("CrediYa S.A.S. - Menú principal", consola);
        this.modulos = modulos;
    }

    @Override
    protected void mostrarOpciones() {
        for (int i = 0; i < modulos.size(); i++) {
            System.out.println((i + 1) + ". " + modulos.get(i).getTitulo());
        }
    }

    @Override
    protected void ejecutar(int opcion) {
        if (opcion < 1 || opcion > modulos.size()) {
            System.out.println("[!] Opción no válida");
            return;
        }
        modulos.get(opcion - 1).iniciar();
    }

    @Override
    protected String textoParaSalir() {
        return "Salir";
    }
}
