package com.crediya.model;

import com.crediya.exception.DatosInvalidosException;
import com.crediya.exception.OperacionNoPermitidaException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

public class Prestamo extends EntidadIdentificable {

    private final int clienteId;
    private final int empleadoId;
    private final CondicionesCredito condiciones;
    private final Liquidacion liquidacion;
    private final LocalDate fechaInicio;
    private EstadoPrestamo estado;
    private BigDecimal saldoPendiente;

    private Prestamo(Builder builder) {
        this.clienteId = builder.clienteId;
        this.empleadoId = builder.empleadoId;
        this.condiciones = Objects.requireNonNull(builder.condiciones, "condiciones");
        this.liquidacion = Objects.requireNonNull(builder.liquidacion, "liquidacion");
        this.fechaInicio = Objects.requireNonNull(builder.fechaInicio, "fechaInicio");
        this.estado = builder.estado;
        this.saldoPendiente = builder.saldoPendiente == null ? liquidacion.montoTotal() : builder.saldoPendiente;
        Validaciones.noNegativo(saldoPendiente, "saldo pendiente");
    }

    public static Builder builder() {
        return new Builder();
    }

    /** Descuenta un abono del saldo; al llegar a cero el préstamo queda pagado. */
    public void registrarAbono(BigDecimal monto) {
        Validaciones.positivo(monto, "monto del abono");
        if (estado == EstadoPrestamo.PAGADO) {
            throw new OperacionNoPermitidaException("El préstamo #" + getId() + " ya está pagado");
        }
        if (monto.compareTo(saldoPendiente) > 0) {
            throw new DatosInvalidosException("El abono supera el saldo pendiente de " + Dinero.formatear(saldoPendiente));
        }
        saldoPendiente = Dinero.redondear(saldoPendiente.subtract(monto));
        if (saldoPendiente.signum() == 0) {
            estado = EstadoPrestamo.PAGADO;
        }
    }

    /**
     * Cambio administrativo del estado. Cerrar con saldo equivale a condonarlo: el saldo se conserva
     * como registro y el préstamo deja de figurar en la cartera activa.
     */
    public void cambiarEstado(EstadoPrestamo nuevoEstado) {
        if (nuevoEstado == estado) {
            throw new OperacionNoPermitidaException("El préstamo ya está en estado " + estado);
        }
        if (nuevoEstado == EstadoPrestamo.PENDIENTE && saldoPendiente.signum() == 0) {
            throw new OperacionNoPermitidaException("No se puede reabrir un préstamo sin saldo pendiente");
        }
        estado = nuevoEstado;
    }

    public boolean estaActivo() {
        return estado == EstadoPrestamo.PENDIENTE;
    }

    public LocalDate fechaVencimiento() {
        return fechaInicio.plusMonths(condiciones.cuotas());
    }

    public boolean estaVencido(LocalDate hoy) {
        return estaActivo() && hoy.isAfter(fechaVencimiento());
    }

    /** En mora: lo abonado no alcanza a cubrir las cuotas que ya debían estar pagadas a la fecha. */
    public boolean estaEnMora(LocalDate hoy) {
        return estaActivo() && totalAbonado().compareTo(montoExigible(hoy)) < 0;
    }

    public int cuotasExigibles(LocalDate hoy) {
        long mesesTranscurridos = Math.max(0, ChronoUnit.MONTHS.between(fechaInicio, hoy));
        return (int) Math.min(condiciones.cuotas(), mesesTranscurridos);
    }

    public BigDecimal montoExigible(LocalDate hoy) {
        BigDecimal exigible = liquidacion.valorCuota().multiply(BigDecimal.valueOf(cuotasExigibles(hoy)));
        return exigible.min(liquidacion.montoTotal());
    }

    public BigDecimal totalAbonado() {
        return liquidacion.montoTotal().subtract(saldoPendiente);
    }

    public boolean perteneceACliente(int idCliente) {
        return clienteId == idCliente;
    }

    public int getClienteId() {
        return clienteId;
    }

    public int getEmpleadoId() {
        return empleadoId;
    }

    public CondicionesCredito getCondiciones() {
        return condiciones;
    }

    public BigDecimal getMonto() {
        return condiciones.monto();
    }

    public BigDecimal getMontoTotal() {
        return liquidacion.montoTotal();
    }

    public BigDecimal getValorCuota() {
        return liquidacion.valorCuota();
    }

    public LocalDate getFechaInicio() {
        return fechaInicio;
    }

    public EstadoPrestamo getEstado() {
        return estado;
    }

    public BigDecimal getSaldoPendiente() {
        return saldoPendiente;
    }

    public String describir() {
        return String.format("#%d cliente #%d | asesor #%d | prestado %s al %s%% x %d cuotas | total %s"
                        + " | cuota %s | saldo %s | inicio %s | vence %s | %s",
                getId(), clienteId, empleadoId, Dinero.formatear(getMonto()),
                condiciones.interesMensual().stripTrailingZeros().toPlainString(), condiciones.cuotas(),
                Dinero.formatear(getMontoTotal()), Dinero.formatear(getValorCuota()),
                Dinero.formatear(saldoPendiente), fechaInicio, fechaVencimiento(), estado);
    }

    @Override
    public String toString() {
        return describir();
    }

    public static final class Builder {

        private int id = SIN_ID;
        private int clienteId;
        private int empleadoId;
        private CondicionesCredito condiciones;
        private Liquidacion liquidacion;
        private LocalDate fechaInicio;
        private EstadoPrestamo estado = EstadoPrestamo.PENDIENTE;
        private BigDecimal saldoPendiente;

        private Builder() {
        }

        public Builder id(int id) {
            this.id = id;
            return this;
        }

        public Builder clienteId(int clienteId) {
            this.clienteId = clienteId;
            return this;
        }

        public Builder empleadoId(int empleadoId) {
            this.empleadoId = empleadoId;
            return this;
        }

        public Builder condiciones(CondicionesCredito condiciones) {
            this.condiciones = condiciones;
            return this;
        }

        public Builder liquidacion(Liquidacion liquidacion) {
            this.liquidacion = liquidacion;
            return this;
        }

        public Builder fechaInicio(LocalDate fechaInicio) {
            this.fechaInicio = fechaInicio;
            return this;
        }

        public Builder estado(EstadoPrestamo estado) {
            this.estado = estado;
            return this;
        }

        public Builder saldoPendiente(BigDecimal saldoPendiente) {
            this.saldoPendiente = saldoPendiente;
            return this;
        }

        public Prestamo build() {
            Prestamo prestamo = new Prestamo(this);
            if (id != SIN_ID) {
                prestamo.asignarId(id);
            }
            return prestamo;
        }
    }
}
