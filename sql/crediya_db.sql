-- Script de base de datos de CrediYa S.A.S. (MySQL 8+)
-- Cambios frente al script guía:
--   * NOT NULL en los datos obligatorios y UNIQUE en los documentos.
--   * CHECK para montos, tasas, cuotas y estados válidos.
--   * prestamos guarda monto_total, valor_cuota y saldo_pendiente: las condiciones pactadas
--     no cambian aunque cambie la fórmula de interés, y el saldo se actualiza con cada abono.
--   * Índices para los filtros de los reportes (estado, cliente, préstamo de cada pago).
--   * Usuario de aplicación con permisos mínimos (opcional, al final).

CREATE DATABASE IF NOT EXISTS crediya_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_spanish_ci;

USE crediya_db;

CREATE TABLE IF NOT EXISTS empleados (
    id        INT AUTO_INCREMENT PRIMARY KEY,
    nombre    VARCHAR(80)   NOT NULL,
    documento VARCHAR(30)   NOT NULL,
    rol       VARCHAR(30)   NOT NULL,
    correo    VARCHAR(80)   NOT NULL,
    salario   DECIMAL(10,2) NOT NULL,
    CONSTRAINT uq_empleados_documento UNIQUE (documento),
    CONSTRAINT ck_empleados_rol CHECK (rol IN ('ASESOR', 'ANALISTA', 'COBRADOR', 'ADMINISTRADOR')),
    CONSTRAINT ck_empleados_salario CHECK (salario > 0)
);

CREATE TABLE IF NOT EXISTS clientes (
    id        INT AUTO_INCREMENT PRIMARY KEY,
    nombre    VARCHAR(80) NOT NULL,
    documento VARCHAR(30) NOT NULL,
    correo    VARCHAR(80) NOT NULL,
    telefono  VARCHAR(20) NOT NULL,
    CONSTRAINT uq_clientes_documento UNIQUE (documento)
);

CREATE TABLE IF NOT EXISTS prestamos (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    cliente_id      INT           NOT NULL,
    empleado_id     INT           NOT NULL,
    monto           DECIMAL(12,2) NOT NULL,
    interes         DECIMAL(5,2)  NOT NULL COMMENT 'Tasa de interés mensual en porcentaje',
    cuotas          INT           NOT NULL,
    fecha_inicio    DATE          NOT NULL,
    estado          VARCHAR(20)   NOT NULL DEFAULT 'PENDIENTE',
    monto_total     DECIMAL(12,2) NOT NULL,
    valor_cuota     DECIMAL(12,2) NOT NULL,
    saldo_pendiente DECIMAL(12,2) NOT NULL,
    CONSTRAINT fk_prestamos_cliente FOREIGN KEY (cliente_id) REFERENCES clientes (id),
    CONSTRAINT fk_prestamos_empleado FOREIGN KEY (empleado_id) REFERENCES empleados (id),
    CONSTRAINT ck_prestamos_monto CHECK (monto > 0),
    CONSTRAINT ck_prestamos_interes CHECK (interes BETWEEN 0 AND 100),
    CONSTRAINT ck_prestamos_cuotas CHECK (cuotas BETWEEN 1 AND 120),
    CONSTRAINT ck_prestamos_estado CHECK (estado IN ('PENDIENTE', 'PAGADO')),
    CONSTRAINT ck_prestamos_saldo CHECK (saldo_pendiente BETWEEN 0 AND monto_total),
    INDEX idx_prestamos_estado (estado)
);

CREATE TABLE IF NOT EXISTS pagos (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    prestamo_id INT           NOT NULL,
    fecha_pago  DATE          NOT NULL,
    monto       DECIMAL(12,2) NOT NULL,
    CONSTRAINT fk_pagos_prestamo FOREIGN KEY (prestamo_id) REFERENCES prestamos (id),
    CONSTRAINT ck_pagos_monto CHECK (monto > 0)
);

-- Usuario de la aplicación con solo los permisos que necesita (sin DELETE ni DDL).
-- Cambie la contraseña antes de ejecutarlo y úsela en config.properties.
-- CREATE USER IF NOT EXISTS 'crediya_app'@'localhost' IDENTIFIED BY 'cambie_esta_clave';
-- GRANT SELECT, INSERT, UPDATE ON crediya_db.* TO 'crediya_app'@'localhost';
