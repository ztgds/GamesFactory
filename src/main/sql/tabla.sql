DROP DATABASE gamesfactoryfx;
CREATE DATABASE gamesfactoryfx;
USE gamesfactoryfx;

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
    sku VARCHAR(12) NOT NULL,
    nombre VARCHAR(100) NOT NULL,
    precio_base INT NOT NULL
);

-- Cliente
CREATE TABLE cliente
(
     id INT PRIMARY KEY NOT NULL AUTO_INCREMENT,
     rut INT NOT NULL,
     dv_rut INT NOT NULL,
     nombre VARCHAR(100) NOT NULL,
     correo VARCHAR(120) NOT NULL,
     telefono NUMERIC(9) NOT NULL,
     direccion VARCHAR(150) NOT NULL
);

-- ============
-- TABLAS HIJAS
-- ============

-- Consola
CREATE TABLE consola
(
    id INT PRIMARY KEY,
    CONSTRAINT FK_CONSOLA_PRODUCTO
            FOREIGN KEY id
            REFERENCES producto(id)
            ON DELETE CASCADE
);

-- Juego
CREATE TABLE juego
(
    id INT PRIMARY KEY
    plataforma

    CONSTRAINT FK_JUEGO_PRODUCTO
        FOREIGN KEY id
        REFERENCES producto(id)
        ON DELETE CASCADE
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
    (1, "PlayStation 1"),
    (2, "PlayStation 2"),
    (3, "PlayStation 3"),
    (4, "PlayStation 4"),
    (5, "PlayStation 5"),

    -- XBOX
    (6, "Xbox 360"),
    (7, "Xbox One"),
    (8, "Xbox Series X/S")

    -- NINTENDO NOS DEMANDO


-- VALORES DE PRUEBA NO FINALES
-- BORRAR EN RELEASE PORFA
INSERT INTO consola (id, sku, nombre, precio_base)
VALUES
    -- PLAYSTATION
    (1, "CON-000", "PlayStation 1", 40000),
    (2, "CON-001", "PlayStation 2", 60000),
    (3, "CON-002", "PlayStation 3", 120000),
    (4, "CON-003", "PlayStation 4", 200000),
    (5, "CON-004", "PlayStation 5", 900000),

    -- XBOX
    (6, "CON-005", "Xbox 360", 60000),
    (7, "CON-006", "Xbox One", 100000),
    (8, "CON-007", "Xbox Series S", 350000),
    (9, "CON-008", "Xbox Series X", 800000)

    -- NINTENDO NOS DEMANDO X2




