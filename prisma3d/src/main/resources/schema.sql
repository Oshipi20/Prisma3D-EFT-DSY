--ESQUEMA
CREATE TABLE IF NOT EXISTS cliente (
    rut       VARCHAR(10) NOT NULL,
    nombre    VARCHAR(80) NOT NULL,
    telefono  CHAR(9)     NOT NULL,
    CONSTRAINT pk_cliente PRIMARY KEY (rut)
) ENGINE=InnoDB;

-- Elemento
CREATE TABLE IF NOT EXISTS encargo (
    codigo            VARCHAR(8)  NOT NULL,   -- C5: identificador único, ej. FDM-0001
    tipo              VARCHAR(10) NOT NULL,   -- FDM, RESINA o LASER
    descripcion       VARCHAR(80) NOT NULL,
    cantidad_piezas   INT         NOT NULL,
    estado            VARCHAR(15) NOT NULL,   -- C6: lista cerrada con orden
    rut_cliente       VARCHAR(10) NOT NULL,   -- C4: llave foránea al cliente
    fdm_material      VARCHAR(10) NULL,
    fdm_gramos        INT         NULL,
    resina_tipo       VARCHAR(15) NULL,
    resina_volumen_ml INT         NULL,
    laser_material    VARCHAR(15) NULL,
    laser_minutos     INT         NULL,
    CONSTRAINT pk_encargo PRIMARY KEY (codigo),
    CONSTRAINT fk_encargo_cliente FOREIGN KEY (rut_cliente) REFERENCES cliente (rut),
    CONSTRAINT ck_encargo_tipo CHECK (tipo IN ('FDM', 'RESINA', 'LASER')),
    CONSTRAINT ck_encargo_estado CHECK (estado IN ('RECIBIDO', 'EN_PRODUCCION', 'TERMINADO', 'RETIRADO')),
    CONSTRAINT ck_encargo_cantidad CHECK (cantidad_piezas BETWEEN 1 AND 100)
) ENGINE=InnoDB;
