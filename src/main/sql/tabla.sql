DROP DATABASE IF EXISTS gamesfactoryfx;
CREATE DATABASE gamesfactoryfx;
USE gamesfactoryfx;

DROP TABLE IF EXISTS plataforma;
DROP TABLE IF EXISTS producto;
DROP TABLE IF EXISTS consola;
DROP TABLE IF EXISTS juego;
DROP TABLE IF EXISTS accesorio;

DROP TABLE IF EXISTS cliente;

DROP TABLE IF EXISTS compra;

-- Plataforma compatible del producto (Solo aplica a accesorios y juegos)
CREATE TABLE plataforma
(
    id INT PRIMARY KEY AUTO_INCREMENT,
    nombre VARCHAR(30) NOT NULL
);

-- Producto
CREATE TABLE producto
(
    id INT PRIMARY KEY AUTO_INCREMENT,
    id_tipo INT NOT NULL,
    nombre VARCHAR(100) NOT NULL,
    sku VARCHAR(12) NOT NULL,
    precio_base INT NOT NULL,
    stock INT NOT NULL,
    estado VARCHAR(20) NOT NULL,
    usado BOOLEAN DEFAULT FALSE,
    edicion_especial BOOLEAN DEFAULT FALSE,

    CONSTRAINT CHK_PRODUCTO_ESTADO CHECK
        (estado IN ('Disponible', 'Agotado')),

    CONSTRAINT CHK_PRODUCTO_STOCK CHECK (stock >= 0)
);

-- Cliente
CREATE TABLE cliente
(
    id INT PRIMARY KEY NOT NULL AUTO_INCREMENT,
    rut VARCHAR(10) NOT NULL,
    dv_rut CHAR(1) NOT NULL,
    nombre VARCHAR(100) NOT NULL,
    correo VARCHAR(120) NOT NULL,
    telefono NUMERIC(9) NOT NULL,
    direccion VARCHAR(150) NOT NULL,

    CONSTRAINT UQ_CLIENTE_RUT UNIQUE (rut)
);

-- ============
-- TABLAS HIJAS
-- ============

-- Consola
CREATE TABLE consola
(
    id INT PRIMARY KEY,
    CONSTRAINT FK_CONSOLA_PRODUCTO
        FOREIGN KEY (id)
            REFERENCES producto(id)
            ON DELETE CASCADE
);

-- Juego
CREATE TABLE juego
(
    id INT PRIMARY KEY,
    plataforma_id INT NOT NULL,

    CONSTRAINT FK_JUEGO_PRODUCTO
        FOREIGN KEY (id)
            REFERENCES producto(id)
            ON DELETE CASCADE,

    CONSTRAINT FK_JUEGO_PLATAFORMA
        FOREIGN KEY (plataforma_id)
            REFERENCES plataforma(id)
            ON DELETE RESTRICT
);

-- Accesorios
CREATE TABLE accesorio
(
    id INT PRIMARY KEY,
    plataforma_id INT NOT NULL,

    CONSTRAINT FK_ACCESORIO_PRODUCTO
        FOREIGN KEY (id)
            REFERENCES producto(id)
            ON DELETE CASCADE,

    CONSTRAINT FK_ACCESORIO_PLATAFORMA
        FOREIGN KEY (plataforma_id)
            REFERENCES plataforma(id)
            ON DELETE RESTRICT
);

-- Pedido
CREATE TABLE pedido
(
    id INT PRIMARY KEY AUTO_INCREMENT,
    cliente_id INT NOT NULL,
    fecha_pedido DATETIME DEFAULT CURRENT_TIMESTAMP,
    estado VARCHAR(30) DEFAULT 'Pendiente', -- Ej: Pendiente, Pagado, Enviado, Cancelado
    total INT NOT NULL DEFAULT 0,

    CONSTRAINT FK_PEDIDO_CLIENTE
        FOREIGN KEY (cliente_id)
            REFERENCES cliente(id)
            ON DELETE CASCADE,

    CONSTRAINT CHK_PEDIDO_ESTADO CHECK
        (pedido IN ('Procesando', 'En espera', 'Confirmado', 'Listo para retiro', 'Cancelado'));
);

-- Detalle Pedido
CREATE TABLE detalle_pedido
(
    id INT PRIMARY KEY AUTO_INCREMENT,
    pedido_id INT NOT NULL,
    producto_id INT NOT NULL,
    cantidad INT NOT NULL DEFAULT 1,
    precio_unitario INT NOT NULL,

    CONSTRAINT FK_DETALLE_PEDIDO
        FOREIGN KEY (pedido_id)
            REFERENCES pedido(id)
            ON DELETE CASCADE,

    CONSTRAINT FK_DETALLE_PRODUCTO
        FOREIGN KEY (producto_id)
            REFERENCES producto(id)
            ON DELETE RESTRICT
);

-- ===========
-- RELACIONES
-- ===========


-- ==
-- INSERCIONES
--

INSERT INTO plataforma (id, nombre)
VALUES
    -- PLAYSTATION
    (1, 'PlayStation 1'),
    (2, 'PlayStation 2'),
    (3, 'PlayStation 3'),
    (4, 'PlayStation 4'),
    (5, 'PlayStation 5'),

    -- XBOX
    (6, 'Xbox 360'),
    (7, 'Xbox One'),
    (8, 'Xbox Series X/S');

-- NINTENDO NOS DEMANDO


-- VALORES DE PRUEBA
INSERT INTO producto (id, id_tipo, sku, nombre, precio_base)
VALUES
    -- PLAYSTATION
    (1, 1, 'CON-000', 'PlayStation 1', 40000),
    (2, 1, 'CON-001', 'PlayStation 2', 60000),
    (3, 1, 'CON-002', 'PlayStation 3', 120000),
    (4, 1, 'CON-003', 'PlayStation 4', 200000),
    (5, 1, 'CON-004', 'PlayStation 5', 900000),

    -- XBOX
    (6, 1, 'CON-005', 'Xbox 360', 60000),
    (7, 1, 'CON-006', 'Xbox One', 100000),
    (8, 1,'CON-007', 'Xbox Series S', 350000),
    (9, 1,'CON-008', 'Xbox Series X', 800000);

-- Inserta los valores de prueba en consola
INSERT INTO consola (id)
SELECT id
FROM producto
WHERE id_tipo = 1;

-- INSERT INTO consola
-- NINTENDO NOS DEMANDO X2




