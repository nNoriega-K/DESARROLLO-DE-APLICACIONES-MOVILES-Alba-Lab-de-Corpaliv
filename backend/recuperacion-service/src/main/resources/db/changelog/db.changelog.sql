--liquibase formatted sql

--changeset alba:1
-- Codigos para recuperar la contrasena. Se guarda el HASH del codigo (SHA-256), nunca el codigo.
CREATE TABLE codigo_recuperacion (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    email VARCHAR(255) NOT NULL,
    codigo_hash VARCHAR(64) NOT NULL,
    creado_en BIGINT NOT NULL,
    expira_en BIGINT NOT NULL,
    intentos INT NOT NULL DEFAULT 0,
    usado BOOLEAN NOT NULL DEFAULT FALSE
) DEFAULT CHARSET=utf8mb4;

--changeset alba:2
CREATE INDEX idx_codigo_email ON codigo_recuperacion (email);
