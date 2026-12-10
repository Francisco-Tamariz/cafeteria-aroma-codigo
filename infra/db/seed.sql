-- ============================================================================
-- Datos iniciales (Seed) para Cafetería "Aroma & Código"
-- Credenciales demo:
--   admin / password
--   barista / password
--   cajero / password
-- ============================================================================

USE cafeteria_db;

INSERT IGNORE INTO empleados (username, password_hash, nombre, correo, telefono, rol, turno, activo) VALUES
('admin', '$2a$10$HSELU0J/Vs1v1CoRRDtSIOYNKATbuyWAYqTsadVRJS.wiFz4UWEja', 'Ana Sofía Martínez', 'ana.martinez@aromacodigo.mx', '5512345678', 'ADMIN', 'MATUTINO', 1),
('barista', '$2a$10$HSELU0J/Vs1v1CoRRDtSIOYNKATbuyWAYqTsadVRJS.wiFz4UWEja', 'Carlos Eduardo López', 'carlos.lopez@aromacodigo.mx', '5587654321', 'BARISTA', 'VESPERTINO', 1),
('cajero', '$2a$10$HSELU0J/Vs1v1CoRRDtSIOYNKATbuyWAYqTsadVRJS.wiFz4UWEja', 'Valeria Gómez Ruiz', 'valeria.gomez@aromacodigo.mx', '5544332211', 'CAJERO', 'MATUTINO', 1);

INSERT IGNORE INTO clientes (nombre, correo, telefono, tipo_membresia, puntos_fidelidad, activo) VALUES
('Diego Hernández', 'diego.hernandez@correo.mx', '5511223344', 'VIP', 350, 1),
('Lucía Fernández', 'lucia.fernandez@correo.mx', '5522334455', 'FRECUENTE', 145, 1),
('Mateo Ramírez', 'mateo.ramirez@correo.mx', '5533445566', 'REGULAR', 25, 1),
('Sofía Torres', 'sofia.torres@correo.mx', '5544556677', 'FRECUENTE', 120, 1);

INSERT IGNORE INTO productos (codigo, nombre, descripcion, categoria, precio, stock, disponible) VALUES
('CAF-001', 'Espresso Doble', 'Extracción intensa de grano chiapaneco tostado medio (60 ml).', 'BEBIDA_CALIENTE', 45.00, 40, 1),
('CAF-002', 'Cappuccino Artesanal', 'Espresso con leche vaporizada y microespuma sedosa.', 'BEBIDA_CALIENTE', 65.00, 35, 1),
('CAF-003', 'Latte Vainilla', 'Espresso suave con leche cremosa y jarabe natural de vainilla.', 'BEBIDA_CALIENTE', 72.00, 30, 1),
('FRI-001', 'Cold Brew 18h', 'Infusión en frío de café de especialidad por 18 horas sobre hielo.', 'BEBIDA_FRIA', 75.00, 25, 1),
('FRI-002', 'Matcha Latte Helado', 'Té verde matcha ceremonial japonés con leche de almendra.', 'BEBIDA_FRIA', 82.00, 20, 1),
('FRI-003', 'Frappé Mocha', 'Café frío licuado con cacao artesanal, hielo y crema batida.', 'BEBIDA_FRIA', 85.00, 18, 1),
('PAN-001', 'Croissant de Mantequilla', 'Hojaldre francés horneado cada mañana.', 'PANADERIA', 48.00, 15, 1),
('PAN-002', 'Rol de Canela Glaseado', 'Pan dulce suave con canela de Ceilán y glaseado de vainilla.', 'PANADERIA', 55.00, 12, 1),
('POS-001', 'Cheesecake de Frutos Rojos', 'Rebanada cremosa con coulis casero de zarzamora y frambuesa.', 'POSTRE', 78.00, 10, 1),
('SNK-001', 'Panini Caprese', 'Pan ciabatta con mozzarella fresca, jitomate y pesto de albahaca.', 'SNACK', 95.00, 8, 1);

INSERT IGNORE INTO insumos (codigo, nombre, unidad_medida, stock_actual, stock_minimo, costo_unitario, proveedor) VALUES
('INS-001', 'Café en Grano Chiapas', 'KILOGRAMOS', 18.50, 5.00, 320.00, 'Tostadores del Sur S.A.'),
('INS-002', 'Leche Entera Fresca', 'LITROS', 24.00, 10.00, 28.50, 'Lácteos del Valle'),
('INS-003', 'Leche de Almendra Barista', 'LITROS', 4.00, 6.00, 52.00, 'Orgánicos MX'),
('INS-004', 'Jarabe de Vainilla Natural', 'LITROS', 3.50, 2.00, 145.00, 'Esencias Barista'),
('INS-005', 'Polvo Matcha Ceremonial', 'GRAMOS', 180.00, 250.00, 2.50, 'Importadora Zen'),
('INS-006', 'Cacao Artesanal en Polvo', 'KILOGRAMOS', 4.20, 2.00, 210.00, 'Cacao Tabasqueño'),
('INS-007', 'Vasos Biodegradables 12oz', 'PIEZAS', 450.00, 150.00, 2.20, 'EcoEmpaques'),
('INS-008', 'Azúcar Mascabado Orgánica', 'KILOGRAMOS', 2.50, 3.00, 48.00, 'Dulce Campo');
