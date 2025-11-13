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
