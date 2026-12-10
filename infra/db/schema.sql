-- ============================================================================
-- Sistema de Gestión de Cafetería "Aroma & Código"
-- Esquema de Base de Datos Relacional (MySQL 8.4)
-- ============================================================================

CREATE DATABASE IF NOT EXISTS cafeteria_db
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE cafeteria_db;

-- 1. Tabla de Empleados / Baristas (incluye credenciales de acceso)
CREATE TABLE IF NOT EXISTS empleados (
    id BIGINT NOT NULL AUTO_INCREMENT,
    username VARCHAR(60) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    nombre VARCHAR(120) NOT NULL,
    correo VARCHAR(120) NOT NULL,
    telefono VARCHAR(20) NOT NULL,
    rol VARCHAR(20) NOT NULL DEFAULT 'BARISTA',
    turno VARCHAR(30) NOT NULL DEFAULT 'MATUTINO',
    activo TINYINT(1) NOT NULL DEFAULT 1,
    fecha_ingreso DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_empleados_username (username),
    UNIQUE KEY uk_empleados_correo (correo),
    CONSTRAINT chk_empleados_rol CHECK (rol IN ('ADMIN', 'BARISTA', 'CAJERO'))
) ENGINE=InnoDB;

-- 2. Tabla de Clientes (con membresía y puntos de fidelidad)
CREATE TABLE IF NOT EXISTS clientes (
    id BIGINT NOT NULL AUTO_INCREMENT,
    nombre VARCHAR(120) NOT NULL,
    correo VARCHAR(120) NOT NULL,
    telefono VARCHAR(20) NOT NULL,
    tipo_membresia VARCHAR(20) NOT NULL DEFAULT 'REGULAR',
    puntos_fidelidad INT NOT NULL DEFAULT 0,
    activo TINYINT(1) NOT NULL DEFAULT 1,
    fecha_registro DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_clientes_correo (correo),
    CONSTRAINT chk_clientes_membresia CHECK (tipo_membresia IN ('REGULAR', 'FRECUENTE', 'VIP')),
    CONSTRAINT chk_clientes_puntos CHECK (puntos_fidelidad >= 0)
) ENGINE=InnoDB;

-- 3. Tabla de Productos / Bebidas / Alimentos del Menú
CREATE TABLE IF NOT EXISTS productos (
    id BIGINT NOT NULL AUTO_INCREMENT,
    codigo VARCHAR(30) NOT NULL,
    nombre VARCHAR(120) NOT NULL,
    descripcion VARCHAR(500) NULL,
    categoria VARCHAR(30) NOT NULL,
    precio DECIMAL(10,2) NOT NULL,
    stock INT NOT NULL DEFAULT 0,
    disponible TINYINT(1) NOT NULL DEFAULT 1,
    fecha_creacion DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_productos_codigo (codigo),
    KEY idx_productos_categoria (categoria),
    CONSTRAINT chk_productos_categoria CHECK (categoria IN ('BEBIDA_CALIENTE', 'BEBIDA_FRIA', 'POSTRE', 'PANADERIA', 'SNACK')),
    CONSTRAINT chk_productos_precio CHECK (precio > 0),
    CONSTRAINT chk_productos_stock CHECK (stock >= 0)
) ENGINE=InnoDB;

-- 4. Tabla de Insumos / Inventario de Materia Prima
CREATE TABLE IF NOT EXISTS insumos (
    id BIGINT NOT NULL AUTO_INCREMENT,
    codigo VARCHAR(30) NOT NULL,
    nombre VARCHAR(120) NOT NULL,
    unidad_medida VARCHAR(20) NOT NULL,
    stock_actual DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    stock_minimo DECIMAL(10,2) NOT NULL DEFAULT 5.00,
    costo_unitario DECIMAL(10,2) NOT NULL,
    proveedor VARCHAR(120) NOT NULL,
    fecha_actualizacion DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_insumos_codigo (codigo),
    CONSTRAINT chk_insumos_unidad CHECK (unidad_medida IN ('GRAMOS', 'KILOGRAMOS', 'MILILITROS', 'LITROS', 'PIEZAS')),
    CONSTRAINT chk_insumos_stock_actual CHECK (stock_actual >= 0),
    CONSTRAINT chk_insumos_stock_minimo CHECK (stock_minimo >= 0),
    CONSTRAINT chk_insumos_costo CHECK (costo_unitario > 0)
) ENGINE=InnoDB;

-- 5. Tabla de Pedidos / Ventas
CREATE TABLE IF NOT EXISTS pedidos (
    id BIGINT NOT NULL AUTO_INCREMENT,
    folio VARCHAR(40) NOT NULL,
    cliente_id BIGINT NULL,
    empleado_id BIGINT NOT NULL,
    fecha_pedido DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    estado VARCHAR(20) NOT NULL DEFAULT 'PENDIENTE',
    tipo_promocion VARCHAR(30) NOT NULL DEFAULT 'NINGUNA',
    subtotal DECIMAL(10,2) NOT NULL,
    descuento DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    impuesto DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    total DECIMAL(10,2) NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_pedidos_folio (folio),
    KEY idx_pedidos_estado_fecha (estado, fecha_pedido),
    CONSTRAINT fk_pedidos_cliente FOREIGN KEY (cliente_id) REFERENCES clientes(id)
        ON UPDATE CASCADE ON DELETE SET NULL,
    CONSTRAINT fk_pedidos_empleado FOREIGN KEY (empleado_id) REFERENCES empleados(id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT chk_pedidos_estado CHECK (estado IN ('PENDIENTE', 'EN_PREPARACION', 'COMPLETADO', 'CANCELADO')),
    CONSTRAINT chk_pedidos_totales CHECK (subtotal >= 0 AND descuento >= 0 AND impuesto >= 0 AND total >= 0)
) ENGINE=InnoDB;

-- 6. Tabla de Detalle de Pedidos (relación 1:N con Pedidos y N:1 con Productos)
CREATE TABLE IF NOT EXISTS detalle_pedidos (
    id BIGINT NOT NULL AUTO_INCREMENT,
    pedido_id BIGINT NOT NULL,
    producto_id BIGINT NOT NULL,
    cantidad INT NOT NULL,
    precio_unitario DECIMAL(10,2) NOT NULL,
    subtotal_linea DECIMAL(10,2) NOT NULL,
    notas VARCHAR(250) NULL,
    PRIMARY KEY (id),
    KEY idx_detalle_pedido (pedido_id),
    KEY idx_detalle_producto (producto_id),
    CONSTRAINT fk_detalle_pedido FOREIGN KEY (pedido_id) REFERENCES pedidos(id)
        ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT fk_detalle_producto FOREIGN KEY (producto_id) REFERENCES productos(id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT chk_detalle_cantidad CHECK (cantidad > 0),
    CONSTRAINT chk_detalle_precio CHECK (precio_unitario > 0)
) ENGINE=InnoDB;
