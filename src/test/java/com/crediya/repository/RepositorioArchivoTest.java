package com.crediya.repository;

import com.crediya.exception.PersistenciaException;
import com.crediya.model.Cliente;
import com.crediya.model.DatosPersona;
import com.crediya.repository.archivo.FormatoCliente;
import com.crediya.repository.archivo.RepositorioArchivo;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RepositorioArchivoTest {

    @TempDir
    Path directorio;

    private RepositorioArchivo<Cliente> repositorio() {
        return new RepositorioArchivo<>(directorio.resolve("clientes.txt"), new FormatoCliente());
    }

    private static Cliente cliente(String nombre, String documento) {
        return new Cliente(new DatosPersona(nombre, documento, "cliente@correo.com"), "3001234567");
    }

    @Test
    void asignaIdsConsecutivosAlGuardar() {
        RepositorioArchivo<Cliente> repositorio = repositorio();

        repositorio.guardar(cliente("Ana", "1"));
        Cliente segundo = repositorio.guardar(cliente("Luis", "2"));

        assertEquals(2, segundo.getId());
    }

    @Test
    void losDatosSobrevivenANuevasInstancias() {
        repositorio().guardar(cliente("Ana", "1"));

        List<Cliente> leidos = repositorio().listarTodos();

        assertEquals(1, leidos.size());
        assertEquals("Ana", leidos.get(0).getNombre());
    }

    @Test
    void conservaElIdAsignadoPorOtraFuente() {
        Cliente cliente = cliente("Ana", "1");
        cliente.asignarId(40);

        repositorio().guardar(cliente);

        assertTrue(repositorio().buscarPorId(40).isPresent());
    }

    @Test
    void reemplazaLaEntidadAlGuardarlaDeNuevo() {
        RepositorioArchivo<Cliente> repositorio = repositorio();
        Cliente original = repositorio.guardar(cliente("Ana", "1"));
        Cliente modificado = cliente("Ana María", "1");
        modificado.asignarId(original.getId());

        repositorio.guardar(modificado);

        assertEquals(List.of("Ana María"), repositorio.listarTodos().stream().map(Cliente::getNombre).toList());
    }

    @Test
    void informaLaLineaDeUnArchivoCorrupto() throws IOException {
        Files.writeString(directorio.resolve("clientes.txt"), "# encabezado\n1|Ana|faltan campos\n");

        PersistenciaException error = assertThrows(PersistenciaException.class, () -> repositorio().listarTodos());

        assertTrue(error.getMessage().contains("Línea 2"));
    }
}
