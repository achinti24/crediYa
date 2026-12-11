package com.crediya.repositorio;

import com.crediya.model.Identificable;

import java.util.List;
import java.util.Optional;

// Interfaz genérica para guardar y consultar cualquier entidad.
// La <T extends Identificable> obliga a que lo que guarde tenga id.
// Los servicios solo conocen esta interfaz, no saben si detrás hay MySQL o un .txt
// (inversión de dependencias de SOLID).
public interface Repositorio<T extends Identificable> {

    // Si la entidad no tiene id (id = 0) la inserta, si ya tiene id la actualiza
    T guardar(T entidad);

    // Devuelvo Optional en vez de null para obligarme a revisar si se encontró
    Optional<T> buscarPorId(int id);

    List<T> listar();
}
