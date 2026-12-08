package com.crediya.service;

import com.crediya.exception.RecursoNoEncontradoException;
import com.crediya.model.CalculadoraInteres;
import com.crediya.model.Cliente;
import com.crediya.model.CondicionesCredito;
import com.crediya.model.Empleado;
import com.crediya.model.EstadoPrestamo;
import com.crediya.model.Liquidacion;
import com.crediya.model.Prestamo;
import com.crediya.repository.Repositorio;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

public class PrestamoService {

    private final Repositorio<Prestamo> prestamos;
    private final ServicioPersonas<Cliente> clientes;
    private final ServicioPersonas<Empleado> empleados;
    private final CalculadoraInteres calculadora;
    private final Clock reloj;

    public PrestamoService(Repositorio<Prestamo> prestamos, ServicioPersonas<Cliente> clientes,
                           ServicioPersonas<Empleado> empleados, CalculadoraInteres calculadora, Clock reloj) {
        this.prestamos = prestamos;
        this.clientes = clientes;
        this.empleados = empleados;
        this.calculadora = calculadora;
        this.reloj = reloj;
    }

    public Liquidacion simular(CondicionesCredito condiciones) {
        return calculadora.liquidar(condiciones);
    }

    public Prestamo otorgar(SolicitudPrestamo solicitud) {
        Cliente cliente = clientes.buscar(solicitud.clienteId());
        Empleado empleado = empleados.buscar(solicitud.empleadoId());
        Prestamo prestamo = Prestamo.builder()
                .clienteId(cliente.getId())
                .empleadoId(empleado.getId())
                .condiciones(solicitud.condiciones())
                .liquidacion(simular(solicitud.condiciones()))
                .fechaInicio(LocalDate.now(reloj))
                .build();
        return prestamos.guardar(prestamo);
    }

    public Prestamo buscar(int id) {
        return prestamos.buscarPorId(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("préstamo", id));
    }

    public List<Prestamo> listar() {
        return prestamos.listarTodos();
    }

    public List<Prestamo> deCliente(int clienteId) {
        clientes.buscar(clienteId);
        return prestamos.listarTodos().stream()
                .filter(prestamo -> prestamo.perteneceACliente(clienteId))
                .toList();
    }

    public Prestamo cambiarEstado(int prestamoId, EstadoPrestamo nuevoEstado) {
        Prestamo prestamo = buscar(prestamoId);
        prestamo.cambiarEstado(nuevoEstado);
        return prestamos.guardar(prestamo);
    }
}
