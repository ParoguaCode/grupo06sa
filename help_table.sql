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
('CU1: Gestionar Usuarios', 'Registrar Usuario', 'usuario agregar [name; email; telefono; direccion; rol_id(1=propietario,2=mecanico)]', 'usuario agregar [Juan Prop; user@example.com; 77712345; Calle Falsa 123; 1]'),
('CU1: Gestionar Usuarios', 'Editar Usuario', 'usuario modificar [usuario_id; name; email; telefono; direccion; rol_id(1=propietario,2=mecanico)]', 'usuario modificar [1; Pedro Mec; pedro.mec@example.com; 77798765; Av. Central 456; 2]'),
('CU1: Gestionar Usuarios', 'Eliminar Usuario', 'usuario eliminar [usuario_id]', 'usuario eliminar [1]'),
('CU1: Gestionar Usuarios', 'Ver Usuario', 'usuario ver [usuario_id]', 'usuario ver [1]'),
('CU1: Gestionar Usuarios', 'Reporte de Usuario', 'usuario reporte', 'usuario reporte'),

-- Gestionar Marcas
('CU2: Gestionar Marcas', 'Listar Marcas', 'marca mostrar', 'marca mostrar'),
('CU2: Gestionar Marcas', 'Registrar Marca', 'marca agregar [nombre]', 'marca agregar [Toyota]'),
('CU2: Gestionar Marcas', 'Editar Marca', 'marca modificar [marca_id; nombre]', 'marca modificar [1; Honda]'),
('CU2: Gestionar Marcas', 'Eliminar Marca', 'marca eliminar [marca_id]', 'marca eliminar [1]'),
('CU2: Gestionar Marcas', 'Ver Marca', 'marca ver [marca_id]', 'marca ver [1]'),
('CU2: Gestionar Marcas', 'Reporte de Marca', 'marca reporte', 'marca reporte'),

-- Gestionar Clientes
('CU2: Gestionar Clientes', 'Listar Clientes', 'cliente mostrar', 'cliente mostrar'),
('CU2: Gestionar Clientes', 'Registrar Cliente', 'cliente agregar [nombre; telefono]', 'cliente agregar [Juan Perez; 77712345]'),
('CU2: Gestionar Clientes', 'Editar Cliente', 'cliente modificar [cliente_id; nombre; telefono]', 'cliente modificar [1; Juan Perez; 77754321]'),
('CU2: Gestionar Clientes', 'Eliminar Cliente', 'cliente eliminar [cliente_id]', 'cliente eliminar [1]'),
('CU2: Gestionar Clientes', 'Ver Cliente', 'cliente ver [cliente_id]', 'cliente ver [1]'),
('CU2: Gestionar Clientes', 'Reporte de Clientes', 'cliente reporte', 'cliente reporte'),

-- Gestionar Modelos
('CU2: Gestionar Modelos', 'Listar Modelos', 'modelo mostrar', 'modelo mostrar'),
('CU2: Gestionar Modelos', 'Registrar Modelo', 'modelo agregar [nombre]', 'modelo agregar [Civic]'),
('CU2: Gestionar Modelos', 'Editar Modelo', 'modelo modificar [modelo_id; nombre]', 'modelo modificar [1; Accord]'),
('CU2: Gestionar Modelos', 'Eliminar Modelo', 'modelo eliminar [modelo_id]', 'modelo eliminar [1]'),
('CU2: Gestionar Modelos', 'Ver Modelo', 'modelo ver [modelo_id]', 'modelo ver [1]'),
('CU2: Gestionar Modelos', 'Reporte de Modelo', 'modelo reporte', 'modelo reporte'),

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
('CU4: Gestionar Servicios', 'Listar Servicios', 'servicio mostrar', 'servicio mostrar'),
('CU4: Gestionar Servicios', 'Registrar Servicio', 'servicio agregar [nombre; descripcion; costo]', 'servicio agregar [Alineación; Ajuste básico de dirección; 120.00]'),
('CU4: Gestionar Servicios', 'Editar Servicio', 'servicio modificar [servicio_id; nombre; descripcion; costo]', 'servicio modificar [1; Balanceo; Balanceo y revisión; 140.00]'),
('CU4: Gestionar Servicios', 'Eliminar Servicio', 'servicio eliminar [servicio_id]', 'servicio eliminar [1]'),
('CU4: Gestionar Servicios', 'Ver Servicio', 'servicio ver [servicio_id]', 'servicio ver [2]'),
('CU4: Gestionar Servicios', 'Reporte de Servicios', 'servicio reporte', 'servicio reporte'),

