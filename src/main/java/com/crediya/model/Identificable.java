package com.crediya.model;

// Interfaz para todo lo que tiene id (personas, préstamos y pagos).
// La necesito para que los repositorios genéricos puedan leer y poner el id
// sin saber si es un Cliente, un Pago, etc.
public interface Identificable {

    int getId();

    void setId(int id);
}
