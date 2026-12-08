# CrediYa: gestión de préstamos y cobros

Aplicación de consola en Java para CrediYa S.A.S. Reemplaza las hojas de cálculo con las que la empresa
controlaba sus préstamos personales. Permite registrar empleados y clientes, otorgar préstamos con
cálculo automático de intereses y cuotas, registrar abonos y consultar reportes de cartera.

Los datos se guardan en **MySQL (JDBC)** y además en **archivos de texto** (`data/*.txt`). Si MySQL no
está disponible al iniciar, la aplicación sigue funcionando solo con los archivos y lo indica en la
primera línea.

## Contenido

- [Requisitos](#requisitos)
- [Puesta en marcha](#puesta-en-marcha)
- [Uso](#uso)
- [Reglas de negocio](#reglas-de-negocio)
- [Estructura del proyecto](#estructura-del-proyecto)
- [Diseño](#diseño)
- [Pruebas](#pruebas)
- [Entregables](#entregables)

## Requisitos

| Herramienta | Versión |
|---|---|
| JDK | 17 o superior (probado con 25) |
| Maven | 3.8 o superior |
| MySQL | 8.0 o superior (opcional: sin MySQL se usan solo los archivos) |

## Puesta en marcha

### 1. Crear la base de datos

```bash
mysql -u root -p < sql/crediya_db.sql
```

El script crea `crediya_db` y sus cuatro tablas. Al final trae comentado un usuario `crediya_app` con
permisos mínimos (`SELECT`, `INSERT`, `UPDATE`), recomendado en lugar de `root`.

### 2. Configurar la conexión

Por defecto la aplicación se conecta a `jdbc:mysql://localhost:3306/crediya_db` como `root` sin
contraseña. Para cambiarlo hay dos opciones:

- Copiar `config.example.properties` como `config.properties` y editarlo. Ese archivo está en
  `.gitignore`, así que la contraseña no termina en el repositorio.
- Definir variables de entorno, que tienen prioridad sobre el archivo:

| Variable | Propiedad | Ejemplo |
|---|---|---|
| `CREDIYA_DB_URL` | `db.url` | `jdbc:mysql://localhost:3306/crediya_db?connectTimeout=3000` |
| `CREDIYA_DB_USER` | `db.user` | `crediya_app` |
| `CREDIYA_DB_PASSWORD` | `db.password` | `una_clave_segura` |
| `CREDIYA_DATA_DIR` | `archivos.directorio` | `data` |

### 3. Compilar y ejecutar

```bash
mvn package
java -jar target/crediya.jar
```

`mvn package` compila, ejecuta las pruebas y genera `target/crediya.jar`, que ya incluye el conector
de MySQL.

## Uso

Todo se maneja con menús numerados; `0` vuelve al menú anterior o sale del programa.

```
=== CrediYa S.A.S. - Menú principal ===
1. Empleados
2. Clientes
3. Préstamos
4. Pagos
5. Reportes
0. Salir
```

| Módulo | Opciones |
|---|---|
| Empleados | Registrar, listar, consultar por id |
| Clientes | Registrar, listar, consultar los préstamos de un cliente |
| Préstamos | Simular, crear, listar, consultar, cambiar estado (pendiente / pagado) |
| Pagos | Registrar abono, histórico de pagos de un préstamo |
| Reportes | Préstamos activos, préstamos vencidos, clientes morosos, resumen de cartera, préstamos por empleado |

### Ejemplo: crear un préstamo

```
=== Préstamos ===
Opción: 2
Id del cliente: 1
Id del empleado que lo otorga: 1
Monto a prestar: 1000000
Interés mensual (%): 2
Número de cuotas mensuales: 10
  Total a pagar: $1.200.000,00
  Cuota mensual: $120.000,00
¿Crear el préstamo con estas condiciones? (s/n): s
[OK] Préstamo creado: #1 cliente #1 | asesor #1 | prestado $1.000.000,00 al 2% x 10 cuotas
     | total $1.200.000,00 | cuota $120.000,00 | saldo $1.200.000,00 | inicio 2026-12-07
     | vence 2027-10-07 | PENDIENTE
```

### Ejemplo: registrar un abono

```
=== Pagos ===
Opción: 1
Id del préstamo: 1
  Saldo pendiente: $1.200.000,00 | cuota: $120.000,00
Monto del abono: 120000
[OK] Abono registrado: #1 préstamo #1 | 2026-12-07 | $120.000,00
  Nuevo saldo: $1.080.000,00 | estado: PENDIENTE
```

Si el abono supera el saldo, el sistema lo rechaza y el menú sigue activo:

```
Monto del abono: 9999999
[!] El abono supera el saldo pendiente de $3.040.000,00
```

### Ejemplo: resumen de cartera

```
=== Reportes ===
Opción: 4
  Préstamos activos:  2
  Préstamos pagados:  1
  Capital prestado (activos): $3.500.000,00
  Saldo por cobrar:   $4.000.000,00
  Total recaudado:    $790.000,00
```

Los montos se escriben sin puntos de miles (`1500000`); para decimales sirve punto o coma (`1,8`).

## Reglas de negocio

- **Interés simple mensual.** `total = monto × (1 + tasa/100 × cuotas)` y `cuota = total / cuotas`,
  redondeado a 2 decimales. Ejemplo: $1.000.000 al 2 % en 10 cuotas da $1.200.000 en cuotas de $120.000.
- **Fechas.** La primera cuota vence un mes después de la fecha de inicio. El préstamo vence en
  `fecha_inicio + cuotas meses`.
- **Abonos.** Deben ser mayores que cero y no superar el saldo. Cuando el saldo llega a cero el
  préstamo pasa a `PAGADO` sin intervención manual. No se aceptan abonos a préstamos pagados.
- **Cambio manual de estado.** Pasar a `PAGADO` un préstamo con saldo equivale a condonarlo: el
  sistema pide confirmación, conserva el saldo como registro y lo saca de la cartera activa. Volver a
  `PENDIENTE` solo es posible si queda saldo.
- **Préstamo activo:** estado `PENDIENTE`.
- **Préstamo vencido:** activo y con la fecha de vencimiento ya pasada.
- **Cliente moroso:** tiene al menos un préstamo activo en el que lo abonado no alcanza a cubrir las
  cuotas que ya debían estar pagadas a la fecha. El reporte muestra el valor atrasado.
- **Documentos únicos:** no se registran dos empleados o dos clientes con el mismo documento.

Para ver los reportes de vencidos y morosos con datos recientes se puede retroceder la fecha de un
préstamo en MySQL y volver a abrir la aplicación:

```sql
UPDATE prestamos SET fecha_inicio = DATE_SUB(CURDATE(), INTERVAL 3 MONTH) WHERE id = 2;
```

## Estructura del proyecto

```
crediYa/
├── pom.xml
├── config.example.properties
├── sql/crediya_db.sql              Script de MySQL ajustado
├── data/                           Archivos de texto generados (empleados.txt, clientes.txt, ...)
├── docs/uml.md                     Diagramas UML de clases (Mermaid)
└── src/
    ├── main/java/com/crediya/
    │   ├── Main.java               Punto de entrada
    │   ├── Aplicacion.java         Arma las dependencias (raíz de composición)
    │   ├── config/                 Carga de configuración y fábrica de repositorios
    │   ├── exception/              Jerarquía de excepciones del sistema
    │   ├── model/                  Entidades y reglas del dominio
    │   ├── repository/             Contrato de persistencia y repositorio espejo
    │   │   ├── archivo/            Persistencia en archivos de texto
    │   │   └── jdbc/               Persistencia en MySQL
    │   ├── service/                Casos de uso y reportes
    │   └── ui/                     Menús y lectura de datos por consola
    └── test/java/com/crediya/      Pruebas unitarias (JUnit 5)
```

### Formato de los archivos de texto

Una línea por registro, campos separados por `|` y un encabezado comentado con `#`:

```
# id|cliente_id|empleado_id|monto|interes|cuotas|fecha_inicio|estado|monto_total|valor_cuota|saldo_pendiente
1|1|1|1000000.00|2.00|10|2026-12-07|PENDIENTE|1200000.00|120000.00|960000.00
```

Los textos no pueden contener `|` ni saltos de línea; el sistema lo valida al registrar. Cada archivo
se reescribe completo en un temporal que luego reemplaza al original, para que un fallo a mitad de la
escritura no lo deje cortado.

## Diseño

### Programación orientada a objetos

- **Herencia:** `Persona` (abstracta) es la base de `Empleado` y `Cliente`. `EntidadIdentificable`
  agrupa el manejo del id de personas, préstamos y pagos.
- **Polimorfismo:** cada persona implementa `describir()` a su manera; los menús heredan de `Menu` y
  solo definen sus opciones; `Repositorio<T>` tiene implementaciones intercambiables (archivo, JDBC,
  espejo).
- **Encapsulamiento:** el saldo de un préstamo solo cambia con `registrarAbono` o `cambiarEstado`, que
  validan las reglas. No hay setters públicos.

### SOLID

| Principio | Dónde se aplica |
|---|---|
| Responsabilidad única | Los menús solo leen y muestran; los servicios aplican reglas; los repositorios persisten. |
| Abierto/cerrado | Otro tipo de interés es una nueva `CalculadoraInteres`, sin tocar `PrestamoService`. |
| Sustitución de Liskov | Cualquier `Repositorio<T>` sirve para los servicios; las pruebas usan los de archivo. |
| Segregación de interfaces | `Repositorio<T>` solo tiene tres operaciones; `FormatoLinea<T>` solo traduce líneas. |
| Inversión de dependencias | Los servicios reciben sus repositorios y un `Clock` por constructor; `Aplicacion` los arma. |

### Patrones

| Patrón | Clase |
|---|---|
| Strategy | `CalculadoraInteres` / `InteresSimple` |
| Template Method | `RepositorioJdbc` arma el SQL; las subclases solo vinculan columnas y mapean filas |
| Builder | `Prestamo.builder()` |
| Factory | `FabricaRepositorios`, `FabricaConexiones` |
| Decorator / espejo | `RepositorioEspejo` guarda en MySQL y replica en archivo |
| Composition Root | `Aplicacion` crea e inyecta todas las dependencias |

### Lambdas y Stream API

`ReporteService` filtra con `Predicate` (`Prestamo::estaActivo`, `p -> p.estaVencido(hoy)`), agrupa
con `Collectors.groupingBy` (morosos por cliente, préstamos por empleado) y suma montos con
`map(...).reduce(BigDecimal.ZERO, BigDecimal::add)`. Los servicios también usan streams para buscar
por documento, ordenar listados e historial de pagos.

### Manejo de errores

Todas las excepciones del sistema heredan de `CrediYaException`:

- `DatosInvalidosException`: datos que no cumplen las reglas (correo mal escrito, abono excesivo).
- `RecursoNoEncontradoException`: un id que no existe.
- `OperacionNoPermitidaException`: una acción inválida para el estado actual.
- `PersistenciaException`: fallos de MySQL o de archivos, con el detalle original.

Los menús muestran el mensaje y siguen funcionando. Todas las consultas usan `PreparedStatement`, así
que los datos ingresados nunca forman parte del texto SQL. Los montos se manejan con `BigDecimal`
para evitar errores de redondeo.

## Pruebas

```bash
mvn test
```

39 pruebas cubren el cálculo de intereses, abonos y cambios de estado, mora y vencimiento,
validaciones, el repositorio de archivos, los servicios de pagos y reportes y la carga de
configuración. Los servicios se prueban sobre archivos temporales y con un reloj fijo, así que los
resultados no dependen de la fecha en que se ejecuten.

## Entregables

| Entregable | Ubicación |
|---|---|
| Código fuente organizado por paquetes | `src/main/java/com/crediya` |
| Script SQL ajustado | `sql/crediya_db.sql` |
| Archivos de texto generados | `data/empleados.txt`, `data/clientes.txt`, `data/prestamos.txt`, `data/pagos.txt` |
| Diagrama UML de clases | `docs/uml.md` |
| README | este archivo |

Cambios en el script SQL frente a la guía: columnas obligatorias (`NOT NULL`), documentos únicos,
restricciones `CHECK` para montos, tasas, cuotas, roles y estados, `pagos.monto` ampliado a
`DECIMAL(12,2)` (igual que el monto del préstamo) y tres columnas nuevas en `prestamos`:
`monto_total`, `valor_cuota` y `saldo_pendiente`. Guardar las condiciones liquidadas evita que un
cambio futuro en la fórmula altere préstamos ya otorgados.
