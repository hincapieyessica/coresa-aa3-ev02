package com.coresa.service;

import com.coresa.db.ConexionBD;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Clase encargada de gestionar las operaciones relacionadas con productos.
 * Estas operaciones son necesarias para el caso de uso principal:
 * Registrar venta de productos.
 */
public class ProductoService {

    /**
     * Registra un nuevo producto en la base de datos.
     * 
     * @param nombre El nombre del producto.
     * @param precio El precio unitario del producto
     * @param stock  La cantidad disponible en inventario.
     */
    public void registrarProducto(String nombre, double precio, int stock) {
        String sql = "INSERT INTO productos (nombre, precio, stock) VALUES (?, ?, ?)";

        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement statement = conexion.prepareStatement(sql)) {

            statement.setString(1, nombre);
            statement.setDouble(2, precio);
            statement.setInt(3, stock);

            int filasInsertadas = statement.executeUpdate();

            if (filasInsertadas > 0) {
                System.out.println("Producto registrado correctamente.");
            }

        } catch (SQLException e) {
            System.out.println("Error al registrar producto: " + e.getMessage());
        }
    }

    /**
     * Lista todos los productos registrados en la base de datos.
     * Permite verificar el inventario disponible antes de realizar una venta.
     */
    public void listarProductos() {
        String sql = "SELECT id_producto, nombre, precio, stock FROM productos";

        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement statement = conexion.prepareStatement(sql);
                ResultSet resultado = statement.executeQuery()) {

            System.out.println("====================================================");
            System.out.println("LISTADO DE PRODUCTOS");
            System.out.println("====================================================");

            while (resultado.next()) {
                int id = resultado.getInt("id_producto");
                String nombre = resultado.getString("nombre");
                double precio = resultado.getDouble("precio");
                int stock = resultado.getInt("stock");

                System.out.printf("ID: " + id
                        + " | Nombre: " + nombre
                        + " | Precio: $" + precio
                        + " | Stock: " + stock + "\n");
            }
        } catch (SQLException e) {
            System.out.println("Error al listar productos: " + e.getMessage());
        }
    }

    /**
     * Verificar si un producto existe en la base de datos.
     * 
     * @param idProducto identificador del producto
     * @return true si el producto existe, false en caso contrario
     */
    public boolean existeProducto(int idProducto) {
        String sql = "SELECT COUNT(*) FROM productos WHERE id_producto = ?";

        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement statement = conexion.prepareStatement(sql)) {

            statement.setInt(1, idProducto);

            try (ResultSet resultado = statement.executeQuery()) {
                if (resultado.next()) {
                    int total = resultado.getInt("total");
                    return resultado.getInt(1) > 0;
                }
            }

        } catch (SQLException e) {
            System.out.println("Error al verificar producto: " + e.getMessage());
        }
        return false;
    }

    /**
     * Obtiene el precio de un producto según su ID.
     * 
     * @param idProducto identificador del producto
     * @return el precio del producto, o -1 si no se encuentra
     */
    public double obtenerPrecio(int idProducto) {
        String sql = "SELECT precio FROM productos WHERE id_producto = ?";

        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement statement = conexion.prepareStatement(sql)) {

            statement.setInt(1, idProducto);

            try (ResultSet resultado = statement.executeQuery()) {
                if (resultado.next()) {
                    return resultado.getDouble("precio");
                }
            }

        } catch (SQLException e) {
            System.out.println("Error al obtener precio del producto: " + e.getMessage());
        }
        return -1; // Indica que no se encontró el producto
    }

    /**
     * Obtener el stock actual de un producto.
     * 
     * @param idProducto identificador del producto
     * @return stock disponible del producto, o -1 si no se encuentra
     */
    public int obtenerStock(int idProducto) {
        String sql = "SELECT stock FROM productos WHERE id_producto = ?";

        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement statement = conexion.prepareStatement(sql)) {

            statement.setInt(1, idProducto);

            try (ResultSet resultado = statement.executeQuery()) {
                if (resultado.next()) {
                    return resultado.getInt("stock");
                }
            }

        } catch (SQLException e) {
            System.out.println("Error al obtener stock del producto: " + e.getMessage());
        }
        return -1; // Indica que no se encontró el producto
    }

    /**
     * Actualiza el stock de un producto después de una venta.
     * Este método será utilizado cuando se registre una venta.
     * 
     * @param idProducto identificador del producto
     * @param nuevoStock nuevo stock disponible después de la venta
     */
    public void actualizarStock(int idProducto, int nuevoStock) {
        String sql = "UPDATE productos SET stock = ? WHERE id_producto = ?";

        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement statement = conexion.prepareStatement(sql)) {

            statement.setInt(1, nuevoStock);
            statement.setInt(2, idProducto);

            statement.executeUpdate();

        } catch (SQLException e) {
            System.out.println("Error al actualizar stock del producto: " + e.getMessage());
        }
    }
}
