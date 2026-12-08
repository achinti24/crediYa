package com.crediya.repository;

import com.crediya.model.Cliente;
import com.crediya.model.Empleado;
import com.crediya.model.Pago;
import com.crediya.model.Prestamo;

/** Conjunto de repositorios que usa la aplicación y una descripción del modo de persistencia activo. */
public record Repositorios(
        Repositorio<Empleado> empleados,
        Repositorio<Cliente> clientes,
        Repositorio<Prestamo> prestamos,
        Repositorio<Pago> pagos,
        String modoPersistencia) {
}
