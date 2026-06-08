package com.coresa;

import com.coresa.db.ConexionBD;
import com.coresa.service.ProductoService;
import com.coresa.service.VentaService;

import java.util.Scanner;

/**
 * Clase principal del sistema CORESA.
 * Permite probar por consola el caso de uso principal:
 * Registrar venta de productos.
 */
public class Main {

    private static final Scanner scanner = new Scanner(System.in);
    private static final ProductoService productoService = new ProductoService();
    private static final VentaService ventaService = new VentaService();

    public static void main(String[] args) {

        System.out.println("==============================================");
        System.out.println("           SISTEMA POS CORESA");
        System.out.println("==============================================");

        if (!ConexionBD.probarConexion()) {
            System.out.println("No se pudo conectar a la base de datos.");
            return;
        }

        System.out.println("Conexión exitosa a la base de datos.");

        int opcion;

        do {
            mostrarMenu();
            opcion = leerEntero("Seleccione una opción: ");

            switch (opcion) {
                case 1:
                    productoService.listarProductos();
                    break;

                case 2:
                    registrarProducto();
                    break;

                case 3:
                    registrarVenta();
                    break;

                case 4:
                    ventaService.listarVentas();
                    break;

                case 5:
                    ventaService.listarDetalleVentas();
                    break;

                case 6:
                    System.out.println("Saliendo del sistema CORESA...");
                    break;

                default:
                    System.out.println("Opción no válida. Intente nuevamente.");
                    break;
            }

        } while (opcion != 6);

        System.exit(0);
    }

    /**
     * Muestra el menú principal de pruebas por consola.
     */
    private static void mostrarMenu() {
        System.out.println();
        System.out.println("==============================================");
        System.out.println("              MENÚ PRINCIPAL");
        System.out.println("==============================================");
        System.out.println("1. Listar productos");
        System.out.println("2. Registrar producto");
        System.out.println("3. Registrar venta");
        System.out.println("4. Listar ventas");
        System.out.println("5. Listar detalle de ventas");
        System.out.println("6. Salir");
        System.out.println("==============================================");
    }

    /**
     * Permite registrar un producto desde consola.
     */
    private static void registrarProducto() {
        System.out.println();
        System.out.println("==============================================");
        System.out.println("          REGISTRAR PRODUCTO");
        System.out.println("==============================================");

        String nombre = leerTexto("Nombre del producto: ");
        double precio = leerDecimal("Precio del producto: ");
        int stock = leerEntero("Stock inicial: ");

        productoService.registrarProducto(nombre, precio, stock);
    }

    /**
     * Permite registrar una venta desde consola.
     */
    private static void registrarVenta() {
        System.out.println();
        System.out.println("==============================================");
        System.out.println("          REGISTRAR VENTA");
        System.out.println("==============================================");

        productoService.listarProductos();

        int idProducto = leerEntero("Ingrese el ID del producto a vender: ");
        int cantidad = leerEntero("Ingrese la cantidad a vender: ");
        String metodoPago = leerTexto("Ingrese el método de pago: ");

        ventaService.registrarVenta(idProducto, cantidad, metodoPago);
    }

    /**
     * Lee un número entero desde consola.
     */
    private static int leerEntero(String mensaje) {
        while (true) {
            try {
                System.out.print(mensaje);
                return Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Debe ingresar un número entero válido.");
            }
        }
    }

    /**
     * Lee un número decimal desde consola.
     */
    private static double leerDecimal(String mensaje) {
        while (true) {
            try {
                System.out.print(mensaje);
                return Double.parseDouble(scanner.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Debe ingresar un número decimal válido.");
            }
        }
    }

    /**
     * Lee texto desde consola.
     */
    private static String leerTexto(String mensaje) {
        System.out.print(mensaje);
        return scanner.nextLine();
    }
}