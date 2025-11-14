-- Eliminar tablas si ya existen
----------GUADALUPE----------------
DROP TABLE IF EXISTS Deudores CASCADE;
DROP TABLE IF EXISTS Inventarios CASCADE;
DROP TABLE IF EXISTS Productos CASCADE;
DROP TABLE IF EXISTS Pedidos CASCADE;
DROP TABLE IF EXISTS Ventas CASCADE;
DROP TABLE IF EXISTS Pagos CASCADE;
DROP TABLE IF EXISTS Usuarios CASCADE;
DROP TABLE IF EXISTS Servicio CASCADE;
DROP TABLE IF EXISTS Incidencia CASCADE;
DROP TABLE IF EXISTS OrdenTrabajo CASCADE;
DROP TABLE IF EXISTS Parte CASCADE;
DROP TABLE IF EXISTS Motor CASCADE;
DROP TABLE IF EXISTS Modelo CASCADE;
DROP TABLE IF EXISTS Marca CASCADE;
--------------------------------

-----------------------
-- Tabla Usuarios
CREATE TABLE Usuarios (
                          id SERIAL PRIMARY KEY,
                          nombre VARCHAR(100),
                          email VARCHAR(100),
                          telefono VARCHAR(20),
                          direccion VARCHAR(255),
                          tipo VARCHAR(20) CHECK (tipo IN ('propietario', 'cliente', 'mecanico'))
);
--Tabla Marca
CREATE TABLE Marca (
                           id SERIAL PRIMARY KEY,
                           nombre VARCHAR(100)
);
--Tala Modelo
CREATE TABLE Modelo (
                           id SERIAL PRIMARY KEY,
                           nombre VARCHAR(100)
);
-- Tabla Motor
CREATE TABLE Motor (
                           id SERIAL PRIMARY KEY,
                           marca_id INT,
                           modelo_id INT,
                           numero_serie VARCHAR(20),
                           ano INT,
                           descripcion TEXT,
                           FOREIGN KEY (marca_id) REFERENCES Marca(id),
                           FOREIGN KEY (modelo_id) REFERENCES Modelo(id)

);

-- Tabla Parte
CREATE TABLE Parte (
                             id SERIAL PRIMARY KEY,
                             motor_id INT,
                             nombre VARCHAR(20),
                             FOREIGN KEY (motor_id) REFERENCES Motor(id)

);
CREATE TABLE OrdenTrabajo (
    id SERIAL PRIMARY KEY,
    cliente_id INT NOT NULL,
    mecanico_id INT NOT NULL,
    estado VARCHAR(20) NOT NULL CHECK (estado IN ('pendiente', 'en_progreso', 'terminado', 'cancelado')),
    fecha_inicio DATE NOT NULL DEFAULT CURRENT_DATE,
    fecha_fin DATE,
    descripcion TEXT,
    total DECIMAL(10,2) NOT NULL DEFAULT 0,
    FOREIGN KEY (cliente_id) REFERENCES Usuarios(id),
    FOREIGN KEY (mecanico_id) REFERENCES Usuarios(id)
);
CREATE TABLE Servicio (
    id SERIAL PRIMARY KEY,
    motor_id INT NOT NULL,
    orden_trabajo_id INT NOT NULL,
    nombre VARCHAR(100) NOT NULL,
    descripcion TEXT NOT NULL,
    costo DECIMAL(10,2) NOT NULL,
    FOREIGN KEY (motor_id) REFERENCES Motor(id),
    FOREIGN KEY (orden_trabajo_id) REFERENCES OrdenTrabajo(id)
);
CREATE TABLE Incidencia (
    id SERIAL PRIMARY KEY,
    descripcion TEXT NOT NULL,
    fecha DATE NOT NULL,
    estado VARCHAR(50) NOT NULL,
    orden_trabajo_id INT,
    FOREIGN KEY (orden_trabajo_id) REFERENCES OrdenTrabajo(id)
);

-- Inserción de datos en la tabla Usuarios
INSERT INTO Usuarios (nombre, email, telefono, direccion, tipo) VALUES
                                                                    ('Juan Pérez', 'juanp@example.com', '555-1234', 'Av. Libertador 123', 'cliente'),
                                                                    ('Maria Gomez', 'mariag@example.com', '555-5678', 'Calle Falsa 456', 'cliente'),
                                                                    ('Pedro López', 'pedrol@example.com', '555-8765', 'Calle 7 789', 'mecanico'),
                                                                    ('Lucia Martínez', 'luciam@example.com', '555-4321', 'Calle 12 321', 'propietario'),
                                                                    ('Andrés Torres', 'andrest@example.com', '555-2345', 'Av. Bolivar 234', 'cliente');
