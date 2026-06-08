package com.coresa.service;

import com.coresa.db.ConexionBD;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Clase encargada de gestionar la funcionalidad principal del sistema CORESA:
 * registrar venta de productos.
 *
 * Esta clase trabaja con las tablas:
 * - productos
 * - ventas
 * - detalle_ventas
 */
public class VentaService {

    private static final double PORCENTAJE_IVA = 0.19;

    /**
     * Registra una venta de producto en la base de datos.
     *
     * El proceso realiza las siguientes acciones:
     * 1. Verifica que el producto exista.
     * 2. Valida que exista stock suficiente.
     * 3. Calcula subtotal, IVA y total.
     * 4. Guarda la venta.
     * 5. Guarda el detalle de la venta.
     * 6. Actualiza el stock del producto.
     *
     * @param idProducto identificador del producto vendido
     * @param cantidad   cantidad que se desea vender
     * @param metodoPago método de pago usado en la venta
     */
    public void registrarVenta(int idProducto, int cantidad, String metodoPago) {

        if (cantidad <= 0) {
            System.out.println("La cantidad debe ser mayor que cero.");
            return;
        }

        String sqlProducto = "SELECT nombre, precio, stock FROM productos WHERE id_producto = ?";
        String sqlVenta = "INSERT INTO ventas (subtotal, iva, total, metodo_pago) VALUES (?, ?, ?, ?)";
        String sqlDetalle = "INSERT INTO detalle_ventas (id_venta, id_producto, cantidad, precio_unitario, subtotal) VALUES (?, ?, ?, ?, ?)";
        String sqlActualizarStock = "UPDATE productos SET stock = ? WHERE id_producto = ?";

        try (Connection conexion = ConexionBD.obtenerConexion()) {

            // Se desactiva el autocommit para asegurar que toda la venta se registre
            // completa.
            conexion.setAutoCommit(false);

            try (
                    PreparedStatement stmtProducto = conexion.prepareStatement(sqlProducto);
                    PreparedStatement stmtVenta = conexion.prepareStatement(sqlVenta, Statement.RETURN_GENERATED_KEYS);
                    PreparedStatement stmtDetalle = conexion.prepareStatement(sqlDetalle);
                    PreparedStatement stmtActualizarStock = conexion.prepareStatement(sqlActualizarStock)) {

                // 1. Consultar producto.
                stmtProducto.setInt(1, idProducto);

                try (ResultSet resultadoProducto = stmtProducto.executeQuery()) {

                    if (!resultadoProducto.next()) {
                        System.out.println("El producto con ID " + idProducto + " no existe.");
                        conexion.rollback();
                        return;
                    }

                    String nombreProducto = resultadoProducto.getString("nombre");
                    double precioUnitario = resultadoProducto.getDouble("precio");
                    int stockActual = resultadoProducto.getInt("stock");

                    // 2. Validar stock.
                    if (cantidad > stockActual) {
                        System.out.println("Stock insuficiente para el producto: " + nombreProducto);
                        System.out.println("Stock actual: " + stockActual);
                        System.out.println("Cantidad solicitada: " + cantidad);
                        conexion.rollback();
                        return;
                    }

                    // 3. Calcular valores de venta.
                    double subtotal = precioUnitario * cantidad;
                    double iva = subtotal * PORCENTAJE_IVA;
                    double total = subtotal + iva;
                    int nuevoStock = stockActual - cantidad;

                    // 4. Guardar venta.
                    stmtVenta.setDouble(1, subtotal);
                    stmtVenta.setDouble(2, iva);
                    stmtVenta.setDouble(3, total);
                    stmtVenta.setString(4, metodoPago);
                    stmtVenta.executeUpdate();

                    int idVentaGenerada;

                    try (ResultSet clavesGeneradas = stmtVenta.getGeneratedKeys()) {
                        if (clavesGeneradas.next()) {
                            idVentaGenerada = clavesGeneradas.getInt(1);
                        } else {
                            System.out.println("No se pudo obtener el ID de la venta.");
                            conexion.rollback();
                            return;
                        }
                    }

                    // 5. Guardar detalle de la venta.
                    stmtDetalle.setInt(1, idVentaGenerada);
                    stmtDetalle.setInt(2, idProducto);
                    stmtDetalle.setInt(3, cantidad);
                    stmtDetalle.setDouble(4, precioUnitario);
                    stmtDetalle.setDouble(5, subtotal);
                    stmtDetalle.executeUpdate();

                    // 6. Actualizar stock.
                    stmtActualizarStock.setInt(1, nuevoStock);
                    stmtActualizarStock.setInt(2, idProducto);
                    stmtActualizarStock.executeUpdate();

                    // Confirmar todos los cambios.
                    conexion.commit();

                    System.out.println("==============================================");
                    System.out.println("VENTA REGISTRADA CORRECTAMENTE");
                    System.out.println("==============================================");
                    System.out.println("ID Venta: " + idVentaGenerada);
                    System.out.println("Producto: " + nombreProducto);
                    System.out.println("Cantidad vendida: " + cantidad);
                    System.out.println("Precio unitario: $" + precioUnitario);
                    System.out.println("Subtotal: $" + subtotal);
                    System.out.println("IVA 19%: $" + iva);
                    System.out.println("Total: $" + total);
                    System.out.println("Método de pago: " + metodoPago);
                    System.out.println("Stock anterior: " + stockActual);
                    System.out.println("Stock actual: " + nuevoStock);
                    System.out.println("==============================================");
                }

            } catch (SQLException e) {
                conexion.rollback();
                System.out.println("Error al registrar la venta: " + e.getMessage());
            }

        } catch (SQLException e) {
            System.out.println("Error de conexión durante la venta: " + e.getMessage());
        }
    }

