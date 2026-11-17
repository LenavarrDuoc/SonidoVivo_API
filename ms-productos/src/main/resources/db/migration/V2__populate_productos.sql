-- ===================================================
-- POBLADO DE DATOS: MICROSERVICIO PRODUCTOS (ms-productos)
-- ===================================================

-- 1. POBLADO DE CATEGORÍAS DE PRODUCTOS
INSERT INTO CATEGORIAS_PRODUCTOS (id_categoria_prod, nombre_categoria_prod) VALUES
                                                                                (1, 'Guitarras y Bajos'),
                                                                                (2, 'Baterías y Percusión'),
                                                                                (3, 'Teclados y Sintetizadores'),
                                                                                (4, 'Equipos de Audio y Grabación'),
                                                                                (5, 'Amplificadores y Efectos'),
                                                                                (6, 'Accesorios Musicales');

-- 2. POBLADO DE PRODUCTOS
-- URLs apuntando a MinIO: http://localhost:9000/{nombre_bucket}/{archivo.png}
INSERT INTO PRODUCTOS (
    id_producto, nombre, descripcion, precio, stock, imagen_uri, id_categoria_prod, activo, fecha_creacion
) VALUES
      (1, 'Guitarra Eléctrica SV-Strat Classic', 'Guitarra eléctrica de diseño clásico tipo Stratocaster con 3 pastillas single-coil, cuerpo de aliso y mástil de arce. Ideal para rock, blues y funk.', 289990, 15, 'http://localhost:9000/productos/guitarra-sv-strat-classic.png', 1, 1, '2026-01-10 10:00:00'),
      (2, 'Bajo Eléctrico Jazz Bass SV-4', 'Bajo eléctrico de 4 cuerdas con doble pastilla single-coil, diapasón de palisandro y ecualización pasiva de alta definición tonal.', 349990, 8, 'http://localhost:9000/productos/bajo-jazzbass-sv4.png', 1, 1, '2026-01-12 11:30:00'),
      (3, 'Guitarra Electroacústica Dreadnought SV-Natural', 'Guitarra acústica formato dreadnought con preamplificador activo Fishman integrado, afinador digital y tapa de abeto macizo.', 219990, 20, 'http://localhost:9000/productos/guitarra-dreadnought-natural.png', 1, 1, '2026-01-15 14:00:00'),
      (4, 'Batería Acústica 5 Cuerpos Stage Pro', 'Batería acústica completa con cascos de abedul de 6 capas, bombo de 22 pulgadas, caja de 14 pulgadas y juego de herrajes reforzados.', 649990, 5, 'http://localhost:9000/productos/bateria-stage-pro-5c.png', 2, 1, '2026-01-20 09:15:00'),
      (5, 'Batería Electrónica Compact Mesh DM-7', 'Batería electrónica con parches de malla silenciosos, 30 kits de sonido predeterminados, salida USB-MIDI y conexión para auriculares.', 459990, 10, 'http://localhost:9000/productos/bateria-electronica-dm7.png', 2, 1, '2026-01-22 16:20:00'),
      (6, 'Piano Digital 88 Teclas Hammer Action P-120', 'Piano de escenario con 88 teclas contrapesadas de acción martillo, polifonía de 192 notas, altavoces estéreo y pedal de sustain incluido.', 529990, 7, 'http://localhost:9000/productos/piano-digital-p120.png', 3, 1, '2026-02-01 12:00:00'),
      (7, 'Sintetizador Analógico Polifónico Neo-Synth', 'Sintetizador de 37 teclas con motor analógico de 4 voces, secuenciador por pasos, arpegiador y filtros resonantes multimodo.', 399990, 6, 'http://localhost:9000/productos/sintetizador-neosynth.png', 3, 1, '2026-02-05 15:45:00'),
      (8, 'Interfaz de Audio USB Studio 2x2', 'Interfaz de audio USB de 2 entradas XLR/Jack con preamplificadores de bajo ruido, resolución 24-bit/192kHz y alimentación phantom 48V.', 129990, 25, 'http://localhost:9000/productos/interfaz-audio-studio2x2.png', 4, 1, '2026-02-10 11:10:00'),
      (9, 'Micrófono de Condensador Cardioide Vocal Studio', 'Micrófono de estudio para voces e instrumentos acústicos, diafragma de 1 pulgada bañado en oro, incluye soporte araña y filtro antipop.', 89990, 30, 'http://localhost:9000/productos/microfono-vocal-studio.png', 4, 1, '2026-02-12 17:00:00'),
      (10, 'Amplificador para Guitarra 50W Tube Sound', 'Amplificador combo de 50 vatios con emulación valvular, efectos digitales de reverberación y delay, salida de grabación y bucle de efectos.', 279990, 12, 'http://localhost:9000/productos/amplificador-guitarra-50w.png', 5, 1, '2026-02-15 13:30:00'),
      (11, 'Pedal Multiefectos para Guitarra Stomp FX-500', 'Pedalera multiefectos digital con más de 80 modelos de amplificadores y pedales, pedal de expresión asignable y pantalla LCD a color.', 189990, 18, 'http://localhost:9000/productos/pedal-multiefectos-fx500.png', 5, 1, '2026-02-18 10:20:00'),
      (12, 'Cable de Instrumento Jack 1/4 Pro Gold 6m', 'Cable blindado de alta fidelidad para guitarra y bajo, conectores dorados resistentes a la corrosión y funda textil reforzada antienredos.', 19990, 50, 'http://localhost:9000/productos/cable-jack-gold-6m.png', 6, 1, '2026-02-20 09:00:00'),
      (13, 'Audífonos de Monitoreo SonidoVivo SV-Studio H1', 'Audífonos profesionales cerrados de estudio con drivers de neodimio de 50mm, respuesta plana de frecuencia y almohadillas viscoelásticas de aislamiento acústico.', 79990, 22, 'http://localhost:9000/productos/audifonos-sonidovivo-sv-studio-h1.png', 4, 1, '2026-02-22 10:30:00');
