-- Eliminar la tabla Help si ya existe
DROP TABLE IF EXISTS Help;

-- Crear la tabla Help
CREATE TABLE Help (
                      id SERIAL PRIMARY KEY,
                      cu VARCHAR(100) NOT NULL,
                      accion VARCHAR(255) NOT NULL,
                      parametros VARCHAR(255) NOT NULL,
                      ejemplo TEXT
);

-- Insertar datos en la tabla Help
INSERT INTO Help (cu, accion, parametros, ejemplo) VALUES
-- CU1: Gestionar Usuarios
('CU1: Gestionar Usuarios', 'Listar Usuarios', 'usuario mostrar', 'usuario mostrar'),
('CU1: Gestionar Usuarios', 'Registrar Usuario', 'usuario agregar [nombre; email; telefono; direccion; tipo]', 'usuario agregar [Juan; juan.perez@example.com; 1234567890; Calle Falsa 123; cliente]'),
('CU1: Gestionar Usuarios', 'Editar Usuario', 'usuario modificar [usuario_id; nombre; email; telefono; direccion; tipo]', 'usuario modificar [1; Juan; juan.perez@example.com; 0987654321; Calle Falsa 456; cliente]'),
('CU1: Gestionar Usuarios', 'Eliminar Usuario', 'usuario eliminar [usuario_id]', 'usuario eliminar [1]'),
('CU1: Gestionar Usuarios', 'Ver Usuario', 'usuario ver [usuario_id]', 'usuario ver [1]'),
('CU1: Gestionar Usuarios', 'Reporte de Usuario', 'usuario reporte', 'usuario reporte'),

-- Gestionar Marcas
('CU9: Gestionar Marcas', 'Listar Marcas', 'marca mostrar', 'marca mostrar'),
('CU9: Gestionar Marcas', 'Registrar Marca', 'marca agregar [nombre]', 'marca agregar [Toyota]'),
('CU9: Gestionar Marcas', 'Editar Marca', 'marca modificar [marca_id; nombre]', 'marca modificar [1; Honda]'),
('CU9: Gestionar Marcas', 'Eliminar Marca', 'marca eliminar [marca_id]', 'marca eliminar [1]'),
('CU9: Gestionar Marcas', 'Ver Marca', 'marca ver [marca_id]', 'marca ver [1]'),
('CU9: Gestionar Marcas', 'Reporte de Marca', 'marca reporte', 'marca reporte'),

-- Gestionar Modelos
('CU10: Gestionar Modelos', 'Listar Modelos', 'modelo mostrar', 'modelo mostrar'),
('CU10: Gestionar Modelos', 'Registrar Modelo', 'modelo agregar [nombre]', 'modelo agregar [Civic]'),
('CU10: Gestionar Modelos', 'Editar Modelo', 'modelo modificar [modelo_id; nombre]', 'modelo modificar [1; Accord]'),
('CU10: Gestionar Modelos', 'Eliminar Modelo', 'modelo eliminar [modelo_id]', 'modelo eliminar [1]'),
('CU10: Gestionar Modelos', 'Ver Modelo', 'modelo ver [modelo_id]', 'modelo ver [1]'),
('CU10: Gestionar Modelos', 'Reporte de Modelo', 'modelo reporte', 'modelo reporte'),

-- CU2: Gestionar Motor
('CU2: Gestionar Motor', 'Listar Motores', 'motor mostrar', 'motor mostrar'),
('CU2: Gestionar Motor', 'Registrar Motor', 'motor agregar [marca_id; modelo_id; numero_serie; ano; descripcion]', 'motor agregar [1; 2; XYZ9876543; 2023; Motor Toyota 2ZR-FE de 1.8L]'),
('CU2: Gestionar Motor', 'Editar Motor', 'motor modificar [motor_id; marca_id; modelo_id; numero_serie; ano; descripcion]', 'motor modificar [1; 1; 2; XYZ9876543; 2023; Motor Toyota 2ZR-FE actualizado]'),
('CU2: Gestionar Motor', 'Eliminar Motor', 'motor eliminar [motor_id]', 'motor eliminar [1]'),
('CU2: Gestionar Motor', 'Ver Motor', 'motor ver [motor_id]', 'motor ver [1]'),
('CU2: Gestionar Motor', 'Reporte de Motores', 'motor reporte', 'motor reporte'),

-- CU3: Gestionar Partes
('CU3: Gestionar Partes', 'Listar Partes', 'parte mostrar', 'parte mostrar'),
('CU3: Gestionar Partes', 'Registrar Parte', 'parte agregar [motor_id; nombre]', 'parte agregar [1; Bomba de agua]'),
('CU3: Gestionar Partes', 'Editar Parte', 'parte modificar [parte_id; motor_id; nombre]', 'parte modificar [1; 1; Bomba]'),
('CU3: Gestionar Partes', 'Eliminar Parte', 'parte eliminar [parte_id]', 'parte eliminar [1]'),
('CU3: Gestionar Partes', 'Ver Parte', 'parte ver [parte_id]', 'parte ver [1]'),
('CU3: Gestionar Partes', 'Reporte de Partes', 'parte reporte', 'parte reporte'),

