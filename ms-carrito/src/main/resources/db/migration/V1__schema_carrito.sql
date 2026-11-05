-- 1. CARRITOS
CREATE TABLE CARRITO (
                          id_carrito          INT AUTO_INCREMENT PRIMARY KEY,
                          id_usuario          INT      NOT NULL UNIQUE,
                          fecha_actualizacion DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- 2. CARRITO DETALLE
CREATE TABLE CARRITO_DETALLE (
                                 id_carrito          INT PRIMARY KEY,
                                 id_producto         INT NOT NULL,
                                 cantidad            INT NOT NULL,

                                 CONSTRAINT fk_carrito_detalle_carrito
                                     FOREIGN KEY (id_carrito) REFERENCES CARRITOS(id_carrito)
                                         ON DELETE CASCADE,

                                 CONSTRAINT fk_carrito_detalle_producto
                                     FOREIGN KEY (id_carrito) REFERENCES CARRITOS(id_carrito)
                                         ON DELETE CASCADE,

                                 CONSTRAINT uq_carrito_producto
                                     UNIQUE (id_carrito, id_producto),

                                 CONSTRAINT chk_cantidad_item
                                     CHECK (cantidad > 0)
) ENGINE=InnoDB;