--
-- Inserción de datos en la tabla Marca de motores
INSERT INTO Marca (nombre) VALUES
                                   ('Toyota'),
                                   ('Ford'),
                                   ('Nissan'),
                                   ('Chevrolet'),
                                   ('BMW'),
                                   ('Honda');
-- Inserción de datos en la tabla Modelo de motores
INSERT INTO Modelo (nombre) VALUES
                                   ('1NZ-FE'),
                                   ('2ZR-FE'),
                                   ('L15'),
                                   ('HR16'),
                                   ('5S-FE'),
                                   ('K20A');



-- Inserción de datos en la tabla Motor
INSERT INTO Motor (marca_id, modelo_id, numero_serie, ano, descripcion) VALUES
                                                                                       (1, 1, 'ABC1234567', 2020, 'Motor Toyota 1NZ-FE de 1.5L'),
                                                                                       (2, 2, 'DEF2345678', 2019, 'Motor Ford 2ZR-FE de 1.8L'),
                                                                                       (3, 3, 'GHI3456789', 2021, 'Motor Nissan L15 de 1.5L'),
                                                                                       (4, 4, 'JKL4567890', 2018, 'Motor Chevrolet HR16 de 1.6L'),
                                                                                       (5, 5, 'MNO5678901', 2022, 'Motor BMW 5S-FE de 2.0L'),
                                                                                       (6, 6, 'PQR6789012', 2021, 'Motor Honda K20A de 2.0L');
-- Inserción de datos en la tabla Parte
INSERT INTO Parte (motor_id, nombre) VALUES
                                                                                       (1, 'Culata'),
                                                                                       (1, 'Bloque de cilindros'),
                                                                                       (2, 'Culata'),
                                                                                       (2, 'Bloque de cilindros'),
                                                                                       (3, 'Culata'),
                                                                                       (3, 'Bloque de cilindros'),
                                                                                       (4, 'Culata'),
                                                                                       (4, 'Bloque de cilindros'),
                                                                                       (5, 'Culata'),
                                                                                       (5, 'Bloque de cilindros');

-- Inserción de datos en la tabla OrdenTrabajo con diferentes estados
-- Utilizamos los usuarios previamente insertados:
-- Clientes: Juan Pérez (id=1), Maria Gomez (id=2), Andrés Torres (id=5)
-- Mecánicos: Pedro López (id=3)

INSERT INTO OrdenTrabajo (cliente_id, mecanico_id, estado, fecha_inicio, fecha_fin, descripcion, total) VALUES
    -- Órdenes pendientes
    (1, 3, 'pendiente', '2025-11-01', NULL, 'Revisión general del motor Toyota 1NZ-FE', 0.00),
    (2, 3, 'pendiente', '2025-11-02', NULL, 'Cambio de culata en motor Ford 2ZR-FE', 0.00),
    
    -- Órdenes en progreso
    (5, 3, 'en_progreso', '2025-11-01', NULL, 'Reparación de motor BMW 5S-FE', 250.00),
    (1, 3, 'en_progreso', '2025-11-02', NULL, 'Mantenimiento preventivo motor Nissan L15', 180.00),
    
    -- Órdenes terminadas
    (2, 3, 'terminado', '2025-10-25', '2025-11-01', 'Cambio de empaques motor Chevrolet HR16', 450.00),
    (5, 3, 'terminado', '2025-10-28', '2025-11-02', 'Rectificación de cilindros motor Honda K20A', 850.00),
    
    -- Órdenes canceladas
    (1, 3, 'cancelado', '2025-10-15', '2025-10-16', 'Presupuesto no aceptado por el cliente', 0.00);

-- Inserción de datos en la tabla Servicio
-- Asociamos servicios a las órdenes de trabajo creadas anteriormente