-- CU5: Gestionar OrdenTrabajos
('CU5: Gestionar OrdenTrabajos', 'Listar OrdenTrabajos', 'ordentrabajo mostrar', 'ordentrabajo mostrar'),
('CU5: Gestionar OrdenTrabajos', 'Registrar OrdenTrabajo', 'ordentrabajo agregar [cliente_id; usuario_id; motor_id; descripcion]', 'ordentrabajo agregar [1; 3; 2; cepillado culata]'),
('CU5: Gestionar OrdenTrabajos', 'Editar OrdenTrabajo', 'ordentrabajo modificar [orden_id; cliente_id; usuario_id; motor_id; estado; descripcion]', 'ordentrabajo modificar [1; 5; 3; 2; proceso; cambio de culata]'),
('CU5: Gestionar OrdenTrabajos', 'Eliminar OrdenTrabajo', 'ordentrabajo eliminar [orden_id]', 'ordentrabajo eliminar [1]'),
('CU5: Gestionar OrdenTrabajos', 'Ver OrdenTrabajo', 'ordentrabajo ver [orden_id]', 'ordentrabajo ver [1]'),
('CU5: Gestionar OrdenTrabajos', 'Reporte de OrdenTrabajos (Estados)', 'ordentrabajo reporte', 'ordentrabajo reporte'),
('CU5: Gestionar OrdenTrabajos', 'Reporte de Ingresos por Mecánico', 'ordentrabajo reporte [barras_mecanico]', 'ordentrabajo reporte [barras_mecanico]'),
('CU5: Gestionar OrdenTrabajos', 'Reporte de Ingresos por Mes', 'ordentrabajo reporte [lineas_mes]', 'ordentrabajo reporte [lineas_mes]'),

-- CU6: Gestionar Incidencias
('CU6: Gestionar Incidencias', 'Listar Incidencias', 'deudor incidencia', 'deudor incidencia'),
('CU6: Gestionar Incidencias', 'Registrar Incidencia', 'incidencia agregar [orden_id; estado; descripcion]', 'incidencia agregar [3; en proceso; consumo de aceite]'),
('CU6: Gestionar Incidencias', 'Editar Incidencia', 'incidencia modificar [incidencia_id; estado; descripcion]', 'deudor modificar [1;cerrado;baja presion]'),
('CU6: Gestionar Incidencias', 'Eliminar Incidencia', 'incidencia eliminar [incidencia_id]', 'incidencia eliminar [1]'),
('CU6: Gestionar Incidencias', 'Ver Incidencia', 'incidencia ver [incidencia_id]', 'incidencia ver [1]'),
('CU6: Gestionar Incidencias', 'Reporte de Incidencias', 'incidencia reporte', 'incidencia reporte'),

('CU7: Gestionar Pagos y Facturación', 'Listar Planes de Pago', 'planpago mostrar', 'planpago mostrar'),
('CU7: Gestionar Pagos y Facturación', 'Registrar Plan de Pago', 'planpago agregar [orden_trabajo_id; monto_total; numero_cuotas; monto_por_cuota; fecha_inicio; fecha_fin; estado; observacion]', 'planpago agregar [3; 1000; 4; 250; 2025-11-01; 2026-02-01; Activo; Plan a 4 cuotas]'),
('CU7: Gestionar Pagos y Facturación', 'Editar Plan de Pago', 'planpago modificar [plan_id; estado; observacion]', 'planpago modificar [1; Completado; Todas las cuotas pagadas]'),
('CU7: Gestionar Pagos y Facturación', 'Eliminar Plan de Pago', 'planpago eliminar [plan_id]', 'planpago eliminar [1]'),
('CU7: Gestionar Pagos y Facturación', 'Ver Plan de Pago', 'planpago ver [plan_id]', 'planpago ver [1]'),
('CU7: Gestionar Pagos y Facturación', 'Reporte de Planes de Pago', 'planpago reporte', 'planpago reporte'),

