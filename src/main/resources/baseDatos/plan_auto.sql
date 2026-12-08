-- ==========================================
-- 1. CREACIÓN DE LA BASE DE DATOS: plan_auto
-- ==========================================
DROP DATABASE IF EXISTS plan_auto;
CREATE DATABASE plan_auto
CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;

USE plan_auto;


-- ========================
-- 2. TABLAS INDEPENDIENTES
-- ========================

-- ==================
-- 2.1. TABLA USUARIO
-- ==================
CREATE TABLE Usuario (
                         ID_usuario INT AUTO_INCREMENT PRIMARY KEY,
                         Nombre VARCHAR(100) NOT NULL,
                         Correo_electronico VARCHAR(150) NOT NULL UNIQUE,
                         Contrasena VARCHAR(255) NOT NULL
) ENGINE=InnoDB;

-- =================
-- 2.2. TABLA GARAJE
-- =================
CREATE TABLE Garaje (
                        ID_garaje INT AUTO_INCREMENT PRIMARY KEY,
                        Nombre VARCHAR(100) NOT NULL
) ENGINE=InnoDB;

-- =================
-- 2.3. TABLA TALLER
-- =================
CREATE TABLE Taller (
                        ID_taller INT AUTO_INCREMENT PRIMARY KEY,
                        Nombre VARCHAR(100) NOT NULL,
                        Ubicacion VARCHAR(255) NOT NULL
) ENGINE=InnoDB;


-- ======================
-- 3. TABLAS DEPENDIENTES
-- ======================

-- ========================================
-- 3.1. TABLA VEHÍCULOS (Depende de Garaje)
-- ========================================
CREATE TABLE Vehiculos (
                           Matricula VARCHAR(20) PRIMARY KEY,
                           Marca VARCHAR(50) NOT NULL,
                           Modelo VARCHAR(50) NOT NULL,
                           Tipo VARCHAR(50) NOT NULL,
                           Anio YEAR NOT NULL,
                           Estado VARCHAR(20) NOT NULL DEFAULT 'EN_GARAJE',
                           FK_Garaje INT NOT NULL,
    -- Relación "contiene": Si se borra el garaje, se borran sus vehículos
                           FOREIGN KEY (FK_Garaje) REFERENCES Garaje(ID_garaje) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB;

-- =======================================
-- 3.2. TABLA MECÁNICO (Depende de Taller)
-- =======================================
CREATE TABLE Mecanico (
                          ID_mecanico INT AUTO_INCREMENT PRIMARY KEY,
                          Nombre VARCHAR(100) NOT NULL,
                          Correo_electronico VARCHAR(150) NOT NULL UNIQUE,
                          Contrasena VARCHAR(255) NOT NULL,
                          FK_Taller INT NOT NULL,
    -- Relación "trabaja": Si se borra el taller, se borran sus mecánicos
                          FOREIGN KEY (FK_Taller) REFERENCES Taller(ID_taller) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB;


-- ====================
-- 4. TABLAS RELACIONES
-- ====================

-- ==============
-- 4.1. TABLA ROL
-- ==============
CREATE TABLE Rol (
                     ID_usuario INT NOT NULL,
                     ID_garaje INT NOT NULL,
                     Rol VARCHAR(50) NOT NULL,

    -- Clave primaria compuesta
                     PRIMARY KEY (ID_usuario, ID_garaje),

                     FOREIGN KEY (ID_usuario) REFERENCES Usuario(ID_usuario) ON DELETE CASCADE ON UPDATE CASCADE,
                     FOREIGN KEY (ID_garaje) REFERENCES Garaje(ID_garaje) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB;

-- ========================
-- 4.2. TABLA MANTENIMIENTO
-- ========================
CREATE TABLE Mantenimiento (
                               FK_taller INT NOT NULL,
                               FK_vehiculo VARCHAR(20) NOT NULL,
                               Fecha DATETIME NOT NULL,

                               Tipo VARCHAR(100) NOT NULL,
                               Coste DECIMAL(10, 2) NOT NULL DEFAULT 0.00 CHECK (Coste >= 0),
                               Estado VARCHAR(25) NOT NULL DEFAULT 'FINALIZADO',
                               FK_usuario_solicitante INT NULL,

                               PRIMARY KEY (FK_taller, FK_vehiculo, Fecha),

                               FOREIGN KEY (FK_taller) REFERENCES Taller(ID_taller) ON DELETE RESTRICT ON UPDATE CASCADE,
                               FOREIGN KEY (FK_vehiculo) REFERENCES Vehiculos(Matricula) ON DELETE CASCADE ON UPDATE CASCADE,
                               FOREIGN KEY (FK_usuario_solicitante) REFERENCES Usuario(ID_usuario) ON DELETE SET NULL ON UPDATE CASCADE,

                               INDEX idx_fecha (Fecha),
                               INDEX idx_vehiculo (FK_vehiculo),
                               INDEX idx_estado (Estado)
) ENGINE=InnoDB;
