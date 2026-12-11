package com.crediya.model;

import com.crediya.excepciones.DatoInvalidoException;

import java.time.LocalDate;

public class Prestamo implements Identificable {

    private static final int MAXIMO_CUOTAS = 120;
    private static final double INTERES_MAXIMO = 100;

    private int id;
    private final int clienteId;
    private final int empleadoId;
    private final double monto;
    private final double interesMensual;
    private final int cuotas;
    private final LocalDate fechaInicio;
    private EstadoPrestamo estado;

    // Estos tres se calculan con la CalculadoraInteres (o se leen del archivo / la BD)
    private double montoTotal;
    private double valorCuota;
    private double saldoPendiente;

    // El constructor es privado: la única forma de crear un préstamo es con el Builder.
    // Lo hice así porque son muchos datos y con un constructor de 11 parámetros
    // es muy fácil confundir el orden.
    private Prestamo(Builder builder) {
        this.id = builder.id;
        this.clienteId = builder.clienteId;
        this.empleadoId = builder.empleadoId;
        this.monto = Dinero.redondear(Validador.positivo(builder.monto, "monto"));
        this.interesMensual = builder.interesMensual;
        this.cuotas = builder.cuotas;
        this.fechaInicio = builder.fechaInicio;
        this.estado = builder.estado;
        this.montoTotal = builder.montoTotal;
        this.valorCuota = builder.valorCuota;
        this.saldoPendiente = builder.saldoPendiente;
        validarCondiciones();
    }

    private void validarCondiciones() {
        if (interesMensual < 0 || interesMensual > INTERES_MAXIMO) {
            throw new DatoInvalidoException("El interés mensual debe estar entre 0 y " + INTERES_MAXIMO + "%");
        }
        if (cuotas < 1 || cuotas > MAXIMO_CUOTAS) {
            throw new DatoInvalidoException("Las cuotas deben estar entre 1 y " + MAXIMO_CUOTAS);
        }
    }

    public static Builder builder() {
        return new Builder();
    }

    // Calcula el total con interés, la cuota mensual y deja el saldo igual al total.
    // Solo se usa con préstamos nuevos (al simular o al crear).
    public void calcularValores(CalculadoraInteres calculadora) {
        montoTotal = calculadora.calcularTotal(monto, interesMensual, cuotas);
        valorCuota = Dinero.redondear(montoTotal / cuotas);
        saldoPendiente = montoTotal;
    }

    // Resta un abono del saldo. Si el saldo llega a cero, el préstamo queda PAGADO solo.
    public void registrarAbono(double abono) {
        Validador.positivo(abono, "monto del abono");
        if (estado == EstadoPrestamo.PAGADO) {
            throw new DatoInvalidoException("El préstamo #" + id + " ya está pagado");
        }
        if (Dinero.redondear(abono) > saldoPendiente) {
            throw new DatoInvalidoException("El abono supera el saldo pendiente de " + Dinero.formatear(saldoPendiente));
        }
        saldoPendiente = Dinero.redondear(saldoPendiente - abono);
        if (saldoPendiente == 0) {
            estado = EstadoPrestamo.PAGADO;
        }
    }

    // Cambio de estado a mano desde el menú.
    // Si lo paso a PAGADO con saldo es como condonar la deuda: el saldo queda guardado
    // pero el préstamo ya no cuenta como activo.
    public void cambiarEstado(EstadoPrestamo nuevoEstado) {
        if (nuevoEstado == estado) {
            throw new DatoInvalidoException("El préstamo ya está en estado " + estado);
        }
        if (nuevoEstado == EstadoPrestamo.PENDIENTE && saldoPendiente == 0) {
            throw new DatoInvalidoException("No se puede volver a PENDIENTE un préstamo que no debe nada");
        }
        estado = nuevoEstado;
    }

    public boolean estaActivo() {
        return estado == EstadoPrestamo.PENDIENTE;
    }

    // La última cuota se paga "cuotas" meses después de la fecha de inicio
    public LocalDate fechaVencimiento() {
        return fechaInicio.plusMonths(cuotas);
    }

    // Vencido = todavía debe y ya pasó la fecha de la última cuota
    public boolean estaVencido(LocalDate hoy) {
        return estaActivo() && hoy.isAfter(fechaVencimiento());
    }

