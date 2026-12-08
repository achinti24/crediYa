package com.crediya.repository;

import com.crediya.model.Identificable;

import java.util.List;
import java.util.Optional;

/**
 * Guarda en el repositorio principal (que asigna los ids) y replica el resultado en la copia.
 * Las lecturas siempre salen del principal.
 */
public class RepositorioEspejo<T extends Identificable> implements Repositorio<T> {

    private final Repositorio<T> principal;
    private final Repositorio<T> copia;

    public RepositorioEspejo(Repositorio<T> principal, Repositorio<T> copia) {
        this.principal = principal;
        this.copia = copia;
    }

    @Override
    public T guardar(T entidad) {
        T guardada = principal.guardar(entidad);
        copia.guardar(guardada);
        return guardada;
    }

    @Override
    public Optional<T> buscarPorId(int id) {
        return principal.buscarPorId(id);
    }

    @Override
    public List<T> listarTodos() {
        return principal.listarTodos();
    }
}
