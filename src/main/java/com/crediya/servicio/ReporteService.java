package com.crediya.servicio;

import com.crediya.model.Cliente;
import com.crediya.model.Empleado;
import com.crediya.model.EstadoPrestamo;
import com.crediya.model.Prestamo;
import com.crediya.repositorio.Repositorio;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

// Todos los reportes salen de aquí. Uso Stream API con lambdas:
// filter para filtrar, map/mapToDouble para transformar, sum para sumar
// y Collectors.groupingBy para agrupar.
public class ReporteService {

    private final Repositorio<Prestamo> prestamos;
    private final Repositorio<Cliente> clientes;
    private final Repositorio<Empleado> empleados;

    public ReporteService(Repositorio<Prestamo> prestamos, Repositorio<Cliente> clientes,
                          Repositorio<Empleado> empleados) {
        this.prestamos = prestamos;
        this.clientes = clientes;
        this.empleados = empleados;
    }

    // Activos = los que están PENDIENTE
    public List<Prestamo> prestamosActivos() {
        return prestamos.listar().stream()
                .filter(Prestamo::estaActivo)
                .toList();
    }

    // Vencidos = activos cuya fecha de la última cuota ya pasó
    public List<Prestamo> prestamosVencidos() {
        LocalDate hoy = LocalDate.now();
        return prestamos.listar().stream()
                .filter(prestamo -> prestamo.estaVencido(hoy))
                .sorted(Comparator.comparing(Prestamo::fechaVencimiento))
                .toList();
    }

    // Morosos: agrupo los préstamos en mora por cliente y sumo lo que cada uno tiene atrasado.
    // Devuelvo un mapa Cliente -> valor atrasado, ordenado del que más debe al que menos.
    public Map<Cliente, Double> clientesMorosos() {
        LocalDate hoy = LocalDate.now();
        Map<Integer, Double> atrasoPorCliente = prestamos.listar().stream()
                .filter(prestamo -> prestamo.estaEnMora(hoy))
                .collect(Collectors.groupingBy(Prestamo::getClienteId,
                        Collectors.summingDouble(prestamo -> prestamo.valorAtrasado(hoy))));

        // LinkedHashMap para que se conserve el orden en que voy metiendo los clientes
        Map<Cliente, Double> morosos = new LinkedHashMap<>();
        atrasoPorCliente.entrySet().stream()
                .sorted((a, b) -> Double.compare(b.getValue(), a.getValue()))
                .forEach(entrada -> clientes.buscarPorId(entrada.getKey())
                        .ifPresent(cliente -> morosos.put(cliente, entrada.getValue())));
        return morosos;
    }

    public long cantidadActivos() {
        return prestamos.listar().stream().filter(Prestamo::estaActivo).count();
    }

    public long cantidadPagados() {
        return prestamos.listar().stream()
                .filter(prestamo -> prestamo.getEstado() == EstadoPrestamo.PAGADO)
                .count();
    }

    // Plata prestada (sin intereses) que todavía está en préstamos activos
    public double capitalPrestado() {
        return prestamos.listar().stream()
                .filter(Prestamo::estaActivo)
                .mapToDouble(Prestamo::getMonto)
                .sum();
    }

    // Lo que falta por cobrar de los préstamos activos
    public double saldoPorCobrar() {
        return prestamos.listar().stream()
                .filter(Prestamo::estaActivo)
                .mapToDouble(Prestamo::getSaldoPendiente)
                .sum();
    }

    // Todo lo que han abonado los clientes en todos los préstamos
    public double totalRecaudado() {
        return prestamos.listar().stream()
                .mapToDouble(Prestamo::totalAbonado)
                .sum();
    }

    // Cuántos préstamos ha otorgado cada empleado.
    public Map<String, Long> prestamosPorEmpleado() {
        // primero armo un mapa id -> nombre para no consultar la BD por cada préstamo
        Map<Integer, String> nombres = empleados.listar().stream()
                .collect(Collectors.toMap(Empleado::getId, Empleado::getNombre));
        // TreeMap para que salgan ordenados por nombre
        return prestamos.listar().stream()
                .collect(Collectors.groupingBy(
                        prestamo -> nombres.getOrDefault(prestamo.getEmpleadoId(), "Empleado")
                                + " (#" + prestamo.getEmpleadoId() + ")",
                        TreeMap::new, Collectors.counting()));
    }
}
