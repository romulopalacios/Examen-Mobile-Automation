# language: en
@mobile @regression @shopping-cart
Feature: Funcionalidad del carrito de compras

  Descripción: Validación de la funcionalidad de compra en la aplicación móvil SauceLabs
  Objetivo: Detectar comportamientos no deseados en el carrito de compras
  Criterios:
  - Validar carga de aplicación (2 puntos)
  - Agregar Producto (4 puntos)
  - Validar Agregar Producto (4 puntos)
  - Uso de esperas implícitas o explícitas (4 puntos)
  - Reporte generado (4 puntos)
  - Claridad del código (2 puntos)

  Background:
    # Precondición: El usuario debe estar en la aplicación

  @CP001 @smoke
  Scenario Outline: Agregar productos al carrito de compras
    # CP: Casos de Prueba configurados con ejemplos
    # Given: Usuario accede a la aplicación
    # And: Valida que los productos carguen correctamente
    # When: Agrega unidades de un producto específico
    # Then: Valida que el carrito se actualice correctamente

    Given estoy en la aplicacion de SauceLabs
    And valido que carguen correctamente los productos en la galeria
    When agrego <UNIDADES> del siguiente producto "<PRODUCTO>"
    Then valido el carrito de compra actualice correctamente

    Examples: Casos de Prueba para validar el carrito
      | PRODUCTO                  | UNIDADES | Descripción               |
      | Sauce Labs Backpack       | 1        | CP001 - Mochila simple    |
      | Sauce Labs Bolt T-Shirt   | 1        | CP002 - Camiseta simple   |
      | Sauce Labs Bike Light     | 2        | CP003 - Luz múltiple      |