INSERT INTO Servicio (motor_id, orden_trabajo_id, nombre, descripcion, costo) VALUES
    -- Servicios para órdenes pendientes
    (1, 1, 'Diagnóstico completo', 'Revisión general del sistema del motor', 80.00),
    (2, 2, 'Reemplazo de culata', 'Incluye empaque y mano de obra', 450.00),
    
    -- Servicios para órdenes en progreso
    (5, 3, 'Reparación mayor', 'Incluye piezas y mano de obra', 250.00),
    (3, 4, 'Mantenimiento 100,000 km', 'Servicio completo preventivo', 180.00),
    
    -- Servicios para órdenes terminadas
    (4, 5, 'Cambio completo de empaques', 'Incluye materiales y mano de obra', 450.00),
    (6, 6, 'Rectificación de cilindros', 'Trabajo de precisión en los 4 cilindros', 850.00);


-- Inserción de datos en la tabla Incidencia
-- Registramos incidencias relacionadas con las órdenes de trabajo

INSERT INTO Incidencia (descripcion, fecha, estado, orden_trabajo_id) VALUES
    -- Incidencias para órdenes pendientes
    ('Ruido anormal en el motor', '2025-11-01', 'Abierto', 1),
    ('Pérdida de potencia', '2025-11-02', 'Abierto', 2),
    
    -- Incidencias para órdenes en progreso
    ('Consumo excesivo de aceite', '2025-11-01', 'En reparación', 3),
    ('Sobrecalentamiento', '2025-11-02', 'En reparación', 4),
    
    -- Incidencias para órdenes terminadas
    ('Fuga de aceite por empaques', '2025-10-25', 'Cerrado', 5),
    ('Baja compresión en cilindros', '2025-10-28', 'Cerrado', 6),
    
    -- Incidencia para orden cancelada
    ('Presupuesto elevado', '2025-10-15', 'Cancelado', 7);

-- ============================================
-- TABLAS PARA PLAN DE PAGOS, PAGOS Y FACTURAS
-- ============================================

-- Eliminar tablas si ya existen
DROP TABLE IF EXISTS Factura CASCADE;
DROP TABLE IF EXISTS Pago CASCADE;
DROP TABLE IF EXISTS PlanPago CASCADE;

-- ==========================
-- Tabla: PlanPago
-- ==========================
CREATE TABLE PlanPago (
    id SERIAL PRIMARY KEY,
    orden_trabajo_id INT NOT NULL,
    monto_total DECIMAL(10,2) NOT NULL,
    numero_cuotas INT NOT NULL,
    monto_por_cuota DECIMAL(10,2) NOT NULL,
    fecha_inicio DATE NOT NULL DEFAULT CURRENT_DATE,
    fecha_fin DATE,
    estado VARCHAR(20) NOT NULL CHECK (estado IN ('Activo', 'Completado', 'Incumplido')),
    observacion TEXT,
    FOREIGN KEY (orden_trabajo_id) REFERENCES OrdenTrabajo(id)
);

-- ==========================
-- Tabla: Pago
-- ==========================
CREATE TABLE Pago (
    id SERIAL PRIMARY KEY,
    plan_pago_id INT NOT NULL,
    numero_cuota INT NOT NULL,
    monto DECIMAL(10,2) NOT NULL,
    fecha_pago DATE,
    metodo_pago VARCHAR(30) CHECK (metodo_pago IN ('Efectivo', 'Tarjeta', 'Transferencia', 'Cheque', 'Otro')),
    estado VARCHAR(20) NOT NULL CHECK (estado IN ('Pendiente', 'Pagado', 'Retrasado')),
    referencia VARCHAR(50),
    FOREIGN KEY (plan_pago_id) REFERENCES PlanPago(id)
);

-- ==========================
-- Tabla: Factura
-- ==========================
CREATE TABLE Factura (
    id SERIAL PRIMARY KEY,
    pago_id INT,
    numero_factura VARCHAR(20) UNIQUE NOT NULL,
    fecha_emision DATE NOT NULL DEFAULT CURRENT_DATE,
    monto_total DECIMAL(10,2) NOT NULL,
    descripcion TEXT,
    estado VARCHAR(20) NOT NULL CHECK (estado IN ('Emitida', 'Anulada')),
    nro_autorizacion VARCHAR(50),
    FOREIGN KEY (pago_id) REFERENCES Pago(id)
);

-- ============================================
-- DATOS DE EJEMPLO
-- ============================================

-- Ejemplo de Plan de Pago asociado a una orden de trabajo
INSERT INTO PlanPago (orden_trabajo_id, monto_total, numero_cuotas, monto_por_cuota, fecha_inicio, fecha_fin, estado, observacion)
VALUES
    (3, 1000.00, 4, 250.00, '2025-11-01', '2026-02-01', 'Activo', 'Plan de pago a 4 cuotas para reparación de motor BMW');

