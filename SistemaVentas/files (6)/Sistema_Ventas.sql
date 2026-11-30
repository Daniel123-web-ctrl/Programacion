-- Sistema de ventas e inventario (tienda de ropa) - SQL Server
-- Ejecutar en VS Code (extensión SQL Server mssql) o en SSMS.

IF DB_ID('Sistema_Ventas') IS NULL CREATE DATABASE Sistema_Ventas;
GO
USE Sistema_Ventas;
GO
IF SCHEMA_ID('ropa') IS NULL EXEC('CREATE SCHEMA ropa');
GO

CREATE TABLE ropa.Empleado (
    id        INT IDENTITY PRIMARY KEY,
    nombres   NVARCHAR(100) NOT NULL,
    cargo     NVARCHAR(50)  NOT NULL,
    estado    VARCHAR(10)   NOT NULL DEFAULT 'ACTIVO' CHECK (estado IN ('ACTIVO','INACTIVO'))
);

CREATE TABLE ropa.Usuario (
    id           INT IDENTITY PRIMARY KEY,
    empleado_id  INT NOT NULL REFERENCES ropa.Empleado(id),
    login        VARCHAR(30) NOT NULL UNIQUE,
    clave_hash   VARBINARY(32) NOT NULL,
    perfil       VARCHAR(10) NOT NULL CHECK (perfil IN ('ADMIN','CAJA'))
);

CREATE TABLE ropa.Categoria (
    id      INT IDENTITY PRIMARY KEY,
    nombre  NVARCHAR(50) NOT NULL UNIQUE
);

CREATE TABLE ropa.Producto (
    id            INT IDENTITY PRIMARY KEY,
    sku           VARCHAR(20)  NOT NULL UNIQUE,
    categoria_id  INT NOT NULL REFERENCES ropa.Categoria(id),
    nombre        NVARCHAR(80) NOT NULL,
    talla         VARCHAR(10)  NOT NULL,
    color         NVARCHAR(30) NOT NULL,
    precio        DECIMAL(10,2) NOT NULL CHECK (precio >= 0),
    stock         INT NOT NULL DEFAULT 0 CHECK (stock >= 0),
    activo        BIT NOT NULL DEFAULT 1
);

CREATE TABLE ropa.Cliente (
    id         INT IDENTITY PRIMARY KEY,
    tipo_doc   VARCHAR(3)   NOT NULL CHECK (tipo_doc IN ('DNI','RUC')),
    documento  VARCHAR(11)  NOT NULL UNIQUE,
    nombre     NVARCHAR(120) NOT NULL
);

CREATE TABLE ropa.Venta (
    id                INT IDENTITY PRIMARY KEY,
    cliente_id        INT NOT NULL REFERENCES ropa.Cliente(id),
    usuario_id        INT NOT NULL REFERENCES ropa.Usuario(id),
    fecha             DATETIME2 NOT NULL DEFAULT SYSDATETIME(),
    tipo_comprobante  VARCHAR(7) NOT NULL CHECK (tipo_comprobante IN ('BOLETA','FACTURA')),
    total             DECIMAL(12,2) NOT NULL DEFAULT 0
);

CREATE TABLE ropa.DetalleVenta (
    id               INT IDENTITY PRIMARY KEY,
    venta_id         INT NOT NULL REFERENCES ropa.Venta(id),
    producto_id      INT NOT NULL REFERENCES ropa.Producto(id),
    descripcion      NVARCHAR(150) NOT NULL,   -- se conserva la descripción al vender
    cantidad         INT NOT NULL CHECK (cantidad > 0),
    precio_aplicado  DECIMAL(10,2) NOT NULL,   -- se conserva el precio al vender
    subtotal         AS (cantidad * precio_aplicado) PERSISTED
);

CREATE TABLE ropa.Movimiento (
    id           INT IDENTITY PRIMARY KEY,
    producto_id  INT NOT NULL REFERENCES ropa.Producto(id),
    tipo         VARCHAR(7) NOT NULL CHECK (tipo IN ('ENTRADA','SALIDA')),
    cantidad     INT NOT NULL CHECK (cantidad > 0),
    motivo       NVARCHAR(100) NOT NULL,
    venta_id     INT NULL REFERENCES ropa.Venta(id),
    fecha        DATETIME2 NOT NULL DEFAULT SYSDATETIME()
);
GO

-- Datos iniciales (coinciden con el caso de validación del informe)
INSERT INTO ropa.Empleado (nombres, cargo) VALUES
 (N'Administrador General', N'Gerente'),
 (N'Cajero Uno', N'Cajero');

INSERT INTO ropa.Usuario (empleado_id, login, clave_hash, perfil) VALUES
 (1, 'admin', HASHBYTES('SHA2_256', 'admin123'), 'ADMIN'),
 (2, 'caja',  HASHBYTES('SHA2_256', 'caja123'),  'CAJA');

INSERT INTO ropa.Categoria (nombre) VALUES (N'Polos'), (N'Pantalones'), (N'Casacas');

INSERT INTO ropa.Producto (sku, categoria_id, nombre, talla, color, precio, stock) VALUES
 ('POL-AZU-M', 1, N'Polo', 'M',  N'Azul',  35.00, 24),
 ('JEA-NEG-32',2, N'Jean', '32', N'Negro', 89.90, 12),
 ('CAS-GRI-L', 3, N'Casaca','L', N'Gris', 149.00,  8);

INSERT INTO ropa.Cliente (tipo_doc, documento, nombre) VALUES
 ('DNI', '12345678',   N'Cliente de prueba'),
 ('RUC', '20123456789',N'Empresa de prueba S.A.C.');
GO

-- Consultas de control
-- Inventario (unidades y valor a precio de venta)
SELECT sku, nombre, talla, color, stock, stock * precio AS valor
FROM ropa.Producto WHERE activo = 1;

-- Movimientos de una venta
-- SELECT * FROM ropa.Movimiento WHERE venta_id = 1;
