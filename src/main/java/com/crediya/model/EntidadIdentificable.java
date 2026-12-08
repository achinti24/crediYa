package com.crediya.model;

import com.crediya.exception.OperacionNoPermitidaException;

public abstract class EntidadIdentificable implements Identificable {

    private int id = SIN_ID;

    @Override
    public int getId() {
        return id;
    }

    @Override
    public void asignarId(int nuevoId) {
        if (nuevoId <= SIN_ID) {
            throw new OperacionNoPermitidaException("El id debe ser positivo: " + nuevoId);
        }
        if (!esNueva() && id != nuevoId) {
            throw new OperacionNoPermitidaException("La entidad ya tiene el id " + id);
        }
        id = nuevoId;
    }
}