-- Ejemplo de Pagos parciales dentro del plan
INSERT INTO Pago (plan_pago_id, numero_cuota, monto, fecha_pago, metodo_pago, estado, referencia)
VALUES
    (1, 1, 250.00, '2025-11-05', 'Transferencia', 'Pagado', 'TRX-001'),
    (1, 2, 250.00, NULL, 'Transferencia', 'Pendiente', NULL),
    (1, 3, 250.00, NULL, 'Transferencia', 'Pendiente', NULL),
    (1, 4, 250.00, NULL, 'Transferencia', 'Pendiente', NULL);

-- Ejemplo de Factura asociada a un pago
INSERT INTO Factura (pago_id, numero_factura, monto_total, descripcion, estado, nro_autorizacion)
VALUES
    (1, 'FAC-1001', 250.00, 'Primera cuota de reparación de motor BMW 5S-FE', 'Emitida', 'AUTH-XYZ-001');

-- ============================================
-- TABLA: Reporte
-- Relacionada solo con OrdenTrabajo
-- ============================================

-- Eliminar si ya existe
DROP TABLE IF EXISTS Reporte CASCADE;

-- Crear tabla Reporte
CREATE TABLE Reporte (
    id SERIAL PRIMARY KEY,
    orden_trabajo_id INT NOT NULL UNIQUE, -- Relación 1:1 con OrdenTrabajo
    fecha_emision DATE NOT NULL DEFAULT CURRENT_DATE,
    descripcion TEXT NOT NULL,
    estado VARCHAR(20) NOT NULL CHECK (estado IN ('emitido', 'entregado', 'cerrado')),
    observaciones TEXT,

    FOREIGN KEY (orden_trabajo_id) REFERENCES OrdenTrabajo(id)
);

-- ============================================
-- DATOS DE EJEMPLO
-- ============================================

INSERT INTO Reporte (orden_trabajo_id, fecha_emision, descripcion, estado, observaciones)
VALUES
    (1, '2025-11-03', 'Reporte inicial de revisión general del motor Toyota 1NZ-FE', 'emitido', 'Pendiente de entrega al cliente'),
    (2, '2025-11-04', 'Reporte técnico de reemplazo de culata motor Ford 2ZR-FE', 'entregado', 'Cliente informado sobre avance del trabajo'),
    (3, '2025-11-05', 'Reporte parcial reparación motor BMW 5S-FE', 'emitido', 'Trabajo en progreso, falta comprobación final'),
    (5, '2025-11-06', 'Reporte final cambio de empaques motor Chevrolet HR16', 'cerrado', 'Trabajo finalizado y entregado');

-- Más usuarios (clientes y mecánicos)
INSERT INTO Usuarios (nombre, email, telefono, direccion, tipo) VALUES
('Carlos Ruiz', 'carlosr@example.com', '555-9876', 'Av. Principal 567', 'cliente'),
('Sofia Mendez', 'sofiam@example.com', '555-6543', 'Calle 8 890', 'cliente'),
('Roberto Silva', 'robertos@example.com', '555-3210', 'Av. Central 432', 'mecanico'),
('Ana Flores', 'anaf@example.com', '555-7890', 'Calle 15 678', 'cliente'),
('Diego Castro', 'diegoc@example.com', '555-4567', 'Av. Norte 234', 'cliente'),
('Elena Vargas', 'elenav@example.com', '555-8901', 'Calle Sur 567', 'mecanico'),
('Miguel Ramos', 'miguelr@example.com', '555-2346', 'Av. Este 890', 'cliente'),
('Laura Díaz', 'laurad@example.com', '555-5679', 'Calle Oeste 123', 'cliente');

-- Más marcas y modelos
INSERT INTO Marca (nombre) VALUES
('Mazda'),
('Volkswagen'),
('Hyundai'),
('Kia');

INSERT INTO Modelo (nombre) VALUES
('SKYACTIV-G'),
('EA888'),
('Gamma'),
('Theta II');

-- Más motores
INSERT INTO Motor (marca_id, modelo_id, numero_serie, ano, descripcion) VALUES
(7, 7, 'STU7890123', 2020, 'Motor Mazda SKYACTIV-G de 2.0L'),
(8, 8, 'VWX8901234', 2021, 'Motor Volkswagen EA888 de 2.0L'),
(9, 9, 'YZA9012345', 2019, 'Motor Hyundai Gamma de 1.6L'),
(10, 10, 'BCD0123456', 2022, 'Motor Kia Theta II de 2.4L');

