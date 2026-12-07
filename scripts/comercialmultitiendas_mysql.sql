
CREATE DATABASE IF NOT EXISTS multitiendas_sur
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE multitiendas_sur;

CREATE USER IF NOT EXISTS 'multitiendas_app'@'localhost' IDENTIFIED BY 'cambiar_esta_clave';
GRANT SELECT, INSERT, UPDATE, DELETE ON multitiendas_sur.* TO 'multitiendas_app'@'localhost';
FLUSH PRIVILEGES;


DROP TABLE IF EXISTS retiro_agencia;
DROP TABLE IF EXISTS despacho_domicilio;
DROP TABLE IF EXISTS retiro_tienda;
DROP TABLE IF EXISTS pedido;
DROP TABLE IF EXISTS cliente;
DROP TABLE IF EXISTS tipo_pedido;



CREATE TABLE tipo_pedido (
    prefijo     CHAR(3)      NOT NULL,
    descripcion VARCHAR(40)  NOT NULL,

    CONSTRAINT pk_tipo_pedido PRIMARY KEY (prefijo)
);



-- TABLAS PRINCIPALES

CREATE TABLE cliente (
    rut              INT UNSIGNED  NOT NULL,
    rutdv            CHAR(1)       NOT NULL,
    primer_nombre    VARCHAR(80)   NOT NULL,
    segundo_nombre   VARCHAR(80)   NULL,
    primer_apellido  VARCHAR(80)   NOT NULL,
    segundo_apellido VARCHAR(80)   NULL,
    fono             INT UNSIGNED  NOT NULL,
    email            VARCHAR(100)  NOT NULL,

    CONSTRAINT pk_cliente PRIMARY KEY (rut)
);


CREATE TABLE pedido (
    prefijo         CHAR(3)        NOT NULL,
    codigo_pedido   INT UNSIGNED   NOT NULL,
    rut             INT UNSIGNED   NOT NULL,
    fecha_pago      DATE           NOT NULL,
    monto_compra    DECIMAL(12,2)  NOT NULL,
    estado          VARCHAR(20)    NOT NULL,

    CONSTRAINT pk_pedido PRIMARY KEY (prefijo, codigo_pedido),
    CONSTRAINT fk_pedido_tipo
        FOREIGN KEY (prefijo) REFERENCES tipo_pedido (prefijo),
    CONSTRAINT fk_pedido_cliente
        FOREIGN KEY (rut) REFERENCES cliente (rut)
            ON DELETE RESTRICT ON UPDATE RESTRICT,

    INDEX idx_pedido_cliente_estado (rut, estado),
    INDEX idx_pedido_tipo_estado (prefijo, estado)
);


CREATE TABLE retiro_tienda (
    prefijo       CHAR(3)       NOT NULL,
    codigo_pedido INT UNSIGNED  NOT NULL,
    sucursal      VARCHAR(50)   NOT NULL,
    codigo_retiro CHAR(9)       NOT NULL,
    plazo_retiro  INT(1)        NOT NULL,

    CONSTRAINT pk_retiro_tienda PRIMARY KEY (prefijo, codigo_pedido),
    CONSTRAINT fk_retiro_tienda_pedido
       FOREIGN KEY (prefijo, codigo_pedido) REFERENCES pedido (prefijo, codigo_pedido),
    CONSTRAINT ck_retiro_tienda_tipo CHECK (prefijo = 'RT-')
);


CREATE TABLE despacho_domicilio (
    prefijo       CHAR(3)        NOT NULL,
    codigo_pedido INT UNSIGNED   NOT NULL,
    region        VARCHAR(60)    NOT NULL,
    comuna        VARCHAR(40)    NOT NULL,
    direccion     VARCHAR(100)   NOT NULL,
    peso_kg       DECIMAL(7,2)   NOT NULL,
    volumen_m3    DECIMAL(3,2)    NOT NULL,

    CONSTRAINT pk_despacho_domicilio PRIMARY KEY (prefijo, codigo_pedido),
    CONSTRAINT fk_despacho_pedido
        FOREIGN KEY (prefijo, codigo_pedido) REFERENCES pedido (prefijo, codigo_pedido),
    CONSTRAINT ck_despacho_tipo CHECK (prefijo = 'DM-')
);


