package com.crediya.repositorio.mysql;

import com.crediya.excepciones.PersistenciaException;

import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

// Patrón Singleton (patrones creacionales): solo existe un objeto ConexionBD en todo el programa,
// y así los datos de conexión se leen una sola vez.
public class ConexionBD {

    private static final String ARCHIVO_CONFIGURACION = "config.properties";
    private static ConexionBD instancia;

    // Valores por defecto si no existe config.properties
    private String url = "jdbc:mysql://localhost:3306/crediya_db?connectTimeout=3000";
    private String usuario = "root";
    private String clave = "";

    // Constructor privado: nadie puede hacer "new ConexionBD()" desde afuera
    private ConexionBD() {
        leerConfiguracion();
    }

    // synchronized para que, si dos hilos lo llaman al mismo tiempo, no se creen dos instancias
    // (lo vimos en sincronización de hilos)
    public static synchronized ConexionBD getInstancia() {
        if (instancia == null) {
            instancia = new ConexionBD();
        }
        return instancia;
    }

    // Leo usuario y clave de config.properties para no dejar la contraseña escrita en el código.
    // Ese archivo está en el .gitignore, por eso no se sube a GitHub.
    private void leerConfiguracion() {
        File archivo = new File(ARCHIVO_CONFIGURACION);
        if (!archivo.exists()) {
            return;
        }
        Properties propiedades = new Properties();
        try (FileReader lector = new FileReader(archivo)) {
            propiedades.load(lector);
            url = propiedades.getProperty("db.url", url);
            usuario = propiedades.getProperty("db.user", usuario);
            clave = propiedades.getProperty("db.password", clave);
        } catch (IOException e) {
            throw new PersistenciaException("No se pudo leer " + ARCHIVO_CONFIGURACION, e);
        }
    }

    // Cada operación abre su propia conexión y la cierra con try-with-resources
    public Connection getConexion() throws SQLException {
        return DriverManager.getConnection(url, usuario, clave);
    }

    // Intento conectarme: si funciona, hay MySQL; si lanza error, no hay
    public boolean hayConexion() {
        try (Connection conexion = getConexion()) {
            return conexion.isValid(2);
        } catch (SQLException e) {
            return false;
        }
    }
}
