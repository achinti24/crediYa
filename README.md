# CrediYa

Proyecto final del curso de Java. Es un programa de consola para CrediYa S.A.S., una empresa que da
créditos personales y llevaba todo en hojas de cálculo. Con el programa se registran empleados y
clientes, se crean préstamos (el total con interés y la cuota se calculan solos), se registran abonos
y se sacan reportes de la cartera.

Los datos se guardan en MySQL y también en archivos de texto dentro de la carpeta `data`. Si al
arrancar no hay conexión con MySQL, el programa sigue funcionando solo con los archivos y lo avisa en
la primera línea.

## Qué se necesita

- JDK 17 o más nuevo (yo lo probé con Java 25)
- Maven
- MySQL 8 (si no está, el programa usa solo los archivos)

## Cómo ejecutarlo

1. Crear la base de datos con el script:

   ```bash
   mysql -u root -p < sql/crediya_db.sql
   ```

2. Configurar la conexión. Si MySQL tiene contraseña, copiar `config.example.properties` como
   `config.properties` y poner ahí el usuario y la clave. Ese archivo está en el `.gitignore` para que
   la contraseña no se suba a GitHub. Si no existe, el programa intenta conectarse a
   `localhost:3306/crediya_db` con `root` sin contraseña.

3. Compilar y ejecutar:

   ```bash
   mvn package
   java -jar target/crediya.jar
   ```

   `mvn package` genera `target/crediya.jar`, que ya trae adentro el conector de MySQL.

## Cómo se usa

Todo funciona con menús numerados. El 0 vuelve al menú anterior (o sale, en el menú principal).

```
=== CrediYa S.A.S. - Menú principal ===
1. Empleados
2. Clientes
3. Préstamos
4. Pagos
5. Reportes
0. Salir
```

En Empleados se registran, se listan y se consultan por id. En Clientes igual, y además se pueden ver
los préstamos de un cliente. En Préstamos se puede simular un préstamo antes de crearlo, crearlo,
listarlos, consultarlos y cambiarles el estado. En Pagos se registran abonos y se ve el histórico de
pagos de un préstamo. En Reportes están los préstamos activos, los vencidos, los clientes morosos, un
resumen de la cartera y cuántos préstamos ha dado cada empleado.

Ejemplo creando un préstamo:

```
Id del cliente: 1
Id del empleado que lo otorga: 1
Monto a prestar: 1000000
Interés mensual (%): 2
Número de cuotas mensuales: 10
  Total a pagar: $1.200.000,00
  Cuota mensual: $120.000,00
¿Crear el préstamo con estas condiciones? (s/n): s
[OK] Préstamo creado: #1 cliente #1 | empleado #1 | prestado $1.000.000,00 al 2,00% x 10 cuotas | ...
```

Ejemplo registrando un abono:

```
Id del préstamo: 1
  Saldo pendiente: $1.200.000,00 | cuota: $120.000,00
Monto del abono: 120000
[OK] Abono registrado: #1 préstamo #1 | 2026-12-11 | $120.000,00
  Nuevo saldo: $1.080.000,00 | estado: PENDIENTE
```

Si el abono es más grande que lo que se debe, el programa no lo deja y el menú sigue funcionando:

```
Monto del abono: 9999999
[!] El abono supera el saldo pendiente de $3.040.000,00
```

Los montos se escriben sin puntos de miles (`1500000`). Para decimales sirve punto o coma (`1,8`).

## Reglas que usé

- El interés es simple y mensual: `total = monto * (1 + interes/100 * cuotas)` y la cuota es
  `total / cuotas`. Por ejemplo, 1.000.000 al 2% en 10 cuotas da 1.200.000, en cuotas de 120.000.
- La primera cuota se paga un mes después de crear el préstamo y la última `cuotas` meses después.
- Cuando el saldo llega a cero, el préstamo pasa a PAGADO solo.
- Si se marca como PAGADO a mano un préstamo que todavía debe, el programa pide confirmación porque
  eso es condonar la deuda. El saldo queda guardado, pero el préstamo deja de contar como activo.
- Préstamo activo: el que está PENDIENTE.
- Préstamo vencido: activo y con la fecha de la última cuota ya pasada.
- Cliente moroso: tiene un préstamo activo donde lo que ha abonado no alcanza para las cuotas que ya
  tenía que haber pagado. El reporte muestra cuánto tiene atrasado.
- No se pueden registrar dos empleados ni dos clientes con el mismo documento.

