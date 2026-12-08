package com.crediya.ui;

import java.util.List;

public class MenuPrincipal extends Menu {

    private final List<Menu> modulos;

    public MenuPrincipal(Consola consola, List<Menu> modulos) {
        super("CrediYa S.A.S. - Menú principal", consola);
        this.modulos = List.copyOf(modulos);
    }

    @Override
    protected List<OpcionMenu> opciones() {
        return modulos.stream()
                .map(modulo -> new OpcionMenu(modulo.getTitulo(), modulo::abrir))
                .toList();
    }

    @Override
    protected String textoSalida() {
        return "Salir";
    }
}
