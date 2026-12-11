package com.crediya.repositorio;

import com.crediya.model.Identificable;

import java.util.List;
import java.util.Optional;

// Patrón estructural (parecido a un Decorator):
// envuelve dos repositorios. Guarda primero en MySQL, que es el que pone el id,
// y después copia el mismo objeto (ya con su id) en el archivo .txt.
// Para leer uso siempre MySQL porque es la fuente principal.
public class RepositorioDoble<T extends Identificable> implements Repositorio<T> {

    private final Repositorio<T> mysql;
    private final Repositorio<T> archivo;

    public RepositorioDoble(Repositorio<T> mysql, Repositorio<T> archivo) {
        this.mysql = mysql;
        this.archivo = archivo;
    }

    @Override
    public T guardar(T entidad) {
        T guardada = mysql.guardar(entidad);
        archivo.guardar(guardada);
        return guardada;
    }

    @Override
    public Optional<T> buscarPorId(int id) {
        return mysql.buscarPorId(id);
    }

    @Override
    public List<T> listar() {
        return mysql.listar();
    }
}
