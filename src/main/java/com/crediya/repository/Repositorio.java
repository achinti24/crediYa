package com.crediya.repository;

import com.crediya.model.Identificable;

import java.util.List;
import java.util.Optional;

/**
 * Contrato de persistencia común. {@code guardar} inserta las entidades nuevas (asignándoles id)
 * y actualiza las existentes.
 */
public interface Repositorio<T extends Identificable> {

    T guardar(T entidad);

    Optional<T> buscarPorId(int id);

    List<T> listarTodos();
}
