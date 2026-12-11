package com.crediya.model;

import com.crediya.excepciones.DatoInvalidoException;

// Aquí junto las validaciones que repito en varias clases.
// Todos los métodos son static, así que no hace falta crear objetos de esta clase.
public class Validador {

    // Constructor privado para que nadie haga "new Validador()"
    private Validador() {
    }

    // Revisa que el texto no venga vacío y que no tenga el caracter |
    // (el | lo uso para separar los campos en los archivos .txt, si lo dejo pasar se dañan)
    public static String texto(String valor, String campo) {
        if (valor == null || valor.isBlank()) {
            throw new DatoInvalidoException("El campo " + campo + " es obligatorio");
        }
        if (valor.contains("|")) {
            throw new DatoInvalidoException("El campo " + campo + " no puede tener el caracter |");
        }
        return valor.trim();
    }

    // Validación sencilla de correo con métodos de String:
    // debe tener una sola @, algo antes de la @ y un punto después de la @
    public static String correo(String valor) {
        String correo = texto(valor, "correo").toLowerCase();
        int posicionArroba = correo.indexOf("@");
        boolean unaSolaArroba = posicionArroba > 0 && posicionArroba == correo.lastIndexOf("@");
        boolean tienePuntoDespues = correo.indexOf(".", posicionArroba) > posicionArroba + 1;
        boolean terminaBien = !correo.endsWith(".");
        if (!unaSolaArroba || !tienePuntoDespues || !terminaBien || correo.contains(" ")) {
            throw new DatoInvalidoException("El correo " + correo + " no es válido");
        }
        return correo;
    }

    // Para montos, salarios, abonos... todo lo que tiene que ser mayor que cero
    public static double positivo(double valor, String campo) {
        if (valor <= 0) {
            throw new DatoInvalidoException("El campo " + campo + " debe ser mayor que cero");
        }
        return valor;
    }
}
