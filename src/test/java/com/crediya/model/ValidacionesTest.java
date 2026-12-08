package com.crediya.model;

import com.crediya.exception.DatosInvalidosException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ValidacionesTest {

    @Test
    void rechazaElSeparadorDeArchivos() {
        assertThrows(DatosInvalidosException.class,
                () -> new DatosPersona("Ana|Pérez", "123", "ana@correo.com"));
    }

    @Test
    void rechazaCorreosMalFormados() {
        assertThrows(DatosInvalidosException.class, () -> new DatosPersona("Ana", "123", "ana-correo.com"));
    }

    @Test
    void normalizaElCorreoEnMinusculas() {
        assertEquals("ana@correo.com", new DatosPersona("Ana", "123", "Ana@Correo.COM").correo());
    }

    @Test
    void rechazaSalariosNoPositivos() {
        DatosPersona datos = new DatosPersona("Ana", "123", "ana@correo.com");

        assertThrows(DatosInvalidosException.class, () -> new Empleado(datos, Rol.ASESOR, BigDecimal.ZERO));
    }

    @Test
    void rechazaCuotasFueraDeRango() {
        assertThrows(DatosInvalidosException.class,
                () -> new CondicionesCredito(BigDecimal.TEN, BigDecimal.ONE, 0));
    }
}