Como los préstamos de ejemplo se crean con la fecha de hoy, los reportes de vencidos y morosos salen
vacíos. Para probarlos se puede cambiar la fecha de un préstamo en MySQL y volver a abrir el programa:

```sql
UPDATE prestamos SET fecha_inicio = DATE_SUB(CURDATE(), INTERVAL 3 MONTH) WHERE id = 2;
```

## Cómo está organizado

```
crediYa/
├── pom.xml
├── config.example.properties
├── sql/crediya_db.sql         script de la base de datos
├── data/                      archivos .txt que genera el programa
├── docs/uml.md                diagramas de clases
└── src/main/java/com/crediya/
    ├── Main.java              crea todos los objetos y abre el menú
    ├── model/                 las clases del negocio (Persona, Empleado, Cliente, Prestamo, Pago...)
    ├── excepciones/           mis excepciones
    ├── repositorio/           guardar y leer datos
    │   ├── archivo/           en archivos de texto
    │   └── mysql/             en MySQL con JDBC
    ├── servicio/              la lógica: registrar, crear préstamos, abonos y reportes
    └── consola/               los menús y la lectura del teclado
```

Los archivos de texto tienen un registro por línea con los campos separados por `|`, y una primera
línea con `#` que dice qué es cada columna:

```
# id|cliente_id|empleado_id|monto|interes|cuotas|fecha_inicio|estado|monto_total|valor_cuota|saldo_pendiente
1|1|1|1000000.00|2.00|10|2026-12-11|PENDIENTE|1200000.00|120000.00|960000.00
```

Por eso el programa no deja escribir `|` en los nombres ni en los demás textos.

## Temas del curso que usé

Módulo 1, fundamentos: variables, operadores, `if`, `switch` en todos los menús, ciclos `do-while`,
`while` y `for`, y conversiones de texto a número (`Integer.parseInt`, `Double.parseDouble`,
`String.format`).

Módulo 2, POO y estructuras de datos:
- Encapsulamiento: atributos privados con getters; el saldo de un préstamo solo cambia con
  `registrarAbono` o `cambiarEstado`.
- Herencia y polimorfismo: `Persona` es abstracta y de ella heredan `Empleado` y `Cliente`, cada uno
  con su propio `describir()`. Los menús heredan de `Menu`.
- Clases genéricas: `Repositorio<T>`, `RepositorioArchivo<T>` y `PersonaService<T>`.
- Mapas en los reportes, enums para `Rol` y `EstadoPrestamo`, y una jerarquía de excepciones propia
  (`CrediYaException` y sus hijas).

Módulo 3, principios y patrones:
- SOLID: cada capa tiene su trabajo (menús, servicios, repositorios). Los servicios reciben sus
  dependencias por constructor y trabajan con interfaces. Para un nuevo tipo de interés basta crear
  otra `CalculadoraInteres`.
- Patrones creacionales: Builder en `Prestamo`, Singleton en `ConexionBD` y Factory en
  `FabricaRepositorios`.
- Patrón estructural: `RepositorioDoble` envuelve el repositorio de MySQL y el de archivos para
  guardar en los dos.
- Patrones de comportamiento: Strategy en `CalculadoraInteres` y Template Method en `Menu`.

Módulo 4, concurrencia: `ConexionBD.getInstancia()` es `synchronized` para que dos hilos no creen dos
instancias del Singleton.

Módulo 5, persistencia: `BufferedReader` y `BufferedWriter` para los `.txt`, y JDBC con
`PreparedStatement` para MySQL. Uso siempre `?` en las consultas para que lo que escribe el usuario no
se pueda meter en el SQL.

Módulo 6, lambdas y Stream API: los reportes usan `filter`, `mapToDouble`, `sum`, `count`, `sorted` y
`Collectors.groupingBy`. También hay lambdas en `orElseThrow`, `forEach` y en los comparadores.

## Cambios al script SQL

Partí del script guía y le agregué:
- `NOT NULL` en los campos obligatorios y `UNIQUE` en los documentos.
- `CHECK` para que no entren montos negativos, cuotas fuera de rango, roles o estados inválidos.
- Tres columnas en `prestamos`: `monto_total`, `valor_cuota` y `saldo_pendiente`. Así cada préstamo
  guarda lo que se pactó y lo que falta por pagar.
- `pagos.monto` como `DECIMAL(12,2)`, igual que el monto de los préstamos.
- Al final, comentado, un usuario `crediya_app` con solo los permisos que necesita el programa.
