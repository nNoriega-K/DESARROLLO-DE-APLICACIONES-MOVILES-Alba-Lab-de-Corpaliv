--liquibase formatted sql

--changeset alba:1
CREATE TABLE donacion (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    usuario VARCHAR(255) NOT NULL,
    nombre VARCHAR(100) NOT NULL,
    correo VARCHAR(150) NOT NULL,
    monto INT NOT NULL,
    ubicacion VARCHAR(100) NOT NULL,
    fecha_cargo BIGINT NOT NULL,
    creada_en BIGINT NOT NULL,
    estado VARCHAR(30) NOT NULL
) DEFAULT CHARSET=utf8mb4;

--changeset alba:2
CREATE INDEX idx_donacion_usuario ON donacion (usuario);
