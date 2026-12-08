package com.crediya.config;

import com.crediya.model.Identificable;
import com.crediya.repository.Repositorio;
import com.crediya.repository.RepositorioEspejo;
import com.crediya.repository.Repositorios;
import com.crediya.repository.archivo.FormatoCliente;
import com.crediya.repository.archivo.FormatoEmpleado;
import com.crediya.repository.archivo.FormatoLinea;
import com.crediya.repository.archivo.FormatoPago;
import com.crediya.repository.archivo.FormatoPrestamo;
import com.crediya.repository.archivo.RepositorioArchivo;
import com.crediya.repository.jdbc.ClienteJdbc;
import com.crediya.repository.jdbc.EmpleadoJdbc;
import com.crediya.repository.jdbc.FabricaConexiones;
import com.crediya.repository.jdbc.PagoJdbc;
import com.crediya.repository.jdbc.PrestamoJdbc;

import java.nio.file.Path;

/**
 * Decide cómo se persisten los datos. Con MySQL disponible, la base de datos es la fuente principal
 * y cada cambio se replica en los archivos de texto; sin MySQL, los archivos son la única fuente.
 */
public final class FabricaRepositorios {

    private FabricaRepositorios() {
    }

    public static Repositorios crear(ConfiguracionApp configuracion) {
        Path directorio = configuracion.directorioArchivos();
        FabricaConexiones conexiones = new FabricaConexiones(configuracion.baseDatos());
        if (conexiones.estaDisponible()) {
            return conMySql(conexiones, directorio);
        }
        return soloArchivos(directorio);
    }

    public static Repositorios soloArchivos(Path directorio) {
        return new Repositorios(
                archivo(directorio, "empleados.txt", new FormatoEmpleado()),
                archivo(directorio, "clientes.txt", new FormatoCliente()),
                archivo(directorio, "prestamos.txt", new FormatoPrestamo()),
                archivo(directorio, "pagos.txt", new FormatoPago()),
                "solo archivos de texto en " + directorio.toAbsolutePath() + " (MySQL no disponible)");
    }

    private static Repositorios conMySql(FabricaConexiones conexiones, Path directorio) {
        Repositorios archivos = soloArchivos(directorio);
        return new Repositorios(
                new RepositorioEspejo<>(new EmpleadoJdbc(conexiones), archivos.empleados()),
                new RepositorioEspejo<>(new ClienteJdbc(conexiones), archivos.clientes()),
                new RepositorioEspejo<>(new PrestamoJdbc(conexiones), archivos.prestamos()),
                new RepositorioEspejo<>(new PagoJdbc(conexiones), archivos.pagos()),
                "MySQL + copia en archivos de texto en " + directorio.toAbsolutePath());
    }

    private static <T extends Identificable> Repositorio<T> archivo(Path directorio, String nombre,
                                                                    FormatoLinea<T> formato) {
        return new RepositorioArchivo<>(directorio.resolve(nombre), formato);
    }
}