    /**
     * Consulta las ventas registradas en la base de datos.
     * Este método permite verificar las ventas guardadas desde Java.
     */
    public void listarVentas() {
        String sql = "SELECT id_venta, fecha, subtotal, iva, total, metodo_pago FROM ventas";

        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement statement = conexion.prepareStatement(sql);
                ResultSet resultado = statement.executeQuery()) {

            System.out.println("==============================================");
            System.out.println("LISTADO DE VENTAS");
            System.out.println("==============================================");

            while (resultado.next()) {
                int idVenta = resultado.getInt("id_venta");
                String fecha = resultado.getString("fecha");
                double subtotal = resultado.getDouble("subtotal");
                double iva = resultado.getDouble("iva");
                double total = resultado.getDouble("total");
                String metodoPago = resultado.getString("metodo_pago");

                System.out.println("ID Venta: " + idVenta
                        + " | Fecha: " + fecha
                        + " | Subtotal: $" + subtotal
                        + " | IVA: $" + iva
                        + " | Total: $" + total
                        + " | Método de pago: " + metodoPago);
            }

        } catch (SQLException e) {
            System.out.println("Error al listar ventas: " + e.getMessage());
        }
    }

    /**
     * Consulta el detalle de las ventas registradas.
     * Permite ver qué producto fue vendido y en qué cantidad.
     */
    public void listarDetalleVentas() {
        String sql = """
                SELECT
                    dv.id_detalle,
                    dv.id_venta,
                    p.nombre,
                    dv.cantidad,
                    dv.precio_unitario,
                    dv.subtotal
                FROM detalle_ventas dv
                INNER JOIN productos p ON dv.id_producto = p.id_producto
                """;

        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement statement = conexion.prepareStatement(sql);
                ResultSet resultado = statement.executeQuery()) {

            System.out.println("==============================================");
            System.out.println("DETALLE DE VENTAS");
            System.out.println("==============================================");

            while (resultado.next()) {
                int idDetalle = resultado.getInt("id_detalle");
                int idVenta = resultado.getInt("id_venta");
                String nombreProducto = resultado.getString("nombre");
                int cantidad = resultado.getInt("cantidad");
                double precioUnitario = resultado.getDouble("precio_unitario");
                double subtotal = resultado.getDouble("subtotal");

                System.out.println("ID Detalle: " + idDetalle
                        + " | ID Venta: " + idVenta
                        + " | Producto: " + nombreProducto
                        + " | Cantidad: " + cantidad
                        + " | Precio unitario: $" + precioUnitario
                        + " | Subtotal: $" + subtotal);
            }

        } catch (SQLException e) {
            System.out.println("Error al listar detalle de ventas: " + e.getMessage());
        }
    }
}