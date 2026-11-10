-- 1. CATEGORIAS PRODUCTOS
CREATE TABLE CATEGORIAS_PRODUCTOS (
    id_categoria_prod        INT AUTO_INCREMENT PRIMARY KEY,
    nombre_categoria_prod    VARCHAR(50)  NOT NULL UNIQUE
) ENGINE=InnoDB;

-- 2. PRODUCTOS
CREATE TABLE PRODUCTOS (
    id_producto         INT AUTO_INCREMENT PRIMARY KEY,
    nombre              VARCHAR(100) NOT NULL,
    descripcion         TEXT         NULL,
    precio              INT          NOT NULL,
    stock               INT          NOT NULL DEFAULT 0,
    imagen_uri          VARCHAR(255) NOT NULL,
    id_categoria_prod   INT          NOT NULL,
    activo              TINYINT(1)   NOT NULL DEFAULT 1,
    fecha_creacion      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_productos_categorias
       FOREIGN KEY (id_categoria_prod) REFERENCES CATEGORIAS_PRODUCTOS(id_categoria_prod),

    CONSTRAINT chk_precio_posicion
       CHECK (precio >= 0),

    CONSTRAINT chk_stock_positivo
       CHECK (stock >= 0)
) ENGINE=InnoDB;

-- 3. CARACTERISTICAS PRODUCTOS
CREATE TABLE CARACTERISTICAS_PRODUCTOS (
                                           id_producto INT NOT NULL,
                                           caracteristica VARCHAR(255) NOT NULL,
                                           CONSTRAINT fk_caract_producto
                                               FOREIGN KEY (id_producto) REFERENCES PRODUCTOS(id_producto)
) ENGINE=InnoDB;