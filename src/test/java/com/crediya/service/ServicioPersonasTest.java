package com.crediya.service;

import com.crediya.exception.DatosInvalidosException;
import com.crediya.exception.RecursoNoEncontradoException;
import com.crediya.model.Cliente;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ServicioPersonasTest {

    @TempDir
    Path directorio;

    private EscenarioCartera escenario() {
        return new EscenarioCartera(directorio, EscenarioCartera.HOY, EscenarioCartera.HOY);
    }

    @Test
    void rechazaDocumentosRepetidos() {
        EscenarioCartera escenario = escenario();
        escenario.registrarCliente("Ana", "123");

        assertThrows(DatosInvalidosException.class, () -> escenario.registrarCliente("Otra Ana", "123"));
    }

    @Test
    void listaOrdenadoPorNombre() {
        EscenarioCartera escenario = escenario();
        escenario.registrarCliente("zoe", "1");
        escenario.registrarCliente("Ana", "2");

        assertEquals(List.of("Ana", "zoe"), escenario.clientes.listar().stream().map(Cliente::getNombre).toList());
    }

    @Test
    void informaCuandoNoExisteElId() {
        assertThrows(RecursoNoEncontradoException.class, () -> escenario().clientes.buscar(7));
    }
}