-- Más órdenes de trabajo (variando estados, fechas y totales)
INSERT INTO OrdenTrabajo (cliente_id, mecanico_id, estado, fecha_inicio, fecha_fin, descripcion, total) VALUES
-- Septiembre 2025
(6, 3, 'terminado', '2025-09-05', '2025-09-12', 'Mantenimiento completo motor Mazda', 320.00),
(7, 8, 'terminado', '2025-09-10', '2025-09-18', 'Reparación sistema de refrigeración', 480.00),
(9, 11, 'terminado', '2025-09-15', '2025-09-20', 'Cambio de bomba de aceite', 280.00),
(10, 3, 'cancelado', '2025-09-20', '2025-09-21', 'Cliente desistió del servicio', 0.00),

-- Octubre 2025
(11, 8, 'terminado', '2025-10-01', '2025-10-08', 'Rectificación de motor Volkswagen', 920.00),
(12, 11, 'terminado', '2025-10-05', '2025-10-10', 'Cambio de pistones y anillos', 650.00),
(6, 3, 'terminado', '2025-10-12', '2025-10-18', 'Reparación de culata Hyundai', 520.00),
(7, 8, 'cancelado', '2025-10-15', '2025-10-16', 'Presupuesto muy elevado', 0.00),
(9, 11, 'terminado', '2025-10-20', '2025-10-25', 'Mantenimiento preventivo 80,000 km', 380.00),

-- Noviembre 2025 (mes actual)
(10, 3, 'terminado', '2025-11-01', '2025-11-05', 'Cambio de banda de distribución', 420.00),
(11, 8, 'en_progreso', '2025-11-03', NULL, 'Reparación mayor de motor Kia', 750.00),
(12, 11, 'en_progreso', '2025-11-06', NULL, 'Diagnóstico y reparación de fallas', 300.00),
(6, 3, 'pendiente', '2025-11-08', NULL, 'Revisión pre-compra de motor', 0.00),
(7, 8, 'pendiente', '2025-11-10', NULL, 'Mantenimiento 50,000 km', 0.00),
(9, 11, 'en_progreso', '2025-11-11', NULL, 'Cambio de empaquetadura completa', 580.00),
(10, 3, 'terminado', '2025-11-07', '2025-11-12', 'Limpieza de inyectores', 180.00);

-- Servicios para las nuevas órdenes
INSERT INTO Servicio (motor_id, orden_trabajo_id, nombre, descripcion, costo) VALUES
(7, 8, 'Mantenimiento 100k', 'Cambio de aceite, filtros y revisión general', 320.00),
(8, 9, 'Reparación refrigeración', 'Cambio de radiador y termostato', 480.00),
(9, 10, 'Cambio bomba aceite', 'Incluye empaque y mano de obra', 280.00),
(10, 12, 'Rectificación completa', 'Rectificación de cilindros y cambio de camisas', 920.00),
(1, 13, 'Cambio pistones', 'Incluye anillos y pernos', 650.00),
(9, 14, 'Reparación culata', 'Rectificación y cambio de válvulas', 520.00),
(3, 16, 'Mantenimiento preventivo', 'Revisión completa de 20 puntos', 380.00),
(10, 17, 'Cambio banda distribución', 'Incluye tensor y polea', 420.00),
(2, 18, 'Reparación mayor', 'Incluye múltiples componentes', 750.00),
(4, 19, 'Diagnóstico computarizado', 'Escaneo y corrección de fallas', 300.00),
(7, 22, 'Cambio empaquetadura', 'Kit completo de empaques', 580.00),
(8, 23, 'Limpieza inyectores', 'Limpieza ultrasónica', 180.00);

-- Incidencias adicionales
INSERT INTO Incidencia (descripcion, fecha, estado, orden_trabajo_id) VALUES
('Motor no enciende', '2025-09-05', 'Cerrado', 8),
('Temperatura elevada', '2025-09-10', 'Cerrado', 9),
('Presión de aceite baja', '2025-09-15', 'Cerrado', 10),
('Vibración excesiva', '2025-10-01', 'Cerrado', 12),
('Humo azul por escape', '2025-10-05', 'Cerrado', 13),
('Ruido metálico', '2025-10-12', 'Cerrado', 14),
('Pérdida de potencia gradual', '2025-10-20', 'Cerrado', 16),
('Falla intermitente', '2025-11-01', 'Cerrado', 17),
('Consumo alto de combustible', '2025-11-03', 'En reparación', 18),
('Sensor de oxígeno defectuoso', '2025-11-06', 'En reparación', 19),
('Fuga de refrigerante', '2025-11-11', 'En reparación', 22);

