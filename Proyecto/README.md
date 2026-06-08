# CORESA - Evidencia GA7-220501096-AA3-EV02

Este proyecto corresponde a la evidencia GA7-220501096-AA3-EV02, denominada módulos de software stand-alone, web y móvil codificados y probados.

El proyecto trabajado es CORESA, un sistema POS orientado al registro de ventas de productos y control básico de inventario.

## Caso de uso principal

Para esta evidencia se seleccionó como caso de uso principal:

**Registrar venta de productos**

Este caso de uso representa el núcleo funcional del sistema CORESA, ya que permite demostrar cómo el software registra productos, realiza ventas, guarda el detalle de cada venta y actualiza el stock en la base de datos.

## Enfoque de la evidencia

Siguiendo las indicaciones de la guía y las observaciones del instructor, esta evidencia se enfoca en la funcionalidad principal del sistema, evitando elementos adicionales como interfaces gráficas, login, roles o pantallas visuales.

El objetivo es demostrar la relación entre:

- Código Java.
- Funcionalidad principal.
- Tablas de la base de datos.
- Pruebas realizadas.
- Datos guardados correctamente.

## Tecnologías utilizadas

- Java 17.
- Maven.
- MySQL.
- JDBC.

## Base de datos

La base de datos utilizada se llama:

`coresa_pos`

Las tablas principales son:

- `productos`
- `ventas`
- `detalle_ventas`

## Funcionalidades a probar

- Registrar productos.
- Consultar productos.
- Registrar una venta.
- Guardar el detalle de la venta.
- Actualizar el stock del producto.
- Validar stock insuficiente.
- Validar producto inexistente.

## Objetivo del proyecto

Demostrar que el caso de uso principal del sistema CORESA funciona correctamente mediante código Java conectado a una base de datos MySQL, permitiendo registrar ventas y verificar los resultados directamente en las tablas de la base de datos.