    // Cuenta cuántas cuotas ya se tenían que haber pagado hasta hoy.
    // La primera cuota se paga un mes después del inicio, así que voy sumando meses
    // mientras la fecha de esa cuota no sea después de hoy.
    public int cuotasQueYaDebioPagar(LocalDate hoy) {
        int cuotasVencidas = 0;
        while (cuotasVencidas < cuotas && !fechaInicio.plusMonths(cuotasVencidas + 1).isAfter(hoy)) {
            cuotasVencidas++;
        }
        return cuotasVencidas;
    }

    // Lo que el cliente debía llevar pagado a la fecha que me pasan
    public double montoQueYaDebioPagar(LocalDate hoy) {
        double esperado = valorCuota * cuotasQueYaDebioPagar(hoy);
        // por el redondeo de la cuota puede pasarse unos centavos del total, por eso el Math.min
        return Dinero.redondear(Math.min(esperado, montoTotal));
    }

    public double totalAbonado() {
        return Dinero.redondear(montoTotal - saldoPendiente);
    }

    // Lo que le falta pagar para ponerse al día
    public double valorAtrasado(LocalDate hoy) {
        return Dinero.redondear(montoQueYaDebioPagar(hoy) - totalAbonado());
    }

    // En mora = sigue activo y lo que ha abonado no alcanza para las cuotas que ya pasaron
    public boolean estaEnMora(LocalDate hoy) {
        return estaActivo() && valorAtrasado(hoy) > 0;
    }

    @Override
    public int getId() {
        return id;
    }

    @Override
    public void setId(int id) {
        this.id = id;
    }

    public int getClienteId() {
        return clienteId;
    }

    public int getEmpleadoId() {
        return empleadoId;
    }

    public double getMonto() {
        return monto;
    }

    public double getInteresMensual() {
        return interesMensual;
    }

    public int getCuotas() {
        return cuotas;
    }

    public LocalDate getFechaInicio() {
        return fechaInicio;
    }

    public EstadoPrestamo getEstado() {
        return estado;
    }

    public double getMontoTotal() {
        return montoTotal;
    }

    public double getValorCuota() {
        return valorCuota;
    }

    public double getSaldoPendiente() {
        return saldoPendiente;
    }

    @Override
    public String toString() {
        return String.format("#%d cliente #%d | empleado #%d | prestado %s al %.2f%% x %d cuotas | total %s"
                        + " | cuota %s | saldo %s | inicio %s | vence %s | %s",
                id, clienteId, empleadoId, Dinero.formatear(monto), interesMensual, cuotas,
                Dinero.formatear(montoTotal), Dinero.formatear(valorCuota), Dinero.formatear(saldoPendiente),
                fechaInicio, fechaVencimiento(), estado);
    }

    // Patrón Builder (patrones creacionales).
    // Es una clase interna que va guardando los datos uno por uno y al final con build()
    // crea el préstamo. Cada método devuelve "this" para poder encadenar:
    //   Prestamo.builder().clienteId(1).monto(500000).cuotas(5).build();
    public static class Builder {

        // Valores por defecto: un préstamo nuevo arranca hoy y PENDIENTE
        private int id;
        private int clienteId;
        private int empleadoId;
        private double monto;
        private double interesMensual;
        private int cuotas;
        private LocalDate fechaInicio = LocalDate.now();
        private EstadoPrestamo estado = EstadoPrestamo.PENDIENTE;
        private double montoTotal;
        private double valorCuota;
        private double saldoPendiente;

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

        public Builder monto(double monto) {
            this.monto = monto;
            return this;
        }

        public Builder interesMensual(double interesMensual) {
            this.interesMensual = interesMensual;
            return this;
        }

        public Builder cuotas(int cuotas) {
            this.cuotas = cuotas;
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

        // Estos tres solo los uso al leer un préstamo que ya estaba guardado
        public Builder montoTotal(double montoTotal) {
            this.montoTotal = montoTotal;
            return this;
        }

        public Builder valorCuota(double valorCuota) {
            this.valorCuota = valorCuota;
            return this;
        }

        public Builder saldoPendiente(double saldoPendiente) {
            this.saldoPendiente = saldoPendiente;
            return this;
        }

        public Prestamo build() {
            return new Prestamo(this);
        }
    }
}
