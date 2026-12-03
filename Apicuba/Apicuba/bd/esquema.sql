-- Sistema de Gestion de Informacion de Produccion Apicola
-- Esquema de la base de datos (seccion 8.2, Diccionario de datos). SQL de Apache Derby.
-- La aplicacion crea estas tablas automaticamente la primera vez que se ejecuta.

CREATE TABLE rol (
    id_rol SMALLINT NOT NULL PRIMARY KEY,
    nombre VARCHAR(30) NOT NULL UNIQUE
);

CREATE TABLE municipio (
    id_municipio SMALLINT NOT NULL PRIMARY KEY,
    nombre VARCHAR(30) NOT NULL UNIQUE
);

CREATE TABLE renglon (
    id_renglon SMALLINT NOT NULL PRIMARY KEY,
    nombre VARCHAR(10) NOT NULL UNIQUE,
    umbral_rendimiento DECIMAL(5,2) NOT NULL CHECK (umbral_rendimiento > 0)
);

CREATE TABLE motivo_correccion (
    id_motivo SMALLINT NOT NULL PRIMARY KEY,
    descripcion VARCHAR(40) NOT NULL UNIQUE
);

CREATE TABLE usuario (
    id_usuario INT NOT NULL GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    nombre_apellidos VARCHAR(80) NOT NULL,
    carne CHAR(11) NOT NULL UNIQUE,
    nombre_usuario VARCHAR(20) NOT NULL UNIQUE,
    contrasena_hash VARCHAR(255) NOT NULL,
    id_rol SMALLINT NOT NULL REFERENCES rol(id_rol),
    estado VARCHAR(8) DEFAULT 'Activo' NOT NULL CHECK (estado IN ('Activo','Inactivo')),
    intentos_fallidos SMALLINT DEFAULT 0 NOT NULL CHECK (intentos_fallidos BETWEEN 0 AND 3),
    fecha_creacion TIMESTAMP NOT NULL
);

CREATE TABLE productor (
    id_productor INT NOT NULL GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    registro_apicola CHAR(10) NOT NULL UNIQUE,
    carne CHAR(11) NOT NULL UNIQUE,
    nombre_apellidos VARCHAR(80) NOT NULL,
    id_municipio SMALLINT NOT NULL REFERENCES municipio(id_municipio),
    cantidad_colmenas SMALLINT NOT NULL CHECK (cantidad_colmenas BETWEEN 1 AND 5000),
    telefono CHAR(8),
    estado VARCHAR(8) DEFAULT 'Activo' NOT NULL CHECK (estado IN ('Activo','Baja'))
);

CREATE TABLE registro_produccion (
    id_registro INT NOT NULL GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    codigo CHAR(13) NOT NULL UNIQUE,
    fecha_entrega TIMESTAMP NOT NULL,
    id_productor INT NOT NULL REFERENCES productor(id_productor),
    id_renglon SMALLINT NOT NULL REFERENCES renglon(id_renglon),
    periodo_mes SMALLINT NOT NULL CHECK (periodo_mes BETWEEN 1 AND 12),
    periodo_anio SMALLINT NOT NULL CHECK (periodo_anio >= 2024),
    cantidad_kg DECIMAL(6,1) NOT NULL CHECK (cantidad_kg > 0),
    colmenas_produccion SMALLINT NOT NULL CHECK (colmenas_produccion >= 1),
    observaciones VARCHAR(300),
    rendimiento_confirmado BOOLEAN DEFAULT FALSE NOT NULL,
    estado VARCHAR(13) DEFAULT 'Registrado' NOT NULL CHECK (estado IN ('Registrado','Consolidado','En Corrección','Validado')),
    id_usuario_registro INT NOT NULL REFERENCES usuario(id_usuario),
    CONSTRAINT uq_registro UNIQUE (id_productor, id_renglon, periodo_anio, periodo_mes)
);

CREATE TABLE consolidacion (
    id_consolidacion INT NOT NULL GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    codigo VARCHAR(13) NOT NULL UNIQUE,
    periodo_mes SMALLINT NOT NULL CHECK (periodo_mes BETWEEN 1 AND 12),
    periodo_anio SMALLINT NOT NULL CHECK (periodo_anio >= 2024),
    version SMALLINT DEFAULT 1 NOT NULL,
    estado VARCHAR(23) NOT NULL CHECK (estado IN ('Pendiente de Validación','Validada','Corrección Solicitada','Sustituida')),
    id_usuario_consolida INT NOT NULL REFERENCES usuario(id_usuario),
    fecha_consolidacion TIMESTAMP NOT NULL,
    CONSTRAINT uq_consolidacion UNIQUE (periodo_anio, periodo_mes, version)
);