('CU7: Gestionar Pagos y Facturación', 'Listar Pagos', 'pago mostrar', 'pago mostrar'),
('CU7: Gestionar Pagos y Facturación', 'Registrar Pago', 'pago agregar [plan_pago_id; numero_cuota; monto; fecha_pago; metodo_pago; estado; referencia]', 'pago agregar [1; 2; 250; 2025-12-05; Transferencia; Pagado; TRX-002]'),
('CU7: Gestionar Pagos y Facturación', 'Editar Pago', 'pago modificar [pago_id; estado; referencia]', 'pago modificar [2; Pagado; TRX-002]'),
('CU7: Gestionar Pagos y Facturación', 'Eliminar Pago', 'pago eliminar [pago_id]', 'pago eliminar [1]'),
('CU7: Gestionar Pagos y Facturación', 'Ver Pago', 'pago ver [pago_id]', 'pago ver [1]'),
('CU7: Gestionar Pagos y Facturación', 'Reporte de Pagos', 'pago reporte', 'pago reporte'),

('CU7: Gestionar Pagos y Facturación', 'Listar Facturas', 'factura mostrar', 'factura mostrar'),
('CU7: Gestionar Pagos y Facturación', 'Registrar Factura', 'factura agregar [pago_id; numero_factura; monto_total; descripcion; estado; nro_autorizacion]', 'factura agregar [1; FAC-2001; 250; Segunda cuota de reparación; Emitida; AUTH-XYZ-002]'),
('CU7: Gestionar Pagos y Facturación', 'Editar Factura', 'factura modificar [factura_id; estado]', 'factura modificar [1; Anulada]'),
('CU7: Gestionar Pagos y Facturación', 'Eliminar Factura', 'factura eliminar [factura_id]', 'factura eliminar [1]'),
('CU7: Gestionar Pagos y Facturación', 'Ver Factura', 'factura ver [factura_id]', 'factura ver [1]'),
('CU7: Gestionar Pagos y Facturación', 'Reporte de Facturación', 'factura reporte', 'factura reporte'),

('CU8: Reportes y Estadisticas', 'Listar Reportes', 'reporte mostrar', 'reporte mostrar'),
('CU8: Reportes y Estadisticas', 'Registrar Reporte', 'reporte agregar [orden_trabajo_id; fecha_emision; descripcion; estado; observaciones]', 'reporte agregar [1; 2025-11-03; Reporte inicial de revisión general del motor Toyota 1NZ-FE; emitido; Pendiente de entrega al cliente]'),
('CU8: Reportes y Estadisticas', 'Editar Reporte', 'reporte modificar [reporte_id; estado; observaciones]', 'reporte modificar [1; entregado; Cliente informado sobre avance del trabajo]'),
('CU8: Reportes y Estadisticas', 'Eliminar Reporte', 'reporte eliminar [reporte_id]', 'reporte eliminar [1]'),
('CU8: Reportes y Estadisticas', 'Ver Reporte', 'reporte ver [reporte_id]', 'reporte ver [1]');

INSERT INTO Help (cu, accion, parametros, ejemplo) VALUES
('CU5: Gestionar OrdenTrabajoServicios', 'Listar OrdenTrabajoServicios', 'ordentrabajoservicio mostrar', 'ordentrabajoservicio mostrar'),
('CU5: Gestionar OrdenTrabajoServicios', 'Registrar OrdenTrabajoServicio', 'ordentrabajoservicio agregar [orden_trabajo_id; servicio_id; cantidad; precio]', 'ordentrabajoservicio agregar [1; 2; 3; 120.00]'),
('CU5: Gestionar OrdenTrabajoServicios', 'Editar OrdenTrabajoServicio', 'ordentrabajoservicio modificar [id; orden_trabajo_id; servicio_id; cantidad; precio]', 'ordentrabajoservicio modificar [4; 1; 2; 4; 130.00]'),
('CU5: Gestionar OrdenTrabajoServicios', 'Eliminar OrdenTrabajoServicio', 'ordentrabajoservicio eliminar [id]', 'ordentrabajoservicio eliminar [4]'),
('CU5: Gestionar OrdenTrabajoServicios', 'Ver OrdenTrabajoServicio', 'ordentrabajoservicio ver [id]', 'ordentrabajoservicio ver [4]');

