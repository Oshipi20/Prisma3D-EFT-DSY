-- SET NAMES hace que las tildes se guarden bien aunque la consola que ejecuta el script no use UTF-8.
SET NAMES utf8mb4;

INSERT IGNORE INTO cliente (rut, nombre, telefono) VALUES
    ('12345678-5', 'Camila Rojas Soto',     '912345678'),
    ('18765432-K', 'Matías Fuentes Díaz',   '987654321'),
    ('9876543-2',  'Valentina Muñoz Pérez', '956781234');

INSERT IGNORE INTO encargo (codigo, tipo, descripcion, cantidad_piezas, estado, rut_cliente,
                            fdm_material, fdm_gramos, resina_tipo, resina_volumen_ml, laser_material, laser_minutos) VALUES
    ('FDM-0001', 'FDM',    'Soporte de audífonos',        2, 'RECIBIDO',      '12345678-5', 'PLA',      120, NULL,        NULL, NULL,       NULL),
    ('FDM-0002', 'FDM',    'Carcasa para Raspberry Pi',   1, 'EN_PRODUCCION', '18765432-K', 'ABS',      200, NULL,        NULL, NULL,       NULL),
    ('FDM-0003', 'FDM',    'Engranajes de repuesto',      6, 'TERMINADO',     '9876543-2',  'PETG',      35, NULL,        NULL, NULL,       NULL),
    ('RES-0001', 'RESINA', 'Miniatura de dragón',         1, 'EN_PRODUCCION', '12345678-5', NULL,        NULL, 'Estándar',   40, NULL,       NULL),
    ('RES-0002', 'RESINA', 'Set de peones de ajedrez',    8, 'RECIBIDO',      '12345678-5', NULL,        NULL, 'Resistente', 15, NULL,       NULL),
    ('RES-0003', 'RESINA', 'Prótesis de maqueta',         1, 'TERMINADO',     '18765432-K', NULL,        NULL, 'Flexible',   60, NULL,       NULL),
    ('RES-0004', 'RESINA', 'Joyero decorativo',           2, 'RECIBIDO',      '9876543-2',  NULL,        NULL, 'Estándar',   80, NULL,       NULL),
    ('RES-0005', 'RESINA', 'Figura de anime',             1, 'RECIBIDO',      '9876543-2',  NULL,        NULL, 'Estándar',   55, NULL,       NULL),
    ('RES-0006', 'RESINA', 'Llavero personalizado',      10, 'RETIRADO',      '18765432-K', NULL,        NULL, 'Estándar',    8, NULL,       NULL),
    ('LAS-0001', 'LASER',  'Letrero de oficina',          1, 'RECIBIDO',      '18765432-K', NULL,        NULL, NULL,       NULL, 'Acrílico',    25),
    ('LAS-0002', 'LASER',  'Posavasos grabados',         12, 'EN_PRODUCCION', '9876543-2',  NULL,        NULL, NULL,       NULL, 'MDF',          6),
    ('LAS-0003', 'LASER',  'Maqueta de casa',             1, 'RETIRADO',      '12345678-5', NULL,        NULL, NULL,       NULL, 'Cartón',     90);
