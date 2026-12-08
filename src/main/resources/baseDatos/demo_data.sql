USE plan_auto;

-- ==========================================
-- 1. INSERTAR GARAJES
-- ==========================================
INSERT INTO Garaje (Nombre) VALUES
                                ('Garaje Central Madrid'),
                                ('Garaje Barcelona Nord'),
                                ('Parking Valencia Puerto'),
                                ('Garaje Sevilla Sur'),
                                ('Garaje Bilbao Centro'),
                                ('Mi garaje'),
                                ('Mi garaje'),
                                ('Mi garaje'),
                                ('Mi garaje'),
                                ('Mi garaje'),
                                ('Mi garaje'),
                                ('Mi garaje');

-- ==========================================
-- 2. INSERTAR TALLERES
-- ==========================================
INSERT INTO Taller (Nombre, Ubicacion) VALUES
                                           ('Taller Mecánico Los Rápidos', 'Calle Alcalá 45, Madrid'),
                                           ('Servicio Oficial Ford', 'Avenida Diagonal 200, Barcelona'),
                                           ('Taller Multimarca Express', 'Calle Colón 12, Valencia'),
                                           ('Taller Especialistas Premium', 'Avenida Constitución 8, Sevilla');

-- ==========================================
-- 3. INSERTAR USUARIOS
-- ==========================================
INSERT INTO Usuario (Nombre, Correo_electronico, Contrasena) VALUES
                                                                 ('Ana García', 'ana.garcia@email.com', 'hash_pass_123'),
                                                                 ('Carlos Ruiz', 'carlos.ruiz@email.com', 'hash_pass_456'),
                                                                 ('Beatriz López', 'bea.lopez@email.com', 'hash_pass_789'),
                                                                 ('David Fernández', 'david.fer@email.com', 'hash_pass_abc'),
                                                                 ('Elena Martínez', 'elena.mtz@email.com', 'hash_pass_def'),
                                                                 ('Fernando Gómez', 'fer.gomez@email.com', 'hash_pass_ghi'),
                                                                 ('Lucía Sánchez', 'lucia.san@email.com', 'hash_pass_jkl');

-- ==========================================
-- 4. INSERTAR VEHÍCULOS (Depende de Garaje)
-- ==========================================
INSERT INTO Vehiculos (Matricula, Marca, Modelo, Tipo, Anio, FK_Garaje) VALUES
                                                                            ('1234ABC', 'Toyota', 'Corolla', 'Sedán', 2020, 1),
                                                                            ('5678DEF', 'Ford', 'Focus', 'Hatchback', 2018, 2),
                                                                            ('9012GHI', 'Seat', 'Ibiza', 'Hatchback', 2022, 1),
                                                                            ('3456JKL', 'Tesla', 'Model 3', 'Eléctrico', 2023, 3),
                                                                            ('7890MNO', 'Renault', 'Megane', 'Familiar', 2019, 4),
                                                                            ('2345PQR', 'Volkswagen', 'Golf', 'Hatchback', 2021, 2),
                                                                            ('6789STU', 'Peugeot', '208', 'Hatchback', 2020, 5),
                                                                            ('0123VWX', 'Hyundai', 'Tucson', 'SUV', 2022, 1),
                                                                            ('4567YZA', 'Kia', 'Sportage', 'SUV', 2021, 3),
                                                                            ('8901BCD', 'BMW', 'Serie 3', 'Sedán', 2019, 4),
                                                                            ('2345EFG', 'Audi', 'A3', 'Hatchback', 2020, 5),
                                                                            ('6789HIJ', 'Mercedes', 'Clase A', 'Hatchback', 2023, 2);