CREATE TABLE consolidacion_total (
    id_consolidacion INT NOT NULL REFERENCES consolidacion(id_consolidacion),
    id_renglon SMALLINT NOT NULL REFERENCES renglon(id_renglon),
    productores_reportaron SMALLINT NOT NULL CHECK (productores_reportaron >= 0),
    total_kg DECIMAL(10,1) NOT NULL CHECK (total_kg >= 0),
    PRIMARY KEY (id_consolidacion, id_renglon)
);

CREATE TABLE consolidacion_registro (
    id_consolidacion INT NOT NULL REFERENCES consolidacion(id_consolidacion),
    id_registro INT NOT NULL REFERENCES registro_produccion(id_registro),
    PRIMARY KEY (id_consolidacion, id_registro)
);

CREATE TABLE validacion_firma (
    id_validacion INT NOT NULL GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    id_consolidacion INT NOT NULL UNIQUE REFERENCES consolidacion(id_consolidacion),
    id_usuario INT NOT NULL REFERENCES usuario(id_usuario),
    fecha_firma TIMESTAMP NOT NULL,
    observaciones VARCHAR(500),
    codigo_verificacion CHAR(64) NOT NULL
);

CREATE TABLE solicitud_correccion (
    id_solicitud INT NOT NULL GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    id_consolidacion INT NOT NULL UNIQUE REFERENCES consolidacion(id_consolidacion),
    id_usuario INT NOT NULL REFERENCES usuario(id_usuario),
    fecha_solicitud TIMESTAMP NOT NULL,
    id_motivo SMALLINT NOT NULL REFERENCES motivo_correccion(id_motivo),
    descripcion VARCHAR(500) NOT NULL
);

CREATE TABLE solicitud_registro (
    id_solicitud INT NOT NULL REFERENCES solicitud_correccion(id_solicitud),
    id_registro INT NOT NULL REFERENCES registro_produccion(id_registro),
    PRIMARY KEY (id_solicitud, id_registro)
);

CREATE TABLE proyeccion (
    id_proyeccion INT NOT NULL GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    anio SMALLINT NOT NULL CHECK (anio BETWEEN 2026 AND 2030),
    id_renglon SMALLINT NOT NULL REFERENCES renglon(id_renglon),
    produccion_t DECIMAL(6,2) NOT NULL CHECK (produccion_t > 0),
    documento_referencia VARCHAR(120) NOT NULL,
    observaciones VARCHAR(300),
    CONSTRAINT uq_proyeccion UNIQUE (anio, id_renglon)
);

CREATE TABLE traza_auditoria (
    id_traza BIGINT NOT NULL GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    fecha_hora TIMESTAMP NOT NULL,
    id_usuario INT REFERENCES usuario(id_usuario),
    nombre_usuario VARCHAR(20) NOT NULL,
    accion VARCHAR(30) NOT NULL,
    entidad VARCHAR(30) NOT NULL,
    id_objeto VARCHAR(20),
    valor_anterior CLOB,
    valor_nuevo CLOB
);

-- Catalogos (seccion 2.2)
INSERT INTO rol VALUES (1, 'Personal de Informática');
INSERT INTO rol VALUES (2, 'Responsable de la UEB');
INSERT INTO rol VALUES (3, 'Especialista CIAPI/UPR');
INSERT INTO rol VALUES (4, 'Especialista Apicuba');
INSERT INTO municipio VALUES (1, 'Consolación del Sur');
INSERT INTO municipio VALUES (2, 'Guane');
INSERT INTO municipio VALUES (3, 'La Palma');
INSERT INTO municipio VALUES (4, 'Los Palacios');
INSERT INTO municipio VALUES (5, 'Mantua');
INSERT INTO municipio VALUES (6, 'Minas de Matahambre');
INSERT INTO municipio VALUES (7, 'Pinar del Río');
INSERT INTO municipio VALUES (8, 'San Juan y Martínez');
INSERT INTO municipio VALUES (9, 'San Luis');
INSERT INTO municipio VALUES (10, 'Sandino');
INSERT INTO municipio VALUES (11, 'Viñales');
INSERT INTO renglon VALUES (1, 'Miel', 30.00);
INSERT INTO renglon VALUES (2, 'Cera', 2.00);
INSERT INTO renglon VALUES (3, 'Propóleo', 0.50);
INSERT INTO motivo_correccion VALUES (1, 'Cantidad fuera de rango');
INSERT INTO motivo_correccion VALUES (2, 'Período incorrecto');
INSERT INTO motivo_correccion VALUES (3, 'Productor incorrecto');
INSERT INTO motivo_correccion VALUES (4, 'Renglón incorrecto');
INSERT INTO motivo_correccion VALUES (5, 'Registro duplicado');
INSERT INTO motivo_correccion VALUES (6, 'Otro');
