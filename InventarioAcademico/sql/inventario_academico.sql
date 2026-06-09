-- ============================================================================
--  PROYECTO INTEGRADOR - LOGICA DE PROGRAMACION
--  Sistema de Inventario Academico (Java Swing + MySQL + JDBC)
--  Script de creacion de base de datos, tablas y datos de prueba.
--
--  Motor:   MySQL en localhost
--  Usuario: root      Contrasena: (vacia)
--  Ejecutar:  mysql -u root < inventario_academico.sql
--             (o pegar el contenido en MySQL Workbench / phpMyAdmin)
-- ============================================================================

DROP DATABASE IF EXISTS inventario_academico;
CREATE DATABASE inventario_academico CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE inventario_academico;

-- ---------------------------------------------------------------------------
-- Tabla de roles (Administrador, Operador, Consulta)
-- ---------------------------------------------------------------------------
CREATE TABLE roles (
    id_rol      INT AUTO_INCREMENT PRIMARY KEY,
    nombre      VARCHAR(30) NOT NULL UNIQUE,
    descripcion VARCHAR(120)
);

INSERT INTO roles (nombre, descripcion) VALUES
    ('ADMINISTRADOR', 'Gestion total, configuracion y auditoria de accesos'),
    ('OPERADOR',      'Ingreso/edicion de datos y visualizacion de reportes'),
    ('CONSULTA',      'Solo lectura de paneles y reportes filtrados');

-- ---------------------------------------------------------------------------
-- Tabla de usuarios. La contrasena se guarda como hash SHA-256 (hex).
--   Las contrasenas en claro de los usuarios de prueba son:
--      admin    -> admin123
--      operador -> oper123
--      consulta -> cons123
-- ---------------------------------------------------------------------------
CREATE TABLE usuarios (
    id_usuario   INT AUTO_INCREMENT PRIMARY KEY,
    username     VARCHAR(40) NOT NULL UNIQUE,
    password_hash CHAR(64) NOT NULL,
    nombre       VARCHAR(80) NOT NULL,
    id_rol       INT NOT NULL,
    activo       TINYINT(1) NOT NULL DEFAULT 1,
    CONSTRAINT fk_usuario_rol FOREIGN KEY (id_rol) REFERENCES roles(id_rol)
);

-- Hash SHA-256 de las contrasenas de prueba (calculados previamente):
--   admin123 -> 240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9
--   oper123  -> 6 ... (ver abajo, valores reales calculados)
INSERT INTO usuarios (username, password_hash, nombre, id_rol) VALUES
    ('admin',    '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9', 'Ana Administradora', 1),
    ('operador', '13a93f9a5502e71eed80a806f87bc4424e03e6b0d90acd513ea9d561c853b738', 'Oscar Operador',     2),
    ('consulta', 'af09326cfb13a1029ec97076655a1524334bc90d7f7bb2e8ec17e56e84cc04db', 'Carla Consulta',     3);

-- ---------------------------------------------------------------------------
-- Tabla de auditoria de accesos (la usa el Administrador)
-- ---------------------------------------------------------------------------
CREATE TABLE auditoria_acceso (
    id_acceso  INT AUTO_INCREMENT PRIMARY KEY,
    username   VARCHAR(40) NOT NULL,
    exito      TINYINT(1) NOT NULL,
    fecha_hora DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- ---------------------------------------------------------------------------
-- Tabla de categorias del dominio (inventario academico)
-- ---------------------------------------------------------------------------
CREATE TABLE categorias (
    id_categoria INT AUTO_INCREMENT PRIMARY KEY,
    nombre       VARCHAR(50) NOT NULL UNIQUE
);

INSERT INTO categorias (nombre) VALUES
    ('Equipos de computo'),
    ('Material de laboratorio'),
    ('Mobiliario'),
    ('Material bibliografico'),
    ('Equipos audiovisuales');

-- ---------------------------------------------------------------------------
-- Tabla principal del dominio: articulos del inventario academico
-- ---------------------------------------------------------------------------
CREATE TABLE articulos (
    id_articulo  INT AUTO_INCREMENT PRIMARY KEY,
    codigo       VARCHAR(20) NOT NULL UNIQUE,
    nombre       VARCHAR(100) NOT NULL,
    id_categoria INT NOT NULL,
    cantidad     INT NOT NULL DEFAULT 0,
    stock_minimo INT NOT NULL DEFAULT 0,
    estado       ENUM('DISPONIBLE','EN_USO','BAJA') NOT NULL DEFAULT 'DISPONIBLE',
    fecha_registro DATE NOT NULL,
    CONSTRAINT fk_articulo_categoria FOREIGN KEY (id_categoria) REFERENCES categorias(id_categoria)
);

INSERT INTO articulos (codigo, nombre, id_categoria, cantidad, stock_minimo, estado, fecha_registro) VALUES
    ('PC-001', 'Laptop Lenovo ThinkPad',      1, 12, 5,  'DISPONIBLE', '2026-01-15'),
    ('PC-002', 'Proyector Epson',             5, 3,  2,  'EN_USO',     '2026-02-03'),
    ('LAB-001','Microscopio binocular',       2, 8,  4,  'DISPONIBLE', '2026-02-20'),
    ('LAB-002','Kit de quimica basica',       2, 2,  5,  'DISPONIBLE', '2026-03-01'),
    ('MOB-001','Silla ergonomica',            3, 40, 10, 'DISPONIBLE', '2026-01-10'),
    ('MOB-002','Pizarra acrilica',            3, 1,  3,  'EN_USO',     '2026-03-12'),
    ('BIB-001','Coleccion de algoritmos',     4, 25, 8,  'DISPONIBLE', '2026-02-18'),
    ('AV-001', 'Camara de video HD',          5, 4,  2,  'BAJA',       '2026-01-29'),
    ('PC-003', 'Tablet grafica Wacom',        1, 6,  3,  'DISPONIBLE', '2026-03-22'),
    ('LAB-003','Balanza analitica',           2, 5,  2,  'DISPONIBLE', '2026-04-05');

-- ---------------------------------------------------------------------------
-- Vista de apoyo para reportes (articulo con nombre de categoria)
-- ---------------------------------------------------------------------------
CREATE OR REPLACE VIEW v_articulos AS
SELECT a.id_articulo, a.codigo, a.nombre, c.nombre AS categoria,
       a.cantidad, a.stock_minimo, a.estado, a.fecha_registro
FROM articulos a
JOIN categorias c ON a.id_categoria = c.id_categoria;

-- Fin del script.
