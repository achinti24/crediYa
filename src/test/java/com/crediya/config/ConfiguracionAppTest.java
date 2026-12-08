package com.crediya.config;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class ConfiguracionAppTest {

    @TempDir
    Path directorio;

    @Test
    void elArchivoLocalSobrescribeLosValoresPorDefecto() throws IOException {
        Path archivo = directorio.resolve("config.properties");
        Files.writeString(archivo, "db.user=crediya_app\n");

        ConfiguracionApp configuracion = ConfiguracionApp.cargar(archivo, Map.of());

        assertEquals("crediya_app", configuracion.baseDatos().usuario());
    }

    @Test
    void lasVariablesDeEntornoTienenPrioridad() throws IOException {
        Path archivo = directorio.resolve("config.properties");
        Files.writeString(archivo, "db.password=del_archivo\n");

        ConfiguracionApp configuracion = ConfiguracionApp.cargar(archivo,
                Map.of("CREDIYA_DB_PASSWORD", "del_entorno"));

        assertEquals("del_entorno", configuracion.baseDatos().clave());
    }

    @Test
    void laClaveNoApareceAlImprimirLaConfiguracion() {
        ConfiguracionApp configuracion = ConfiguracionApp.cargar(directorio.resolve("no-existe"),
                Map.of("CREDIYA_DB_PASSWORD", "secreta"));

        assertFalse(configuracion.baseDatos().toString().contains("secreta"));
    }
}
