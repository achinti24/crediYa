package com.crediya.repositorio;

import com.crediya.model.Cliente;
import com.crediya.model.Empleado;
import com.crediya.model.Identificable;
import com.crediya.model.Pago;
import com.crediya.model.Prestamo;
import com.crediya.repositorio.archivo.ConvertidorCliente;
import com.crediya.repositorio.archivo.ConvertidorEmpleado;
import com.crediya.repositorio.archivo.ConvertidorLinea;
import com.crediya.repositorio.archivo.ConvertidorPago;
import com.crediya.repositorio.archivo.ConvertidorPrestamo;
import com.crediya.repositorio.archivo.RepositorioArchivo;
import com.crediya.repositorio.mysql.ClienteMySql;
import com.crediya.repositorio.mysql.ConexionBD;
import com.crediya.repositorio.mysql.EmpleadoMySql;
import com.crediya.repositorio.mysql.PagoMySql;
import com.crediya.repositorio.mysql.PrestamoMySql;

// Patrón Factory (patrones creacionales):
// el resto del programa le pide los repositorios a esta clase y ella decide cuál crear.
// - Si hay conexión con MySQL: guarda en MySQL y además copia en los .txt
// - Si no hay conexión: trabaja solo con los .txt
public class FabricaRepositorios {

    private static final String CARPETA_DATOS = "data";

    private final boolean hayMySql;

    public FabricaRepositorios() {
        // pruebo la conexión una sola vez al arrancar
        this.hayMySql = ConexionBD.getInstancia().hayConexion();
    }

    public String descripcion() {
        if (hayMySql) {
            return "MySQL + copia en la carpeta " + CARPETA_DATOS;
        }
        return "solo archivos de texto en la carpeta " + CARPETA_DATOS + " (no se pudo conectar a MySQL)";
    }

    public Repositorio<Empleado> empleados() {
        return crear(new EmpleadoMySql(), "empleados.txt", new ConvertidorEmpleado());
    }

    public Repositorio<Cliente> clientes() {
        return crear(new ClienteMySql(), "clientes.txt", new ConvertidorCliente());
    }

    public Repositorio<Prestamo> prestamos() {
        return crear(new PrestamoMySql(), "prestamos.txt", new ConvertidorPrestamo());
    }

    public Repositorio<Pago> pagos() {
        return crear(new PagoMySql(), "pagos.txt", new ConvertidorPago());
    }

    // Método genérico para no repetir lo mismo en los cuatro métodos de arriba
    private <T extends Identificable> Repositorio<T> crear(Repositorio<T> mysql, String nombreArchivo,
                                                           ConvertidorLinea<T> convertidor) {
        Repositorio<T> archivo = new RepositorioArchivo<>(CARPETA_DATOS + "/" + nombreArchivo, convertidor);
        if (hayMySql) {
            return new RepositorioDoble<>(mysql, archivo);
        }
        return archivo;
    }
}
