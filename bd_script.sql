-- Eliminar tablas si ya existen
----------GUADALUPE----------------
DROP TABLE IF EXISTS Parte CASCADE;
DROP TABLE IF EXISTS Motor CASCADE;
DROP TABLE IF EXISTS Modelo CASCADE;
DROP TABLE IF EXISTS Marca CASCADE;
--------------------------------
DROP TABLE IF EXISTS Pagos CASCADE;
DROP TABLE IF EXISTS Ventas CASCADE;
DROP TABLE IF EXISTS Deudores CASCADE;
DROP TABLE IF EXISTS Inventarios CASCADE;
DROP TABLE IF EXISTS Productos CASCADE;
DROP TABLE IF EXISTS Usuarios CASCADE;
DROP TABLE IF EXISTS Pedidos CASCADE;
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
-- Tabla Productos
CREATE TABLE Productos (
                           id SERIAL PRIMARY KEY,
                           proveedor_id INT,
                           nombre VARCHAR(100),
                           descripcion TEXT,
                           precio NUMERIC(10, 2),
                           stock INT
);

-- Tabla Inventarios
CREATE TABLE Inventarios (
                             id SERIAL PRIMARY KEY,
                             producto_id INT,
                             cantidad INT,
                             tipo_movimiento VARCHAR(20),
                             fecha_movimiento VARCHAR(10),
                             FOREIGN KEY (producto_id) REFERENCES Productos(id)
);

-- Tabla Deudores
CREATE TABLE Deudores (
                          id SERIAL PRIMARY KEY,
                          usuario_id INT REFERENCES Usuarios(id),
                          deuda NUMERIC(10, 2),
                          fecha_deuda VARCHAR(10)
);

-- Tabla Pedidos
CREATE TABLE Pedidos (
                         id SERIAL PRIMARY KEY,
                         usuario_id INT REFERENCES Usuarios(id),
                         producto_id INT REFERENCES Productos(id),
                         cantidad INT,
                         fecha_pedido VARCHAR(10),
                         estado VARCHAR(50) -- (pendiente, completado, cancelado)
);

-- Tabla Ventas
CREATE TABLE Ventas (
                        id SERIAL PRIMARY KEY,
                        pedido_id INT REFERENCES Pedidos(id),
                        fecha_venta VARCHAR(10),
                        direccion_envio VARCHAR(255),
                        monto_total NUMERIC(10, 2)
);

-- Tabla Pagos
CREATE TABLE Pagos (
                       id SERIAL PRIMARY KEY,
                       venta_id INT REFERENCES Ventas(id),
                       monto NUMERIC(10, 2),
                       fecha VARCHAR(10),
                       metodo_pago VARCHAR(20) CHECK (metodo_pago IN ('qr', 'tarjeta', 'efectivo', 'transferencia'))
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
                                                                                       (5, 5, 'MNO5678901', 2022, 'Motor BMW 5S-FE de 2.0L');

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


-- Inserción de datos en la tabla Productos
INSERT INTO Productos (proveedor_id, nombre, descripcion, precio, stock) VALUES
                                                                             (3, 'Martillo', 'Martillo de acero forjado', 12.50, 100),
                                                                             (3, 'Sierra', 'Sierra de mano para madera', 18.75, 50),
                                                                             (3, 'Taladro', 'Taladro eléctrico de 500W', 75.00, 30),
                                                                             (6, 'Llave inglesa', 'Llave ajustable de 10 pulgadas', 8.50, 150),
                                                                             (6, 'Cinta métrica', 'Cinta métrica de 5 metros', 3.00, 300);

-- Inserción de datos en la tabla Inventarios
INSERT INTO Inventarios (producto_id, cantidad, tipo_movimiento, fecha_movimiento) VALUES
                                                                                       (1, 10, 'entrada', '2024-10-01'),
                                                                                       (2, 5, 'entrada', '2024-10-02'),
                                                                                       (3, 20, 'entrada', '2024-10-03'),
                                                                                       (4, 50, 'entrada', '2024-10-04'),
                                                                                       (5, 30, 'entrada', '2024-10-05');
-- Inserción de datos en la tabla Deudores
INSERT INTO Deudores (usuario_id, deuda, fecha_deuda) VALUES
                                                          (1, 0.00, '2024-10-01'),
                                                          (2, 0.00, '2024-10-02'),
                                                          (3, 0.00, '2024-10-03'),
                                                          (4, 0.00, '2024-10-04'),
                                                          (5, 0.00, '2024-10-05');

-- Inserción de datos en la tabla Pedidos
INSERT INTO Pedidos (usuario_id, producto_id, cantidad, fecha_pedido, estado) VALUES
                                                                                  (1, 1, 2, '2024-10-01', 'pendiente'),  -- Pedido de 2 martillos
                                                                                  (2, 2, 1, '2024-10-02', 'completado'), -- Pedido de 1 sierra
                                                                                  (1, 3, 3, '2024-10-03', 'pendiente'),  -- Pedido de 3 taladros
                                                                                  (3, 4, 5, '2024-10-04', 'cancelado'),  -- Pedido de 5 llaves inglesas
                                                                                  (2, 5, 4, '2024-10-05', 'completado'); -- Pedido de 4 cintas métricas

-- Inserción de datos en la tabla Ventas
INSERT INTO Ventas (pedido_id, fecha_venta, direccion_envio, monto_total) VALUES
                                                                              (1, '2024-10-02', 'Av. Libertador 123', 25.00), -- Pedido 1 (2 martillos a $12.50 c/u)
                                                                              (2, '2024-10-03', 'Calle Falsa 456', 18.75),   -- Pedido 2 (1 sierra a $18.75)
                                                                              (3, '2024-10-04', 'Calle 7 789', 225.00),      -- Pedido 3 (3 taladros a $75.00 c/u)
                                                                              (4, '2024-10-05', 'Calle 12 321', 42.50),      -- Pedido 4 (5 llaves inglesas a $8.50 c/u)
                                                                              (5, '2024-10-06', 'Av. Bolivar 234', 12.00);   -- Pedido 5 (4 cintas métricas a $3.00 c/u)

-- Inserción de datos en la tabla Pagos
INSERT INTO Pagos (venta_id, monto, fecha, metodo_pago) VALUES
                                                            (1, 25.00, '2024-10-02', 'efectivo'),
                                                            (2, 18.75, '2024-10-03', 'tarjeta'),
                                                            (3, 225.00, '2024-10-04', 'transferencia'),
                                                            (4, 42.50, '2024-10-05', 'qr'),
                                                            (5, 12.00, '2024-10-06', 'efectivo');
