package com.crediya.service;

import com.crediya.repository.Repositorios;
import com.crediya.model.Cliente;
import com.crediya.model.Empleado;
import com.crediya.model.EstadoPrestamo;
import com.crediya.model.Pago;
import com.crediya.model.Prestamo;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/** Consultas de cartera construidas con Stream API sobre los datos persistidos. */
public class ReporteService {

    private final Repositorios repositorios;
    private final Clock reloj;

    public ReporteService(Repositorios repositorios, Clock reloj) {
        this.repositorios = repositorios;
        this.reloj = reloj;
    }

    public List<Prestamo> prestamosActivos() {
        return filtrarPrestamos(Prestamo::estaActivo);
    }

    public List<Prestamo> prestamosVencidos() {
        LocalDate hoy = LocalDate.now(reloj);
        return filtrarPrestamos(prestamo -> prestamo.estaVencido(hoy));
    }

    public List<ClienteMoroso> clientesMorosos() {
        LocalDate hoy = LocalDate.now(reloj);
        Map<Integer, Cliente> clientesPorId = indexarPorId(repositorios.clientes().listarTodos(), Cliente::getId);
        Map<Integer, List<Prestamo>> enMoraPorCliente = repositorios.prestamos().listarTodos().stream()
                .filter(prestamo -> prestamo.estaEnMora(hoy))
                .collect(Collectors.groupingBy(Prestamo::getClienteId));
        return enMoraPorCliente.entrySet().stream()
                .filter(entrada -> clientesPorId.containsKey(entrada.getKey()))
                .map(entrada -> new ClienteMoroso(clientesPorId.get(entrada.getKey()),
                        entrada.getValue().size(), valorAtrasado(entrada.getValue(), hoy)))
                .sorted(Comparator.comparing(ClienteMoroso::valorAtrasado).reversed())
                .toList();
    }

    public ResumenCartera resumenCartera() {
        List<Prestamo> prestamos = repositorios.prestamos().listarTodos();
        List<Prestamo> activos = prestamos.stream().filter(Prestamo::estaActivo).toList();
        long pagados = prestamos.stream().filter(p -> p.getEstado() == EstadoPrestamo.PAGADO).count();
        BigDecimal recaudado = sumar(repositorios.pagos().listarTodos(), Pago::getMonto);
        return new ResumenCartera(activos.size(), pagados, sumar(activos, Prestamo::getMonto),
                sumar(activos, Prestamo::getSaldoPendiente), recaudado);
    }

    /** Cantidad de préstamos otorgados por cada empleado, ordenado por nombre. */
    public Map<String, Long> prestamosPorEmpleado() {
        Map<Integer, Empleado> empleadosPorId =
                indexarPorId(repositorios.empleados().listarTodos(), Empleado::getId);
        return repositorios.prestamos().listarTodos().stream()
                .collect(Collectors.groupingBy(
                        prestamo -> nombreEmpleado(empleadosPorId, prestamo.getEmpleadoId()),
                        TreeMap::new,
                        Collectors.counting()));
    }

    private List<Prestamo> filtrarPrestamos(Predicate<Prestamo> criterio) {
        return repositorios.prestamos().listarTodos().stream()
                .filter(criterio)
                .sorted(Comparator.comparing(Prestamo::fechaVencimiento))
                .toList();
    }

    private static BigDecimal valorAtrasado(List<Prestamo> prestamos, LocalDate hoy) {
        return sumar(prestamos, prestamo -> prestamo.montoExigible(hoy).subtract(prestamo.totalAbonado()));
    }

    private static <T> BigDecimal sumar(List<T> elementos, Function<T, BigDecimal> valor) {
        return elementos.stream().map(valor).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private static <T> Map<Integer, T> indexarPorId(List<T> elementos, Function<T, Integer> id) {
        return elementos.stream().collect(Collectors.toMap(id, Function.identity()));
    }

    private static String nombreEmpleado(Map<Integer, Empleado> empleados, int id) {
        Empleado empleado = empleados.get(id);
        return empleado == null ? "Empleado #" + id : empleado.getNombre() + " (#" + id + ")";
    }
}
