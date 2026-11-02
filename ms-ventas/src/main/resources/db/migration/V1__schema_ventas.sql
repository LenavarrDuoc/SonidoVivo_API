-- 1. VENTAS
CREATE TABLE VENTAS (
                        id_venta            INT AUTO_INCREMENT PRIMARY KEY,
                        codigo_seguimiento  VARCHAR(20) NOT NULL UNIQUE,
                        id_usuario          INT NOT NULL,
                        subtotal            INT NOT NULL,
                        iva                 INT NOT NULL,
                        total               INT NOT NULL,
                        estado_envio        VARCHAR(30) NOT NULL DEFAULT 'Registrado',
                        fecha_venta         DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,

                        CONSTRAINT chk_subtotal_pos
                            CHECK (subtotal >= 0),

                        CONSTRAINT chk_iva_pos
                            CHECK (iva >= 0),

                        CONSTRAINT chk_total_pos
                            CHECK (total >= 0),

                        CONSTRAINT chk_estado_envio
                            CHECK (estado_envio IN ('Registrado', 'En Proceso', 'Enviado', 'Entregado'))
) ENGINE=InnoDB;

-- 2. VENTA DETALLE
CREATE TABLE VENTA_DETALLE (
                               id_detalle          INT AUTO_INCREMENT PRIMARY KEY,
                               id_venta            INT NOT NULL,
                               id_producto         INT NOT NULL,
                               precio_unitario     INT NOT NULL,
                               cantidad            INT NOT NULL,
                               subtotal_linea      INT NOT NULL,

                               CONSTRAINT fk_detalles_ventas
                                   FOREIGN KEY (id_venta) REFERENCES VENTAS(id_venta)
                                       ON DELETE CASCADE,

                               CONSTRAINT chk_cantidad_detalle
                                   CHECK (cantidad > 0),

                               CONSTRAINT chk_precio_unitario
                                   CHECK (precio_unitario >= 0),

                               CONSTRAINT chk_subtotal_linea
                                   CHECK (subtotal_linea >= 0)
) ENGINE=InnoDB;