CREATE DATABASE IF NOT EXISTS bicicletas_db
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE bicicletas_db;

CREATE TABLE IF NOT EXISTS bicicleta (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    tipo VARCHAR(20) NOT NULL,
    codigo VARCHAR(40) NOT NULL UNIQUE,
    modelo VARCHAR(120) NOT NULL,
    fecha_registro DATE NOT NULL,
    marchas INT NULL,
    autonomia_km INT NULL,
    CONSTRAINT chk_bicicleta_tipo CHECK (tipo IN ('Convencional', 'Electrica')),
    CONSTRAINT chk_bicicleta_marchas CHECK (marchas IS NULL OR marchas > 0),
    CONSTRAINT chk_bicicleta_autonomia CHECK (autonomia_km IS NULL OR autonomia_km > 0)
);

-- Datos de prueba iniciales (opcionales)
INSERT INTO bicicleta (tipo, codigo, modelo, fecha_registro, marchas, autonomia_km)
VALUES
    ('Convencional', 'A-01', 'Ejemplo A', CURDATE(), 6, NULL),
    ('Electrica', 'B-02', 'Ejemplo B', CURDATE(), NULL, 45);
