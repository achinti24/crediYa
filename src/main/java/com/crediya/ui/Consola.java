package com.crediya.ui;

import java.io.InputStream;
import java.io.PrintStream;
import java.math.BigDecimal;
import java.nio.charset.Charset;
import java.util.List;
import java.util.Scanner;

/** Lectura validada de datos por teclado y salida con formato uniforme. */
public class Consola {

    private final Scanner entrada;
    private final PrintStream salida;

    public Consola(InputStream entrada, Charset codificacion, PrintStream salida) {
        this.entrada = new Scanner(entrada, codificacion);
        this.salida = salida;
    }

    public void mostrar(String texto) {
        salida.println(texto);
    }

    public void titulo(String texto) {
        salida.println();
        salida.println("=== " + texto + " ===");
    }

    public void exito(String texto) {
        salida.println("[OK] " + texto);
    }

    public void error(String texto) {
        salida.println("[!] " + texto);
    }

    public void listar(List<?> elementos, String mensajeSiVacio) {
        if (elementos.isEmpty()) {
            salida.println("  (" + mensajeSiVacio + ")");
            return;
        }
        elementos.forEach(elemento -> salida.println("  " + elemento));
    }

    public String leerTexto(String etiqueta) {
        while (true) {
            String texto = preguntar(etiqueta);
            if (!texto.isEmpty()) {
                return texto;
            }
            error("Este dato es obligatorio");
        }
    }

    public int leerEntero(String etiqueta) {
        while (true) {
            try {
                return Integer.parseInt(preguntar(etiqueta));
            } catch (NumberFormatException e) {
                error("Escriba un número entero");
            }
        }
    }

    /** Acepta punto o coma como separador decimal, sin separadores de miles: 1500000 o 1500000,50. */
    public BigDecimal leerDecimal(String etiqueta) {
        while (true) {
            try {
                return new BigDecimal(preguntar(etiqueta).replace(',', '.'));
            } catch (NumberFormatException e) {
                error("Escriba un número sin puntos de miles, por ejemplo 1500000 o 2,5");
            }
        }
    }

    public <E extends Enum<E>> E elegir(String etiqueta, Class<E> tipo) {
        E[] valores = tipo.getEnumConstants();
        for (int i = 0; i < valores.length; i++) {
            salida.println("  " + (i + 1) + ". " + valores[i]);
        }
        while (true) {
            int eleccion = leerEntero(etiqueta);
            if (eleccion >= 1 && eleccion <= valores.length) {
                return valores[eleccion - 1];
            }
            error("Elija un número entre 1 y " + valores.length);
        }
    }

    public boolean confirmar(String pregunta) {
        while (true) {
            String respuesta = preguntar(pregunta + " (s/n)").toLowerCase();
            if (respuesta.equals("s") || respuesta.equals("n")) {
                return respuesta.equals("s");
            }
            error("Responda s o n");
        }
    }

    private String preguntar(String etiqueta) {
        salida.print(etiqueta + ": ");
        salida.flush();
        if (!entrada.hasNextLine()) {
            throw new EntradaFinalizadaException();
        }
        return entrada.nextLine().strip();
    }
}
