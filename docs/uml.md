# Diagrama UML de clases

GitHub muestra estos diagramas como imagen. Si los quiero exportar, pego el bloque en
[mermaid.live](https://mermaid.live).

## Modelo (paquete `model`)

```mermaid
classDiagram
    direction LR

    class Identificable {
        <<interface>>
        +getId() int
        +setId(int id)
    }
    class Persona {
        <<abstract>>
        -int id
        -String nombre
        -String documento
        -String correo
        +describir()* String
    }
    class Empleado {
        -Rol rol
        -double salario
        +describir() String
    }
    class Cliente {
        -String telefono
        +describir() String
    }
    class Rol {
        <<enumeration>>
        ASESOR
        ANALISTA
        COBRADOR
        ADMINISTRADOR
    }
    class Prestamo {
        -int id
        -int clienteId
        -int empleadoId
        -double monto
        -double interesMensual
        -int cuotas
        -LocalDate fechaInicio
        -EstadoPrestamo estado
        -double montoTotal
        -double valorCuota
        -double saldoPendiente
        +calcularValores(CalculadoraInteres)
        +registrarAbono(double)
        +cambiarEstado(EstadoPrestamo)
        +estaActivo() boolean
        +estaVencido(LocalDate) boolean
        +estaEnMora(LocalDate) boolean
        +builder()$ Builder
    }
    class Builder {
        +clienteId(int) Builder
        +monto(double) Builder
        +cuotas(int) Builder
        +build() Prestamo
    }
    class EstadoPrestamo {
        <<enumeration>>
        PENDIENTE
        PAGADO
    }
    class Pago {
        -int id
        -int prestamoId
        -LocalDate fechaPago
        -double monto
    }
    class CalculadoraInteres {
        <<interface>>
        +calcularTotal(double, double, int) double
    }
    class InteresSimple

    Identificable <|.. Persona
    Identificable <|.. Prestamo
    Identificable <|.. Pago
    Persona <|-- Empleado
    Persona <|-- Cliente
    Empleado --> Rol
    Prestamo --> EstadoPrestamo
    Prestamo +-- Builder
    Prestamo ..> CalculadoraInteres
    Prestamo ..> Cliente : clienteId
    Prestamo ..> Empleado : empleadoId
    Pago ..> Prestamo : prestamoId
    CalculadoraInteres <|.. InteresSimple
```

## Repositorios (paquete `repositorio`)

```mermaid
classDiagram
    direction TB

    class Repositorio~T~ {
        <<interface>>
        +guardar(T) T
        +buscarPorId(int) Optional~T~
        +listar() List~T~
    }
    class RepositorioArchivo~T~ {
        -File archivo
        -ConvertidorLinea~T~ convertidor
    }
    class ConvertidorLinea~T~ {
        <<interface>>
        +encabezado() String
        +aLinea(T) String
        +desdeCampos(String[]) T
    }
    class RepositorioDoble~T~ {
        -Repositorio~T~ mysql
        -Repositorio~T~ archivo
    }
    class ConexionBD {
        -ConexionBD instancia$
        +getInstancia()$ ConexionBD
        +getConexion() Connection
        +hayConexion() boolean
    }
    class FabricaRepositorios {
        +empleados() Repositorio
        +clientes() Repositorio
        +prestamos() Repositorio
        +pagos() Repositorio
    }

    Repositorio <|.. RepositorioArchivo
    Repositorio <|.. RepositorioDoble
    Repositorio <|.. EmpleadoMySql
    Repositorio <|.. ClienteMySql
    Repositorio <|.. PrestamoMySql
    Repositorio <|.. PagoMySql
    RepositorioDoble o-- Repositorio
    RepositorioArchivo --> ConvertidorLinea
    ConvertidorLinea <|.. ConvertidorEmpleado
    ConvertidorLinea <|.. ConvertidorCliente
    ConvertidorLinea <|.. ConvertidorPrestamo
    ConvertidorLinea <|.. ConvertidorPago
    EmpleadoMySql ..> ConexionBD
    ClienteMySql ..> ConexionBD
    PrestamoMySql ..> ConexionBD
    PagoMySql ..> ConexionBD
    FabricaRepositorios ..> RepositorioDoble : crea
    FabricaRepositorios ..> RepositorioArchivo : crea
```

## Servicios y menús (paquetes `servicio` y `consola`)

```mermaid
classDiagram
    direction LR

    class PersonaService~T~ {
        +registrar(T) T
        +buscar(int) T
        +listar() List~T~
    }
    class PrestamoService {
        +simular(Prestamo) Prestamo
        +crear(Prestamo) Prestamo
        +deCliente(int) List~Prestamo~
        +cambiarEstado(int, EstadoPrestamo) Prestamo
    }
    class PagoService {
        +registrarAbono(int, double) Pago
        +historial(int) List~Pago~
    }
    class ReporteService {
        +prestamosActivos() List~Prestamo~
        +prestamosVencidos() List~Prestamo~
        +clientesMorosos() Map~Cliente, Double~
        +prestamosPorEmpleado() Map~String, Long~
    }
    class Menu {
        <<abstract>>
        +iniciar()
        #mostrarOpciones()*
        #ejecutar(int)*
    }

    PrestamoService --> PersonaService
    PrestamoService --> CalculadoraInteres
    PagoService --> PrestamoService
    Menu <|-- MenuPrincipal
    Menu <|-- MenuEmpleados
    Menu <|-- MenuClientes
    Menu <|-- MenuPrestamos
    Menu <|-- MenuPagos
    Menu <|-- MenuReportes
    MenuPrincipal o-- Menu : submenús
    MenuEmpleados --> PersonaService
    MenuClientes --> PersonaService
    MenuPrestamos --> PrestamoService
    MenuPagos --> PagoService
    MenuReportes --> ReporteService
```
