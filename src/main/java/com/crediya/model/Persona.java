package com.crediya.model;

// Clase abstracta con lo que tienen en común Empleado y Cliente (herencia).
// Es abstracta porque no existe una "persona" suelta en el sistema:
// siempre es un empleado o un cliente.
public abstract class Persona implements Identificable {

    // Atributos privados (encapsulamiento): solo se leen con los getters
    private int id;
    private final String nombre;
    private final String documento;
    private final String correo;

    // El constructor valida los datos, así nunca existe una persona con datos malos
    protected Persona(String nombre, String documento, String correo) {
        this.nombre = Validador.texto(nombre, "nombre");
        this.documento = Validador.texto(documento, "documento");
        this.correo = Validador.correo(correo);
    }

    // Cada hijo decide cómo se muestra en los listados (polimorfismo)
    public abstract String describir();

    @Override
    public int getId() {
        return id;
    }

    @Override
    public void setId(int id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getDocumento() {
        return documento;
    }

    public String getCorreo() {
        return correo;
    }

    // Así cuando imprimo una persona con println sale su descripción
    @Override
    public String toString() {
        return describir();
    }
}