CREATE TABLE retiro_agencia (
    prefijo       CHAR(3)        NOT NULL,
    codigo_pedido INT UNSIGNED   NOT NULL,
    agencia       VARCHAR(20)    NOT NULL,
    sucursal      VARCHAR(100)   NOT NULL,
    peso_kg       DECIMAL(7,2)   NOT NULL,
    plazo_retiro  INT(1)         NOT NULL,

    CONSTRAINT pk_retiro_agencia PRIMARY KEY (prefijo, codigo_pedido),
    CONSTRAINT fk_retiro_agencia_pedido
        FOREIGN KEY (prefijo, codigo_pedido) REFERENCES pedido (prefijo, codigo_pedido),
    CONSTRAINT ck_retiro_agencia_tipo CHECK (prefijo = 'AG-')
);







-- DATOS DE PRUEBA

INSERT INTO tipo_pedido (prefijo, descripcion) VALUES
    ('RT-', 'Retiro en tienda'),
    ('DM-', 'Despacho a domicilio'),
    ('AG-', 'Retiro en agencia courier');

INSERT INTO cliente (rut, rutdv, primer_nombre, segundo_nombre, primer_apellido, segundo_apellido, fono, email) VALUES
    (12345678, '5', 'Camila',  'Andrea',  'Rojas',    'Soto',     912345678, 'camila.rojas@correo.cl'),
    (15234567, '4', 'Matías',  'Ignacio', 'Fuentes',  'Vera',     923456789, 'matias.fuentes@correo.cl'),
    (17890123, '0', 'Javiera', 'Paz',     'Contreras','Mora',     934567890, 'javiera.contreras@correo.cl'),
    (18456789, 'K', 'Diego',   'Alonso',  'Navarro',  'Pizarro',  945678901, 'diego.navarro@correo.cl'),
    (19876543, '0', 'Valentina','Sofía',  'Herrera',  'Lagos',    956789012, 'valentina.herrera@correo.cl');

-- CAMILA PARA PROBAR EL LIMITE DE MAS DE 8 Y JAVIERA SIN PEDIDOS PARA LA ELIMINACIONNN
INSERT INTO pedido (prefijo, codigo_pedido, rut, fecha_pago, monto_compra, estado) VALUES
    ('RT-', 1, 12345678, '2026-11-20', 159990.00, 'Pagado'),
    ('RT-', 2, 12345678, '2026-11-21',  89990.00, 'En preparación'),
    ('RT-', 3, 12345678, '2026-11-22',  45000.00, 'Listo'),
    ('DM-', 1, 12345678, '2026-11-23', 329990.00, 'Pagado'),
    ('DM-', 2, 12345678, '2026-11-24', 249990.00, 'En preparación'),
    ('AG-', 1, 12345678, '2026-11-25',  74990.00, 'Pagado'),
    ('AG-', 2, 12345678, '2026-11-26', 119990.00, 'Listo'),
    ('RT-', 4, 15234567, '2026-11-10',  59990.00, 'Entregado'),
    ('DM-', 3, 15234567, '2026-11-27', 499990.00, 'Listo'),
    ('AG-', 3, 17890123, '2026-11-28',  38990.00, 'En preparación'),
    ('DM-', 4, 17890123, '2026-11-05', 189990.00, 'Entregado'),
    ('RT-', 5, 18456789, '2026-12-01',  25990.00, 'Pagado');

INSERT INTO retiro_tienda (prefijo, codigo_pedido, sucursal, codigo_retiro, plazo_retiro) VALUES
    ('RT-', 1, 'Santiago',   '482910357', 5),
    ('RT-', 2, 'Maipú',      '731504926', 3),
    ('RT-', 3, 'Viña',       '195837402', 7),
    ('RT-', 4, 'Coquimbo',  '604291875', 2),
    ('RT-', 5, 'Concepción', '358026149', 4);

INSERT INTO despacho_domicilio (prefijo, codigo_pedido, region, comuna, direccion, peso_kg, volumen_m3) VALUES
    ('DM-', 1, 'Metropolitana de Santiago', 'Providencia',  'Av. Providencia 1234, depto 501', 12.50, 0.35),
    ('DM-', 2, 'Valparaíso',                'Viña del Mar', 'Calle Valparaíso 456',            4.20, 0.12),
    ('DM-', 3, 'Biobío',                    'Concepción',   'Barros Arana 789',               28.00, 0.90),
    ('DM-', 4, 'Los Lagos',                 'Puerto Montt', 'Av. Angelmó 321',                 6.75, 0.20);

INSERT INTO retiro_agencia (prefijo, codigo_pedido, agencia, sucursal, peso_kg, plazo_retiro) VALUES
    ('AG-', 1, 'Starken',     'Sucursal Temuco Centro',   2.30 , 6),
    ('AG-', 2, 'Chilexpress', 'Sucursal Antofagasta Sur', 9.80, 8),
    ('AG-', 3, 'Starken',     'Sucursal Rancagua Centro', 1.10, 4);

