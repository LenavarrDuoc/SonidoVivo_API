-- 1. ROLES
CREATE TABLE ROLES (
                       id_rol       INT AUTO_INCREMENT PRIMARY KEY,
                       nombre_rol   VARCHAR(30) NOT NULL UNIQUE
) ENGINE=InnoDB;

-- 2. ESTILOS MUSICALES
CREATE TABLE ESTILOS_MUSICALES (
                                   id_estilo        INT AUTO_INCREMENT PRIMARY KEY,
                                   nombre_estilo    VARCHAR(50) NOT NULL UNIQUE
) ENGINE=InnoDB;

-- 3. CATEGORIAS INSTRUMENTOS
CREATE TABLE CATEGORIAS_INSTRUMENTOS (
                                         id_categoria_inst        INT AUTO_INCREMENT PRIMARY KEY,
                                         nombre_categoria_inst    VARCHAR(100) NOT NULL UNIQUE
) ENGINE=InnoDB;

-- 4. USUARIOS
CREATE TABLE USUARIOS (
                          id_usuario              INT AUTO_INCREMENT PRIMARY KEY,
                          id_rol                  INT          NOT NULL,
                          id_estilo               INT          NULL,
                          id_categoria_inst       INT          NULL,
                          run                     VARCHAR(12)  NOT NULL UNIQUE,
                          pnombre                 VARCHAR(50)  NOT NULL,
                          snombre                 VARCHAR(50)  NULL,
                          apaterno                VARCHAR(50)  NOT NULL,
                          amaterno                VARCHAR(50)  NULL,
                          correo                  VARCHAR(100) NOT NULL UNIQUE,
                          password_hash           VARCHAR(64)  NOT NULL,
                          fecha_nacimiento        DATE         NOT NULL,
                          direccion               VARCHAR(80)  NOT NULL,
                          comuna                  VARCHAR(50)  NOT NULL,
                          fecha_registro          DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,

                          CONSTRAINT fk_usuario_rol
                              FOREIGN KEY (id_rol) REFERENCES ROLES(id_rol),

                          CONSTRAINT fk_usuario_estilo_musical
                              FOREIGN KEY (id_estilo) REFERENCES ESTILOS_MUSICALES(id_estilo),

                          CONSTRAINT fk_usuario_categoria_instrumento
                              FOREIGN KEY (id_categoria_inst) REFERENCES CATEGORIAS_INSTRUMENTOS(id_categoria_inst),

                          CONSTRAINT chk_email_format
                              CHECK (correo LIKE '%@%.%')
) ENGINE=InnoDB;