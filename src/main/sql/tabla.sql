--DROP DATABASE clientes_fx;
--CREATE DATABASE clientes_fx;

USE clientes_fx;

CREATE TABLE cliente (
    id INT PRIMARY KEY NOT NULL AUTO_INCREMENT,
    nombre VARCHAR(100) NOT NULL,
    correo VARCHAR(120) NOT NULL,
    ciudad VARCHAR(80) NOT NULL
)
