# Diagrama UML de clases

GitHub dibuja estos diagramas automáticamente. Para exportarlos como imagen se puede pegar el bloque en
[mermaid.live](https://mermaid.live).

## Dominio (`com.crediya.model`)

```mermaid
classDiagram
    direction LR

    class Identificable {
        <<interface>>
        +getId() int
        +asignarId(int id)
        +esNueva() boolean
    }
    class EntidadIdentificable {
        <<abstract>>
        -int id
    }
    class Persona {
        <<abstract>>
        -DatosPersona datos
        +getNombre() String
        +getDocumento() String
        +getCorreo() String
        +tieneDocumento(String) boolean
        +describir()* String
    }
    class DatosPersona {
        <<record>>
        nombre
        documento
        correo
    }
    class Empleado {
        -Rol rol
        -BigDecimal salario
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
        -int clienteId
        -int empleadoId
        -LocalDate fechaInicio
        -EstadoPrestamo estado
        -BigDecimal saldoPendiente
        +registrarAbono(BigDecimal)
        +cambiarEstado(EstadoPrestamo)
        +estaActivo() boolean
        +estaVencido(LocalDate) boolean
        +estaEnMora(LocalDate) boolean
        +fechaVencimiento() LocalDate
        +totalAbonado() BigDecimal
        +builder()$ Builder
    }
    class CondicionesCredito {
        <<record>>
        monto
        interesMensual
        cuotas
    }
    class Liquidacion {
        <<record>>
        montoTotal
        valorCuota
    }
    class EstadoPrestamo {
        <<enumeration>>
        PENDIENTE
        PAGADO
    }
    class Pago {
        -int prestamoId
        -LocalDate fechaPago
        -BigDecimal monto
    }
    class CalculadoraInteres {
        <<interface>>
        +liquidar(CondicionesCredito) Liquidacion
    }
    class InteresSimple

    Identificable <|.. EntidadIdentificable
    EntidadIdentificable <|-- Persona
    EntidadIdentificable <|-- Prestamo
    EntidadIdentificable <|-- Pago
    Persona <|-- Empleado
    Persona <|-- Cliente
    Persona *-- DatosPersona
    Empleado --> Rol
    Prestamo *-- CondicionesCredito
    Prestamo *-- Liquidacion
    Prestamo --> EstadoPrestamo
    Prestamo ..> Cliente : clienteId
    Prestamo ..> Empleado : empleadoId
    Pago ..> Prestamo : prestamoId
    CalculadoraInteres <|.. InteresSimple
    CalculadoraInteres ..> Liquidacion
```

## Persistencia (`com.crediya.repository`)

```mermaid
classDiagram
    direction TB

    class Repositorio~T~ {
        <<interface>>
        +guardar(T) T
        +buscarPorId(int) Optional~T~
        +listarTodos() List~T~
    }
    class RepositorioArchivo~T~ {
        -Path archivo
        -FormatoLinea~T~ formato
    }
    class FormatoLinea~T~ {
        <<interface>>
        +columnas() List~String~
        +aCampos(T) List~String~
        +desdeCampos(String[]) T
    }
    class RepositorioJdbc~T~ {
        <<abstract>>
        -FabricaConexiones conexiones
        -String tabla
        #vincular(PreparedStatement, T)*
        #mapear(ResultSet)* T
    }
    class RepositorioEspejo~T~ {
        -Repositorio~T~ principal
        -Repositorio~T~ copia
    }
    class FabricaConexiones {
        +abrir() Connection
        +estaDisponible() boolean
    }
    class FabricaRepositorios {
        +crear(ConfiguracionApp)$ Repositorios
        +soloArchivos(Path)$ Repositorios
    }

    Repositorio <|.. RepositorioArchivo
    Repositorio <|.. RepositorioJdbc
    Repositorio <|.. RepositorioEspejo
    RepositorioEspejo o-- Repositorio : principal y copia
    RepositorioArchivo --> FormatoLinea
    FormatoLinea <|.. FormatoEmpleado
    FormatoLinea <|.. FormatoCliente
    FormatoLinea <|.. FormatoPrestamo
    FormatoLinea <|.. FormatoPago
    RepositorioJdbc <|-- EmpleadoJdbc
    RepositorioJdbc <|-- ClienteJdbc
    RepositorioJdbc <|-- PrestamoJdbc
    RepositorioJdbc <|-- PagoJdbc
    RepositorioJdbc --> FabricaConexiones
    FabricaRepositorios ..> RepositorioEspejo : crea
```

## Servicios y consola (`com.crediya.service`, `com.crediya.ui`)

```mermaid
classDiagram
    direction LR

    class ServicioPersonas~T~ {
        +registrar(T) T
        +buscar(int) T
        +listar() List~T~
    }
    class PrestamoService {
        +simular(CondicionesCredito) Liquidacion
        +otorgar(SolicitudPrestamo) Prestamo
        +deCliente(int) List~Prestamo~
        +cambiarEstado(int, EstadoPrestamo) Prestamo
    }
    class PagoService {
        +registrarAbono(int, BigDecimal) Pago
        +historial(int) List~Pago~
    }
    class ReporteService {
        +prestamosActivos() List~Prestamo~
        +prestamosVencidos() List~Prestamo~
        +clientesMorosos() List~ClienteMoroso~
        +resumenCartera() ResumenCartera
        +prestamosPorEmpleado() Map
    }
    class Menu {
        <<abstract>>
        #opciones()* List~OpcionMenu~
        +abrir()
    }

    PrestamoService --> ServicioPersonas
    PrestamoService --> CalculadoraInteres
    PagoService --> PrestamoService
    Menu <|-- MenuPrincipal
    Menu <|-- MenuEmpleados
    Menu <|-- MenuClientes
    Menu <|-- MenuPrestamos
    Menu <|-- MenuPagos
    Menu <|-- MenuReportes
    MenuPrincipal o-- Menu : módulos
    MenuEmpleados --> ServicioPersonas
    MenuClientes --> ServicioPersonas
    MenuPrestamos --> PrestamoService
    MenuPagos --> PagoService
    MenuReportes --> ReporteService
```
