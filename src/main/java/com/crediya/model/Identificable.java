package com.crediya.model;

/** Entidad con un identificador que asigna el repositorio al guardarla por primera vez. */
public interface Identificable {

    int SIN_ID = 0;

    int getId();

    void asignarId(int id);

    default boolean esNueva() {
        return getId() == SIN_ID;
    }
}
