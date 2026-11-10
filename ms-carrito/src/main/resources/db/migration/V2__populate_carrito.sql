-- ===================================================
-- POBLADO DE DATOS: MICROSERVICIO CARRITO (ms-carrito)
-- ===================================================

-- 1. POBLADO DE CARRITOS
-- Se asocian carritos activos a usuarios existentes (id_usuario: 3, 4, 5, 6)
INSERT INTO CARRITOS (id_carrito, id_usuario, fecha_actualizacion) VALUES
(1, 3, '2026-03-12 14:30:00'),
(2, 4, '2026-03-13 18:20:00'),
(3, 5, '2026-03-14 10:45:00'),
(4, 6, '2026-03-15 16:10:00');

-- 2. POBLADO DE DETALLE DE CARRITO
-- Se agregan artículos referenciando productos válidos y sus respectivos precios de lista
INSERT INTO CARRITO_DETALLE (id_carrito_item, id_carrito, id_producto, cantidad, precio_unitario) VALUES
-- Carrito 1 (Usuario 3: Rodrigo Morales)
(1, 1, 1, 1, 289990),  -- Guitarra Eléctrica SV-Strat Classic
(2, 1, 12, 2, 19990),  -- Cable de Instrumento Jack 1/4 Pro Gold 6m

-- Carrito 2 (Usuario 4: Valentina Herrera)
(3, 2, 6, 1, 529990),  -- Piano Digital 88 Teclas Hammer Action P-120

-- Carrito 3 (Usuario 5: Felipe Muñoz)
(4, 3, 8, 1, 129990),  -- Interfaz de Audio USB Studio 2x2
(5, 3, 9, 1, 89990),   -- Micrófono de Condensador Cardioide Vocal Studio

-- Carrito 4 (Usuario 6: Sofía Fernández)
(6, 4, 7, 1, 399990);  -- Sintetizador Analógico Polifónico Neo-Synth