-- CU2: Gestionar Productos
('CU0: Gestionar Productos', 'Listar Productos', 'producto mostrar', 'producto mostrar'),
('CU: Gestionar Productos', 'Registrar Producto', 'producto agregar [proveedor_id; nombre; descripcion; precio; stock]', 'producto agregar [3; Martillo; Martillo de acero forjado; 12.50; 100]'),
('CU: Gestionar Productos', 'Editar Producto', 'producto modificar [producto_id; proveedor_id; nombre; descripcion; precio; stock]', 'producto modificar [1; 3; Martillo; Martillo reforzado; 13.00; 120]'),
('CU: Gestionar Productos', 'Eliminar Producto', 'producto eliminar [producto_id]', 'producto eliminar [1]'),
('CU: Gestionar Productos', 'Ver Producto', 'producto ver [producto_id]', 'producto ver [1]'),
('CU: Gestionar Productos', 'Reporte de Productos', 'producto reporte', 'producto reporte'),

-- CU3: Gestionar Inventarios
('CU: Gestionar Inventarios', 'Listar Inventarios', 'inventario mostrar', 'inventario mostrar'),
('CU: Gestionar Inventarios', 'Registrar Inventario', 'inventario agregar [producto_id; cantidad; tipo_movimiento; fecha_movimiento]', 'inventario agregar [1; 10; entrada; 2024-10-01]'),
('CU: Gestionar Inventarios', 'Editar Inventario', 'inventario modificar [inventario_id; producto_id; cantidad; tipo_movimiento; fecha_movimiento]', 'inventario modificar [1; 1; 15; salida; 2024-10-02]'),
('CU: Gestionar Inventarios', 'Eliminar Inventario', 'inventario eliminar [inventario_id]', 'inventario eliminar [1]'),
('CU: Gestionar Inventarios', 'Ver Inventario', 'inventario ver [inventario_id]', 'inventario ver [1]'),
('CU: Gestionar Inventarios', 'Reporte de Inventarios', 'inventario reporte', 'inventario reporte'),

-- CU4: Gestionar Deudores
('CU4: Gestionar Deudores', 'Listar Deudores', 'deudor mostrar', 'deudor mostrar'),
('CU4: Gestionar Deudores', 'Registrar Deudor', 'deudor agregar [usuario_id; deuda; fecha_deuda]', 'deudor agregar [1; 100.00; 2024-10-05]'),
('CU4: Gestionar Deudores', 'Editar Deudor', 'deudor modificar [deudor_id; usuario_id; deuda; fecha_deuda]', 'deudor modificar [1; 1; 200.00; 2024-10-06]'),
('CU4: Gestionar Deudores', 'Eliminar Deudor', 'deudor eliminar [deudor_id]', 'deudor eliminar [1]'),
('CU4: Gestionar Deudores', 'Ver Deudor', 'deudor ver [deudor_id]', 'deudor ver [1]'),
('CU4: Gestionar Deudores', 'Reporte de Deudores', 'deudor reporte', 'deudor reporte'),

-- CU5: Gestionar Pedidos
('CU5: Gestionar Pedidos', 'Listar Pedidos', 'pedido mostrar', 'pedido mostrar'),
('CU5: Gestionar Pedidos', 'Registrar Pedido', 'pedido agregar [usuario_id; producto_id; cantidad; fecha_pedido; estado]', 'pedido agregar [1; 1; 2; 2024-10-01; pendiente]'),
('CU5: Gestionar Pedidos', 'Editar Pedido', 'pedido modificar [pedido_id; usuario_id; producto_id; cantidad; fecha_pedido; estado]', 'pedido modificar [1; 1; 1; 3; 2024-10-02; completado]'),
('CU5: Gestionar Pedidos', 'Eliminar Pedido', 'pedido eliminar [pedido_id]', 'pedido eliminar [1]'),
('CU5: Gestionar Pedidos', 'Ver Pedido', 'pedido ver [pedido_id]', 'pedido ver [1]'),
('CU5: Gestionar Pedidos', 'Reporte de Pedidos', 'pedido reporte', 'pedido reporte'),

-- CU6: Gestionar Ventas
('CU6: Gestionar Ventas', 'Listar Ventas', 'venta mostrar', 'venta mostrar'),
('CU6: Gestionar Ventas', 'Registrar Venta', 'venta agregar [pedido_id; fecha_venta; direccion_envio; monto_total]', 'venta agregar [1; 2024-10-02; Av. Libertador 123; 25.00]'),
('CU6: Gestionar Ventas', 'Editar Venta', 'venta modificar [venta_id; pedido_id; fecha_venta; direccion_envio; monto_total]', 'venta modificar [1; 1; 2024-10-03; Av. Libertador 456; 26.00]'),
('CU6: Gestionar Ventas', 'Eliminar Venta', 'venta eliminar [venta_id]', 'venta eliminar [1]'),
('CU6: Gestionar Ventas', 'Ver Venta', 'venta ver [venta_id]', 'venta ver [1]'),
('CU6: Gestionar Ventas', 'Reporte de Ventas', 'venta reporte', 'venta reporte'),

-- CU7: Gestionar Pagos
('CU7: Gestionar Pagos', 'Listar Pagos', 'pago mostrar', 'pago mostrar'),
('CU7: Gestionar Pagos', 'Registrar Pago', 'pago agregar [venta_id; monto; fecha; metodo_pago]', 'pago agregar [1; 25.00; 2024-10-02; efectivo]'),
('CU7: Gestionar Pagos', 'Editar Pago', 'pago modificar [pago_id; venta_id; monto; fecha; metodo_pago]', 'pago modificar [1; 1; 30.00; 2024-10-03; tarjeta]'),
('CU7: Gestionar Pagos', 'Eliminar Pago', 'pago eliminar [pago_id]', 'pago eliminar [1]'),
('CU7: Gestionar Pagos', 'Ver Pago', 'pago ver [pago_id]', 'pago ver [1]'),
('CU7: Gestionar Pagos', 'Reporte de Pagos', 'pago reporte', 'pago reporte');
