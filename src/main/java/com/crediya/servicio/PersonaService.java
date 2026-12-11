package com.crediya.servicio;

import com.crediya.excepciones.DatoInvalidoException;
import com.crediya.excepciones.NoEncontradoException;
import com.crediya.model.Persona;
import com.crediya.repositorio.Repositorio;

import java.util.Comparator;
import java.util.List;

// Clase genérica: la misma lógica me sirve para empleados y para clientes.
//   new PersonaService<Empleado>(...)  y  new PersonaService<Cliente>(...)
// Así no repito el código de registrar, buscar y listar dos veces.
public class PersonaService<T extends Persona> {

    private final Repositorio<T> repositorio;
    private final String tipo; // "empleado" o "cliente", solo para los mensajes

    public PersonaService(Repositorio<T> repositorio, String tipo) {
        this.repositorio = repositorio;
        this.tipo = tipo;
    }

    public T registrar(T persona) {
        // con anyMatch reviso si ya hay alguien con ese documento
        boolean documentoRepetido = repositorio.listar().stream()
                .anyMatch(otra -> otra.getDocumento().equalsIgnoreCase(persona.getDocumento()));
        if (documentoRepetido) {
            throw new DatoInvalidoException("Ya existe un " + tipo + " con documento " + persona.getDocumento());
        }
        return repositorio.guardar(persona);
    }

    public T buscar(int id) {
        // orElseThrow: si el Optional viene vacío lanza la excepción que le paso en la lambda
        return repositorio.buscarPorId(id)
                .orElseThrow(() -> new NoEncontradoException(tipo, id));
    }

    // Lista ordenada por nombre sin importar mayúsculas
    public List<T> listar() {
        return repositorio.listar().stream()
                .sorted(Comparator.comparing(persona -> persona.getNombre().toLowerCase()))
                .toList();
    }
}