-- ==========================================
-- 5. INSERTAR MECÁNICOS (Depende de Taller)
-- ==========================================
INSERT INTO Mecanico (Nombre, Correo_electronico, Contrasena, FK_Taller) VALUES
                                                                             ('Pedro Ramírez', 'pedro.ram@taller1.com', 'mec_pass_1', 1),
                                                                             ('Luis Torres', 'luis.tor@taller1.com', 'mec_pass_2', 1),
                                                                             ('Marta Jiménez', 'marta.jim@taller2.com', 'mec_pass_3', 2),
                                                                             ('Jorge Moreno', 'jorge.mor@taller3.com', 'mec_pass_4', 3),
                                                                             ('Sofía Romero', 'sofia.rom@taller4.com', 'mec_pass_5', 4),
                                                                             ('Raúl Navarro', 'raul.nav@taller2.com', 'mec_pass_6', 2);

-- ==========================================
-- 6. INSERTAR ROLES (Relación Usuario - Garaje)
-- ==========================================
-- Cada garaje tiene un único 'Admin' y el resto son 'Miembro'
INSERT INTO Rol (ID_usuario, ID_garaje, Rol) VALUES
-- Garajes compartidos (1 al 5)
(1, 1, 'Admin'),
(3, 1, 'Miembro'),
(7, 1, 'Miembro'),
(4, 2, 'Admin'),
(2, 2, 'Miembro'),
(7, 2, 'Miembro'),
(1, 3, 'Admin'),
(6, 3, 'Miembro'),
(7, 3, 'Miembro'),
(3, 4, 'Admin'),
(5, 5, 'Admin'),

-- Garajes personales "Mi garaje" (6 al 12, uno por cada usuario)
(1, 6, 'Admin'),
(2, 7, 'Admin'),
(3, 8, 'Admin'),
(4, 9, 'Admin'),
(5, 10, 'Admin'),
(6, 11, 'Admin'),
(7, 12, 'Admin');

-- ==========================================
-- 7. INSERTAR MANTENIMIENTOS (Relación Taller - Vehículo)
-- ==========================================
INSERT INTO Mantenimiento (FK_taller, FK_vehiculo, Fecha, Tipo, Coste) VALUES
-- Mantenimientos en el Taller 1
(1, '1234ABC', '2023-01-15 09:00:00', 'Revisión Anual', 150.00),
(1, '1234ABC', '2023-06-20 10:30:00', 'Cambio de Aceite y Filtros', 85.50),
(1, '9012GHI', '2023-02-10 11:00:00', 'Cambio de Neumáticos', 320.00),
(1, '0123VWX', '2023-03-05 16:00:00', 'Reparación de Frenos', 210.00),

-- Mantenimientos en el Taller 2
(2, '5678DEF', '2023-01-20 08:30:00', 'Mantenimiento Oficial 60.000km', 400.00),
(2, '2345PQR', '2023-04-12 09:15:00', 'Diagnóstico Electrónico', 60.00),
(2, '6789HIJ', '2023-08-22 14:00:00', 'Cambio de Batería', 180.00),
(2, '5678DEF', '2024-01-15 10:00:00', 'Revisión Anual', 160.00),

-- Mantenimientos en el Taller 3
(3, '3456JKL', '2023-05-18 12:00:00', 'Rotación de Neumáticos (Eléctrico)', 45.00),
(3, '4567YZA', '2023-07-09 17:30:00', 'Alineación y Equilibrado', 75.00),
(3, '9012GHI', '2023-11-11 11:00:00', 'Cambio de Pastillas de Freno', 110.00),

-- Mantenimientos en el Taller 4
(4, '7890MNO', '2023-09-30 09:00:00', 'Revisión General y ITV', 200.00),
(4, '8901BCD', '2023-10-05 15:45:00', 'Cambio de Aceite', 130.00),
(4, '2345EFG', '2023-12-01 10:30:00', 'Sustitución de Amortiguadores', 450.00),

-- Un coche con múltiples visitas al mismo taller en fechas distintas
(1, '1234ABC', '2024-02-14 09:30:00', 'Cambio de Escobillas', 25.00),
(2, '5678DEF', '2024-03-01 08:00:00', 'Cambio de Filtro de Aire', 40.00);