-- ===================================================
-- POBLADO DE DATOS: MICROSERVICIO USUARIOS (ms-usuarios)
-- ===================================================

-- 1. POBLADO DE ROLES
INSERT INTO ROLES (id_rol, nombre_rol) VALUES
       (1, 'Administrador'),
       (2, 'Cliente'),
       (3, 'Vendedor');

-- 2. POBLADO DE ESTILOS MUSICALES
INSERT INTO ESTILOS_MUSICALES (id_estilo, nombre_estilo) VALUES
       (1, 'Rock'),
       (2, 'Jazz'),
       (3, 'Música Clásica'),
       (4, 'Metal'),
       (5, 'Pop'),
       (6, 'Blues'),
       (7, 'Folk y Folclore'),
       (8, 'Electrónica'),
       (9, 'Reggae'),
       (10, 'Funk');

-- 3. POBLADO DE CATEGORÍAS DE INSTRUMENTOS
INSERT INTO CATEGORIAS_INSTRUMENTOS (id_categoria_inst, nombre_categoria_inst) VALUES
       (1, 'Guitarras y Bajos'),
       (2, 'Baterías y Percusión'),
       (3, 'Teclados y Pianos'),
       (4, 'Instrumentos de Viento'),
       (5, 'Instrumentos de Cuerda Frotada'),
       (6, 'Audio Profesional y Grabación'),
       (7, 'Accesorios Musicales');

-- 4. POBLADO DE USUARIOS

INSERT INTO USUARIOS (
    id_usuario, id_rol, id_estilo, id_categoria_inst,
    run, pnombre, snombre, apaterno, amaterno,
    correo, password_hash, fecha_nacimiento, direccion, comuna, fecha_registro
) VALUES
      (1, 1, 1, 1, '11111111-1', 'Admin', 'Admin', 'Root', 'Root', 'admin@sonidovivo.cl', '$2a$10$oXE9UiGR9MXDPtZUvTJTz.iGUoZ7y01TI6soZda0qR0hyRwwdrZV6', '1988-04-15', 'Av. Concha Y Toro 1340, Depto LC13', 'Puente Alto', '2026-01-10 09:30:00'),
      (2, 1, 1, 1, '16782345-1', 'Matías', 'Ignacio', 'Silva', 'López', 'matias.silva@sonidovivo.cl', '$2a$10$oXE9UiGR9MXDPtZUvTJTz.iGUoZ7y01TI6soZda0qR0hyRwwdrZV6', '1988-04-15', 'Av. Providencia 1234, Depto 501', 'Providencia', '2026-01-10 09:30:00'),
      (3, 3, 2, 3, '17892341-2', 'Camila', 'Andrea', 'González', 'Rojas', 'camila.gonzalez@sonidovivo.cl', '$2a$10$EjKa3OPqAOrJU0fca78PC.pnO.ZN.4d/sdeM4EIQzQPa9gWyHUQ4G', '1992-08-22', 'Calle Las Lilas 456', 'Ñuñoa', '2026-01-15 11:20:00'),
      (4, 2, 4, 1, '18456789-3', 'Rodrigo', 'Andrés', 'Morales', 'Vergara', 'rodrigo.morales@gmail.com', '$2a$10$qfYFcO35f.wDNecHYB4ID.ox8w2tlbcHp6J0g85PRksTemAFRAmPu', '1995-12-05', 'Av. Libertador Bernardo O''Higgins 2341', 'Santiago Centro', '2026-02-01 14:15:00'),
      (5, 2, 3, 5, '19345678-4', 'Valentina', 'Paz', 'Herrera', 'Castro', 'valentina.herrera@outlook.cl', '$2a$10$qfYFcO35f.wDNecHYB4ID.ox8w2tlbcHp6J0g85PRksTemAFRAmPu', '1998-03-18', 'Pasaje Los Aromos 789', 'La Florida', '2026-02-14 16:45:00'),
      (6, 2, 6, 2, '15678912-5', 'Felipe', 'Esteban', 'Muñoz', 'Pizarro', 'felipe.munoz@yahoo.com', '$2a$10$qfYFcO35f.wDNecHYB4ID.ox8w2tlbcHp6J0g85PRksTemAFRAmPu', '1985-07-30', 'Av. Vitacura 5670, Of. 302', 'Vitacura', '2026-03-01 10:00:00'),
      (7, 2, 8, 6, '20123456-K', 'Sofía', 'Antonia', 'Fernández', 'Soto', 'sofia.fernandez@musica.org', '$2a$10$qfYFcO35f.wDNecHYB4ID.ox8w2tlbcHp6J0g85PRksTemAFRAmPu', '2001-11-12', 'Calle Álvarez 1520', 'Viña del Mar', '2026-03-10 18:20:00'),
      (8, 2, 1, 1, '19876543-2', 'Diego', 'Alejandro', 'Navarro', 'Paredes', 'diego.navarro@gmail.com', '$2a$10$qfYFcO35f.wDNecHYB4ID.ox8w2tlbcHp6J0g85PRksTemAFRAmPu', '1997-06-25', 'Av. Pajaritos 3400', 'Maipú', '2026-03-12 12:00:00');
