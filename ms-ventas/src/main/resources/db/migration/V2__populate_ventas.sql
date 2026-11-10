-- ===================================================
-- POBLADO DE DATOS: MICROSERVICIO VENTAS (ms-ventas)
-- ===================================================

-- 1. POBLADO DE VENTAS
-- Los cálculos financieros cumplen con IVA del 19%:
-- Total = Suma de subtotal_linea
-- Subtotal (Neto) = ROUND(Total / 1.19)
-- IVA = Total - Subtotal
INSERT INTO VENTAS (
    id_venta, codigo_seguimiento, id_usuario, subtotal, iva, total, estado_envio, fecha_venta
) VALUES
(1, 'VTA-7E8B1C4A', 3, 428538, 81422, 509960, 'Entregado', '2026-02-15 11:30:00'),
(2, 'VTA-3D9F2A8E', 4, 201664, 38316, 239980, 'Enviado', '2026-02-28 15:45:00'),
(3, 'VTA-9C1D4F6B', 5, 546210, 103780, 649990, 'En Proceso', '2026-03-05 09:15:00'),
(4, 'VTA-5A2C8E7D', 6, 260479, 49491, 309970, 'Registrado', '2026-03-10 17:20:00'),
(5, 'VTA-8B4E1F30', 7, 310908, 59072, 369980, 'Entregado', '2026-03-11 13:00:00');

-- 2. POBLADO DE DETALLE DE VENTA
INSERT INTO VENTA_DETALLE (
    id_detalle, id_venta, id_producto, precio_unitario, cantidad, subtotal_linea
) VALUES
-- Detalle Venta 1 (Usuario 3)
(1, 1, 10, 279990, 1, 279990), -- Amplificador para Guitarra 50W Tube Sound
(2, 1, 11, 189990, 1, 189990), -- Pedal Multiefectos para Guitarra Stomp FX-500
(3, 1, 12, 19990, 2, 39980),   -- Cable de Instrumento Jack 1/4 Pro Gold 6m

-- Detalle Venta 2 (Usuario 4)
(4, 2, 3, 219990, 1, 219990),  -- Guitarra Electroacústica Dreadnought SV-Natural
(5, 2, 12, 19990, 1, 19990),   -- Cable de Instrumento Jack 1/4 Pro Gold 6m

-- Detalle Venta 3 (Usuario 5)
(6, 3, 4, 649990, 1, 649990),  -- Batería Acústica 5 Cuerpos Stage Pro

-- Detalle Venta 4 (Usuario 6)
(7, 4, 8, 129990, 1, 129990),  -- Interfaz de Audio USB Studio 2x2
(8, 4, 9, 89990, 2, 179980),   -- Micrófono de Condensador Cardioide Vocal Studio

-- Detalle Venta 5 (Usuario 7)
(9, 5, 2, 349990, 1, 349990),  -- Bajo Eléctrico Jazz Bass SV-4
(10, 5, 12, 19990, 1, 19990);  -- Cable de Instrumento Jack 1/4 Pro Gold 6m
