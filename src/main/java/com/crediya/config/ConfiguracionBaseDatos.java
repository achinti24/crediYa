package com.crediya.config;

/** Datos de conexión JDBC. El {@code toString} oculta la contraseña para que no aparezca en registros. */
public record ConfiguracionBaseDatos(String url, String usuario, String clave) {

    @Override
    public String toString() {
        return "ConfiguracionBaseDatos[url=" + url + ", usuario=" + usuario + ", clave=****]";
    }
}
