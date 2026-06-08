-- ============================================================
-- Base de datos: CORESA POS
-- Evidencia: GA7-220501096-AA3-EV02
-- Caso de us principal: registrar venta de productos
-- ============================================================

DROP DATABASE IF EXISTS coresa_pos;
CREATE DATABASE coresa_pos;
USE coresa_pos;

-- ============================================================
-- Tabla: productos
-- Descripción: Almacena los productos disponibles para la venta.
-- Esta tabla permite validar existencia, precio y stock.
-- =============================================================

CREATE TABLE productos (
    id_producto INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    precio DECIMAL(10, 2) NOT NULL,
    stock INT NOT NULL
   );

-- ============================================================
-- Tabla: ventas
-- Descripción: Almacena la información general de cada venta realizada.
-- ============================================================

CREATE TABLE ventas (
    id_venta INT AUTO_INCREMENT PRIMARY KEY,
    fecha DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    subtotal DECIMAL(10, 2) NOT NULL,
    iva DECIMAL(10, 2) NOT NULL,
    total DECIMAL(10, 2) NOT NULL,
    metodo_pago VARCHAR(50) NOT NULL
);

-- ===========================================================
-- Tabla: detalle_ventas
-- Descripción: Almacena los productos vendidos en cada venta,Relaciona la tabla venta con la tabla producto.
-- ===========================================================

CREATE TABLE detalle_ventas (
    id_detalle INT AUTO_INCREMENT PRIMARY KEY,
    id_venta INT NOT NULL,
    id_producto INT NOT NULL,
    cantidad INT NOT NULL,
    precio_unitario DECIMAL(10, 2) NOT NULL,
   subtotal DECIMAL(10, 2) NOT NULL,

   CONSTRAINT fk_detalle_venta
    FOREIGN KEY (id_venta) 
    REFERENCES ventas(id_venta),

    CONSTRAINT fk_detalle_producto
    FOREIGN KEY (id_producto)
    REFERENCES productos(id_producto)

    );

    -- ===========================================================
    -- Datos iniciales para pruebas
    -- Estos productos permiten probar el registro de ventas.
    -- ===========================================================

INSERT INTO productos (nombre, precio, stock) VALUES
('Arroz Diana 500g', 4500.00, 20),
('Aceite 1L', 12000.00, 10),
('Panela 500g', 3000.00, 15),
('Cafe Colombiano 250g', 9500.00, 8);

-- ===========================================================
-- Consulta de verificación
-- Estas consultas se pueden usar en el video y documento.
-- ===========================================================

SELECT * FROM productos;
SELECT * FROM ventas;
SELECT * FROM detalle_ventas;
