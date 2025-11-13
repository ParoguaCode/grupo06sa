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

-- CU4: Gestionar Servicios
('CU0: Gestionar Servicios', 'Listar Servicios', 'servicio mostrar', 'servicio mostrar'),
('CU: Gestionar Servicios', 'Registrar Servicio', 'servicio agregar [orden_id; descripcion; precio]', 'servicio agregar [1; cambio de valvulas; 150]'),
('CU: Gestionar Servicios', 'Editar Servicio', 'servicio modificar [servicio_id; orden_id; descripcion; precio]', 'servicio modificar [1; 1; cambio de valvulas; 200]'),
('CU: Gestionar Servicios', 'Eliminar Servicio', 'servicio eliminar [servicio_id]', 'servicio eliminar [1]'),
('CU: Gestionar Servicios', 'Ver Servicio', 'servicio ver [servicio_id]', 'servicio ver [2]'),
('CU: Gestionar Servicios', 'Reporte de Servicios', 'servicio reporte', 'servicio reporte'),

-- CU5: Gestionar OrdenTrabajos
('CU5: Gestionar OrdenTrabajos', 'Listar OrdenTrabajos', 'ordentrabajo mostrar', 'ordentrabajo mostrar'),
('CU5: Gestionar OrdenTrabajos', 'Registrar OrdenTrabajo', 'ordentrabajo agregar [cliente_id; mecanico_id; descripcion]', 'ordentrabajo agregar [1; 3; cepillado culata]'),
('CU5: Gestionar OrdenTrabajos', 'Editar OrdenTrabajo', 'ordentrabajo modificar [orden_id; cliente_id; mecanico_id; estado; descripcion]"', 'ordentrabajo modificar [1;5; 3;en_progreso;cambio de culata]'),
('CU5: Gestionar OrdenTrabajos', 'Eliminar OrdenTrabajo', 'ordentrabajo eliminar [orden_id]', 'ordentrabajo eliminar [1]'),
('CU5: Gestionar OrdenTrabajos', 'Ver OrdenTrabajo', 'ordentrabajo ver [orden_id]', 'ordentrabajo ver [1]'),
('CU5: Gestionar OrdenTrabajos', 'Reporte de OrdenTrabajos', 'ordentrabajo reporte', 'ordentrabajo reporte'),

-- CU6: Gestionar Incidencias
('CU6: Gestionar Incidencias', 'Listar Incidencias', 'deudor incidencia', 'deudor incidencia'),
('CU6: Gestionar Incidencias', 'Registrar Incidencia', 'incidencia agregar [orden_id; estado; descripcion]', 'incidencia agregar [3; en proceso; consumo de aceite]'),
('CU6: Gestionar Incidencias', 'Editar Incidencia', 'incidencia modificar [incidencia_id; estado; descripcion]', 'deudor modificar [1;cerrado;baja presion]'),
('CU6: Gestionar Incidencias', 'Eliminar Incidencia', 'incidencia eliminar [incidencia_id]', 'incidencia eliminar [1]'),
('CU6: Gestionar Incidencias', 'Ver Incidencia', 'incidencia ver [incidencia_id]', 'incidencia ver [1]'),
('CU6: Gestionar Incidencias', 'Reporte de Incidencias', 'incidencia reporte', 'incidencia reporte'),

-- CU: Gestionar Pedidos
('CU5: Gestionar Pedidos', 'Listar Pedidos', 'pedido mostrar', 'pedido mostrar'),
('CU5: Gestionar Pedidos', 'Registrar Pedido', 'pedido agregar [usuario_id; producto_id; cantidad; fecha_pedido; estado]', 'pedido agregar [1; 1; 2; 2024-10-01; pendiente]'),
('CU5: Gestionar Pedidos', 'Editar Pedido', 'pedido modificar [pedido_id; usuario_id; producto_id; cantidad; fecha_pedido; estado]', 'pedido modificar [1; 1; 1; 3; 2024-10-02; completado]'),
('CU5: Gestionar Pedidos', 'Eliminar Pedido', 'pedido eliminar [pedido_id]', 'pedido eliminar [1]'),
('CU5: Gestionar Pedidos', 'Ver Pedido', 'pedido ver [pedido_id]', 'pedido ver [1]'),
('CU5: Gestionar Pedidos', 'Reporte de Pedidos', 'pedido reporte', 'pedido reporte'),

-- CU: Gestionar Pagos
('CU7: Gestionar Pagos', 'Listar Pagos', 'pago mostrar', 'pago mostrar'),
('CU7: Gestionar Pagos', 'Registrar Pago', 'pago agregar [venta_id; monto; fecha; metodo_pago]', 'pago agregar [1; 25.00; 2024-10-02; efectivo]'),
('CU7: Gestionar Pagos', 'Editar Pago', 'pago modificar [pago_id; venta_id; monto; fecha; metodo_pago]', 'pago modificar [1; 1; 30.00; 2024-10-03; tarjeta]'),
('CU7: Gestionar Pagos', 'Eliminar Pago', 'pago eliminar [pago_id]', 'pago eliminar [1]'),
('CU7: Gestionar Pagos', 'Ver Pago', 'pago ver [pago_id]', 'pago ver [1]'),
('CU7: Gestionar Pagos', 'Reporte de Pagos', 'pago reporte', 'pago reporte');
