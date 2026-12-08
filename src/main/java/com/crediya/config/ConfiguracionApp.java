package com.crediya.config;

import com.crediya.exception.CrediYaException;

import java.io.IOException;
import java.io.InputStream;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.Properties;

/**
 * Configuración por capas: valores por defecto del classpath, luego {@code config.properties}
 * del directorio de trabajo y por último variables de entorno (la más prioritaria).
 */
public final class ConfiguracionApp {

    private static final String RECURSO_POR_DEFECTO = "/crediya.properties";
    private static final Map<String, String> VARIABLES_ENTORNO = Map.of(
            "db.url", "CREDIYA_DB_URL",
            "db.user", "CREDIYA_DB_USER",
            "db.password", "CREDIYA_DB_PASSWORD",
            "archivos.directorio", "CREDIYA_DATA_DIR");

    private final Properties propiedades;

    private ConfiguracionApp(Properties propiedades) {
        this.propiedades = propiedades;
    }

    public static ConfiguracionApp cargar(Path archivoLocal, Map<String, String> entorno) {
        Properties propiedades = new Properties();
        cargarPorDefecto(propiedades);
        if (Files.exists(archivoLocal)) {
            cargarArchivo(propiedades, archivoLocal);
        }
        VARIABLES_ENTORNO.forEach((clave, variable) -> {
            String valor = entorno.get(variable);
            if (valor != null) {
                propiedades.setProperty(clave, valor);
            }
        });
        return new ConfiguracionApp(propiedades);
    }

    public ConfiguracionBaseDatos baseDatos() {
        return new ConfiguracionBaseDatos(
                propiedades.getProperty("db.url"),
                propiedades.getProperty("db.user"),
                propiedades.getProperty("db.password", ""));
    }

    public Path directorioArchivos() {
        return Path.of(propiedades.getProperty("archivos.directorio", "data"));
    }

    private static void cargarPorDefecto(Properties propiedades) {
        try (InputStream entrada = ConfiguracionApp.class.getResourceAsStream(RECURSO_POR_DEFECTO)) {
            if (entrada == null) {
                throw new CrediYaException("Falta el recurso " + RECURSO_POR_DEFECTO);
            }
            propiedades.load(entrada);
        } catch (IOException e) {
            throw new CrediYaException("No se pudo leer " + RECURSO_POR_DEFECTO, e);
        }
    }

    private static void cargarArchivo(Properties propiedades, Path archivo) {
        try (Reader lector = Files.newBufferedReader(archivo, StandardCharsets.UTF_8)) {
            propiedades.load(lector);
        } catch (IOException e) {
            throw new CrediYaException("No se pudo leer " + archivo, e);
        }
    }
}
