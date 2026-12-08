package com.crediya.service;

import com.crediya.exception.DatosInvalidosException;
import com.crediya.exception.RecursoNoEncontradoException;
import com.crediya.model.Persona;
import com.crediya.repository.Repositorio;

import java.util.Comparator;
import java.util.List;

/** Registro y consulta de personas (empleados o clientes) con documento único. */
public class ServicioPersonas<T extends Persona> {

    private final Repositorio<T> repositorio;
    private final String tipoPersona;

    public ServicioPersonas(Repositorio<T> repositorio, String tipoPersona) {
        this.repositorio = repositorio;
        this.tipoPersona = tipoPersona;
    }

    public T registrar(T persona) {
        if (existeDocumento(persona.getDocumento())) {
            throw new DatosInvalidosException("Ya existe un " + tipoPersona + " con documento " + persona.getDocumento());
        }
        return repositorio.guardar(persona);
    }

    public T buscar(int id) {
        return repositorio.buscarPorId(id)
                .orElseThrow(() -> new RecursoNoEncontradoException(tipoPersona, id));
    }

    public List<T> listar() {
        return repositorio.listarTodos().stream()
                .sorted(Comparator.comparing(Persona::getNombre, String.CASE_INSENSITIVE_ORDER))
                .toList();
    }

    private boolean existeDocumento(String documento) {
        return repositorio.listarTodos().stream()
                .anyMatch(existente -> existente.tieneDocumento(documento));
    }
}
