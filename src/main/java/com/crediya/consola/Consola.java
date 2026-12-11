package com.crediya.consola;

import java.util.List;
import java.util.Scanner;

// Aquí está todo lo de leer por teclado. Si el usuario escribe mal un número
// se lo vuelvo a pedir en vez de que el programa se caiga.
public class Consola {

    private final Scanner scanner = new Scanner(System.in);

    // Pide un texto y no deja seguir hasta que escriban algo
    public String leerTexto(String mensaje) {
        String texto;
        do {
            System.out.print(mensaje + ": ");
            texto = scanner.nextLine().trim();
            if (texto.isEmpty()) {
                System.out.println("[!] Este dato es obligatorio");
            }
        } while (texto.isEmpty());
        return texto;
    }

    public int leerEntero(String mensaje) {
        while (true) {
            try {
                return Integer.parseInt(leerTexto(mensaje));
            } catch (NumberFormatException e) {
                System.out.println("[!] Escribe un número entero");
            }
        }
    }

    // Acepta 1500000, 1500000.50 o 1500000,50 (cambio la coma por punto antes de convertir)
    public double leerDecimal(String mensaje) {
        while (true) {
            try {
                return Double.parseDouble(leerTexto(mensaje).replace(',', '.'));
            } catch (NumberFormatException e) {
                System.out.println("[!] Escribe un número sin puntos de miles, por ejemplo 1500000 o 2,5");
            }
        }
    }

    public boolean confirmar(String pregunta) {
        String respuesta = leerTexto(pregunta + " (s/n)");
        return respuesta.equalsIgnoreCase("s");
    }

    // Muestra los valores de un enum numerados y devuelve el que elijan.
    // Es genérico para usarlo con Rol y con EstadoPrestamo.
    public <E extends Enum<E>> E elegir(String mensaje, E[] opciones) {
        for (int i = 0; i < opciones.length; i++) {
            System.out.println("  " + (i + 1) + ". " + opciones[i]);
        }
        int eleccion = leerEntero(mensaje);
        while (eleccion < 1 || eleccion > opciones.length) {
            System.out.println("[!] Elige un número entre 1 y " + opciones.length);
            eleccion = leerEntero(mensaje);
        }
        return opciones[eleccion - 1];
    }

    // Imprime cada elemento de la lista, o un aviso si está vacía
    public void mostrarLista(List<?> lista, String mensajeSiVacia) {
        if (lista.isEmpty()) {
            System.out.println("  (" + mensajeSiVacia + ")");
            return;
        }
        lista.forEach(elemento -> System.out.println("  " + elemento));
    }
}
