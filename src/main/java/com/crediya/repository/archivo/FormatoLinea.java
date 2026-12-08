package com.crediya.repository.archivo;

import java.util.List;

/** Traduce una entidad a los campos de una línea de texto y viceversa. */
public interface FormatoLinea<T> {

    List<String> columnas();

    List<String> aCampos(T entidad);

    T desdeCampos(String[] campos);
}