-- 3. POBLADO DE CARACTERÍSTICAS DE PRODUCTOS
INSERT INTO CARACTERISTICAS_PRODUCTOS (id_producto, caracteristica) VALUES
-- Guitarra Eléctrica SV-Strat Classic (id 1)
(1, 'Cuerpo de madera maciza de aliso seleccionado.'),
(1, 'Mástil de arce con perfil ergonómico en C moderno.'),
(1, 'Configuración de 3 cápsulas single-coil con selector de 5 posiciones.'),
(1, 'Puente de trémolo sincronizado con palanca incluida.'),

-- Bajo Eléctrico Jazz Bass SV-4 (id 2)
(2, 'Escala estándar de 34 pulgadas con 20 trastes médium jumbo.'),
(2, 'Dos cápsulas single-coil Jazz Bass de bobinado vintage.'),
(2, 'Controles individuales de volumen por cápsula y tono maestro.'),

-- Guitarra Electroacústica Dreadnought SV-Natural (id 3)
(3, 'Tapa frontal de abeto macizo con aros y fondo de caoba.'),
(3, 'Sistema de preamplificador Fishman Presys II con afinador cromático incorporado.'),
(3, 'Cuerdas D''Addario de fósforo-bronce calibre 0.12.'),

-- Batería Acústica 5 Cuerpos Stage Pro (id 4)
(4, 'Cascos de abedul de 6 capas con bordes cortados a 45 grados.'),
(4, 'Configuración: bombo 22", toms 10" y 12", tom de piso 16" y caja 14".'),
(4, 'Incluye atril de hi-hat, atril de caja, atril jirafa de platillo y pedal de bombo.'),

-- Batería Electrónica Compact Mesh DM-7 (id 5)
(5, 'Todos los pads de toms y caja cuentan con tecnología de parches de malla silenciosos.'),
(5, 'Módulo interactivo con 30 kits de batería y 300 sonidos muestreados.'),
(5, 'Conectividad USB-MIDI para grabación directa en DAW y entrada auxiliar.'),

-- Piano Digital 88 Teclas Hammer Action P-120 (id 6)
(6, 'Teclado completo de 88 notas con respuesta táctil contrapesada.'),
(6, 'Generador de sonido estéreo acústico avanzado con 192 notas de polifonía.'),
(6, 'Doble salida para auriculares y conectividad Bluetooth MIDI.'),

-- Sintetizador Analógico Polifónico Neo-Synth (id 7)
(7, 'Motor analógico de 4 voces con 2 osciladores por voz.'),
(7, 'Secuenciador por pasos polifónico de 16 pasos con almacenamiento de patrones.'),
(7, 'Filtro pasa-bajos y pasa-altos resonante con modulación LFO.'),

-- Interfaz de Audio USB Studio 2x2 (id 8)
(8, '2 preamplificadores combinados XLR/TRS con alimentación phantom de +48V.'),
(8, 'Conversión de audio de alta fidelidad a 24 bits / 192 kHz.'),
(8, 'Monitorización directa con latencia cero para grabación en tiempo real.'),

-- Micrófono de Condensador Cardioide Vocal Studio (id 9)
(9, 'Cápsula de gran diafragma de 1 pulgada con baño de oro.'),
(9, 'Patrón polar cardioide que aísla la fuente de sonido principal.'),
(9, 'Incluye suspensión elástica antivibración (araña) y filtro pop metálico.'),

-- Amplificador para Guitarra 50W Tube Sound (id 10)
(10, 'Potencia de 50 vatios RMS con cono de 12 pulgadas diseñado a medida.'),
(10, 'Tecnología de modelado analógico que recrea la calidez de etapas a válvulas.'),
(10, 'Efectos digitales integrados: Reverb estéreo, Delay y Chorus.'),

-- Pedal Multiefectos para Guitarra Stomp FX-500 (id 11)
(11, 'Más de 80 simulaciones de amplificadores clásicos y modernos.'),
(11, 'Pedal de expresión asignable a Wah, Volumen o modulación de efectos.'),
(11, 'Chasis metálico resistente con pantalla LCD a todo color.'),

-- Cable de Instrumento Jack 1/4 Pro Gold 6m (id 12)
(12, 'Largo de 6 metros con conectores Jack mono de 1/4 pulgadas rectos.'),
(12, 'Conectores enchapados en oro de 24k para máxima transferencia de señal.'),
(12, 'Doble apantallamiento de cobre libre de oxígeno que elimina ruidos e interferencias.'),

-- Audífonos de Monitoreo SonidoVivo SV-Studio H1 (id 13)
(13, 'Transductores dinámicos de 50 mm con imanes de neodimio y respuesta de 10 Hz a 30 kHz.'),
(13, 'Diseño circumaural cerrado que maximiza el aislamiento en sesiones de grabación y mezcla.'),
(13, 'Incluye cable desmontable de 3 metros y adaptador enchapado en oro de 3.5 mm a 6.35 mm.');