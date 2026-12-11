package com.crediya.repositorio.archivo;

// Cada entidad se guarda en el .txt como una línea con los campos separados por |
// Esta interfaz dice cómo pasar un objeto a línea y una línea a objeto.
// Hay una implementación por cada entidad (empleado, cliente, préstamo, pago).
public interface ConvertidorLinea<T> {

    // primera línea del archivo, solo para saber qué es cada columna
    String encabezado();

    String aLinea(T entidad);

    // recibe la línea ya partida por el |
    T desdeCampos(String[] campos);
}
