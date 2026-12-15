--liquibase formatted sql

--changeset alba:1
CREATE TABLE producto (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    sku VARCHAR(50),
    nombre VARCHAR(255) NOT NULL,
    precio INT NOT NULL,
    descripcion VARCHAR(1000),
    categoria VARCHAR(100),
    imagen VARCHAR(100),
    disponibles INT NULL,
    tipo_opcion VARCHAR(50) NULL,
    opciones VARCHAR(500) NULL
) DEFAULT CHARSET=utf8mb4;

--changeset alba:2
INSERT INTO producto (sku, nombre, precio, descripcion, categoria, imagen, disponibles, tipo_opcion, opciones) VALUES
('B-024', 'Bolsa Alba Lab', 4000,
 'Bolsa ecológica de algodón medidas 40x60cm. Lavable y reutilizable. Personalizada con frase alba lab «todos tenemos una luz que hacer brillar». Tamaño ideal para el supermercado.',
 'Otros', 'bolsa_alba_lab', 5, NULL, NULL),
('N/D', 'Difusor Colgante', 7500,
 'Aromatizador de 8 ml con piedras naturales para usar en espacios reducidos como auto, closet, velador. Envase de vidrio transparente. (La forma del envase podría variar) Aromas: verbena limón, coco lavanda, alba, vainilla.',
 'Bienestar', 'difusor_colgante', NULL, 'Aroma', 'Verbena limón;Coco lavanda;Alba;Vainilla');
