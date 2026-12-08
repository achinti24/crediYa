package com.crediya.model;

import com.crediya.exception.DatosInvalidosException;

import java.math.BigDecimal;
import java.util.regex.Pattern;

/**
 * Reglas de validación compartidas por las entidades del dominio.
 * Los textos no pueden contener el separador de los archivos ni saltos de línea.
 */
public final class Validaciones {

    private static final Pattern CORREO = Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");
    private static final Pattern CARACTERES_PROHIBIDOS = Pattern.compile("[|\\r\\n]");

    private Validaciones() {
    }

    public static String textoObligatorio(String valor, String campo) {
        if (valor == null || valor.isBlank()) {
            throw new DatosInvalidosException("El campo '" + campo + "' es obligatorio");
        }
        if (CARACTERES_PROHIBIDOS.matcher(valor).find()) {
            throw new DatosInvalidosException("El campo '" + campo + "' no puede contener '|' ni saltos de línea");
        }
        return valor.strip();
    }

    public static String correo(String valor) {
        String correo = textoObligatorio(valor, "correo");
        if (!CORREO.matcher(correo).matches()) {
            throw new DatosInvalidosException("El correo '" + correo + "' no tiene un formato válido");
        }
        return correo.toLowerCase();
    }

    public static BigDecimal positivo(BigDecimal valor, String campo) {
        if (valor == null || valor.signum() <= 0) {
            throw new DatosInvalidosException("El campo '" + campo + "' debe ser mayor que cero");
        }
        return valor;
    }

    public static BigDecimal noNegativo(BigDecimal valor, String campo) {
        if (valor == null || valor.signum() < 0) {
            throw new DatosInvalidosException("El campo '" + campo + "' no puede ser negativo");
        }
        return valor;
    }
}
