package com.crediya.repository.jdbc;

import com.crediya.config.ConfiguracionBaseDatos;
import com.crediya.exception.PersistenciaException;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class FabricaConexiones {

    private final ConfiguracionBaseDatos configuracion;

    public FabricaConexiones(ConfiguracionBaseDatos configuracion) {
        this.configuracion = configuracion;
    }

    public Connection abrir() {
        try {
            return DriverManager.getConnection(configuracion.url(), configuracion.usuario(), configuracion.clave());
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo conectar a MySQL (" + configuracion.url() + "): "
                    + e.getMessage(), e);
        }
    }

    public boolean estaDisponible() {
        try (Connection ignorada = abrir()) {
            return true;
        } catch (PersistenciaException | SQLException e) {
            return false;
        }
    }
}