-- Planes de pago adicionales
INSERT INTO PlanPago (orden_trabajo_id, monto_total, numero_cuotas, monto_por_cuota, fecha_inicio, fecha_fin, estado, observacion) VALUES
(12, 920.00, 3, 306.67, '2025-10-01', '2025-12-01', 'Completado', 'Plan completado exitosamente'),
(13, 650.00, 2, 325.00, '2025-10-05', '2025-11-05', 'Completado', 'Pagado en tiempo'),
(14, 520.00, 2, 260.00, '2025-10-12', '2025-11-12', 'Activo', 'Una cuota pendiente'),
(18, 750.00, 3, 250.00, '2025-11-03', '2026-01-03', 'Activo', 'Todas las cuotas pendientes');

-- Pagos adicionales
INSERT INTO Pago (plan_pago_id, numero_cuota, monto, fecha_pago, metodo_pago, estado, referencia) VALUES
-- Plan 2 (completado)
(2, 1, 306.67, '2025-10-08', 'Efectivo', 'Pagado', 'PAG-001'),
(2, 2, 306.67, '2025-11-01', 'Transferencia', 'Pagado', 'TRX-002'),
(2, 3, 306.66, '2025-11-15', 'Tarjeta', 'Pagado', 'TRJ-001'),
-- Plan 3 (completado)
(3, 1, 325.00, '2025-10-10', 'Efectivo', 'Pagado', 'PAG-002'),
(3, 2, 325.00, '2025-11-05', 'Efectivo', 'Pagado', 'PAG-003'),
-- Plan 4 (activo)
(4, 1, 260.00, '2025-10-18', 'Transferencia', 'Pagado', 'TRX-003'),
(4, 2, 260.00, NULL, NULL, 'Pendiente', NULL),
-- Plan 5 (activo)
(5, 1, 250.00, NULL, NULL, 'Pendiente', NULL),
(5, 2, 250.00, NULL, NULL, 'Pendiente', NULL),
(5, 3, 250.00, NULL, NULL, 'Pendiente', NULL);

-- Facturas adicionales
INSERT INTO Factura (pago_id, numero_factura, monto_total, descripcion, estado, nro_autorizacion) VALUES
(5, 'FAC-1002', 306.67, 'Primera cuota rectificación motor VW', 'Emitida', 'AUTH-001'),
(6, 'FAC-1003', 306.67, 'Segunda cuota rectificación motor VW', 'Emitida', 'AUTH-002'),
(7, 'FAC-1004', 306.66, 'Tercera cuota rectificación motor VW', 'Emitida', 'AUTH-003'),
(8, 'FAC-1005', 325.00, 'Primera cuota cambio pistones', 'Emitida', 'AUTH-004'),
(9, 'FAC-1006', 325.00, 'Segunda cuota cambio pistones', 'Emitida', 'AUTH-005'),
(10, 'FAC-1007', 260.00, 'Primera cuota reparación Hyundai', 'Emitida', 'AUTH-006');

-- Reportes adicionales
INSERT INTO Reporte (orden_trabajo_id, fecha_emision, descripcion, estado, observaciones) VALUES
(8, '2025-09-13', 'Reporte final mantenimiento Mazda', 'cerrado', 'Trabajo completado satisfactoriamente'),
(9, '2025-09-19', 'Reporte reparación sistema refrigeración', 'cerrado', 'Sistema funcionando correctamente'),
(12, '2025-10-09', 'Reporte rectificación Volkswagen', 'cerrado', 'Motor rectificado con éxito'),
(13, '2025-10-11', 'Reporte cambio de pistones', 'cerrado', 'Trabajo finalizado según especificaciones'),
(17, '2025-11-13', 'Reporte cambio banda distribución', 'entregado', 'Cliente satisfecho con el resultado'),
(18, '2025-11-12', 'Reporte parcial reparación Kia', 'emitido', 'Trabajo en progreso, 70% completado');