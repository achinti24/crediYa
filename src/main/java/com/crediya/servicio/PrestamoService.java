package com.crediya.servicio;

import com.crediya.excepciones.NoEncontradoException;
import com.crediya.model.CalculadoraInteres;
import com.crediya.model.Cliente;
import com.crediya.model.Empleado;
import com.crediya.model.EstadoPrestamo;
import com.crediya.model.Prestamo;
import com.crediya.repositorio.Repositorio;

import java.util.List;

public class PrestamoService {

    private final Repositorio<Prestamo> prestamos;
    private final PersonaService<Cliente> clientes;
    private final PersonaService<Empleado> empleados;
    private final CalculadoraInteres calculadora;

    // Recibo todo por el constructor (inyección de dependencias).
    // Así esta clase no decide si usa MySQL o archivos, ni qué tipo de interés.
    public PrestamoService(Repositorio<Prestamo> prestamos, PersonaService<Cliente> clientes,
                           PersonaService<Empleado> empleados, CalculadoraInteres calculadora) {
        this.prestamos = prestamos;
        this.clientes = clientes;
        this.empleados = empleados;
        this.calculadora = calculadora;
    }

    // Calcula total y cuota pero NO guarda nada, es solo para mostrarle al cliente
    public Prestamo simular(Prestamo prestamo) {
        prestamo.calcularValores(calculadora);
        return prestamo;
    }

    public Prestamo crear(Prestamo prestamo) {
        // buscar() lanza NoEncontradoException si el cliente o el empleado no existen
        clientes.buscar(prestamo.getClienteId());
        empleados.buscar(prestamo.getEmpleadoId());
        prestamo.calcularValores(calculadora);
        return prestamos.guardar(prestamo);
    }

    public Prestamo buscar(int id) {
        return prestamos.buscarPorId(id)
                .orElseThrow(() -> new NoEncontradoException("préstamo", id));
    }

    public List<Prestamo> listar() {
        return prestamos.listar();
    }

    // Préstamos de un cliente: filtro con stream por el id del cliente
    public List<Prestamo> deCliente(int clienteId) {
        clientes.buscar(clienteId); // primero confirmo que el cliente existe
        return prestamos.listar().stream()
                .filter(prestamo -> prestamo.getClienteId() == clienteId)
                .toList();
    }

    public Prestamo cambiarEstado(int prestamoId, EstadoPrestamo nuevoEstado) {
        Prestamo prestamo = buscar(prestamoId);
        prestamo.cambiarEstado(nuevoEstado);
        return prestamos.guardar(prestamo);
    }
}
