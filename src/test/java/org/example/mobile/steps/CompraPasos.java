package org.example.mobile.steps;

import io.appium.java_client.AppiumDriver;
import org.example.mobile.screens.CartBadgeScreen;
import org.example.mobile.screens.GalleryScreen;
import org.example.mobile.screens.ProductScreen;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import net.serenitybdd.core.Serenity;
import org.junit.Assert;
import org.openqa.selenium.WebDriver;

/**
 * Definición de pasos para la funcionalidad del carrito de compras
 * Implementa los escenarios de compra de productos en la aplicación SauceLabs
 * 
 * SOLUCIÓN DEFINITIVA: Sin inyección de Page Objects como fields
 * Creamos instancias locales para evitar conflicto con Serenity
 */
public class CompraPasos {

    // Estado esperado por escenario
    private int expectedUnits;
    private int initialCartCount;
    
    /**
     * Constructor sin parámetros - requerido por Cucumber/Serenity
     */
    public CompraPasos() {
        // Vacío - Serenity/Cucumber lo gestiona
    }
    
    /**
     * Método para obtener el WebDriver inyectado por Serenity
     * @return WebDriver (AppiumDriver en runtime)
     */
    private WebDriver getDriver() {
        try {
            return Serenity.getWebdriverManager().getWebdriver();
        } catch (Exception e) {
            throw new RuntimeException("No WebDriver disponible en Serenity context", e);
        }
    }

    /**
     * GIVEN: Valida que el usuario esté en la aplicación de SauceLabs
     * Punto de partida - Verifica que la aplicación esté correctamente cargada
     */
    @Given("estoy en la aplicacion de SauceLabs")
    public void estoyEnLaAplicacionDeSauceLabs() {
        try {
            WebDriver driver = getDriver();
            Assert.assertNotNull("WebDriver no disponible", driver);

            // Aislamiento por escenario: limpia estado del carrito para cada ejemplo.
            if (driver instanceof AppiumDriver) {
                try {
                    ((AppiumDriver<?>) driver).resetApp();
                } catch (Exception ignored) {
                    // Si resetApp falla por timing del servidor, aplicamos recuperación por UI.
                }
            }

            // Garantiza punto de partida visual en galería.
            GalleryScreen galleryScreen = new GalleryScreen(driver);
            galleryScreen.ensureOnGallery();

            System.out.println("✓ El usuario accedió a la aplicación de SauceLabs");
        } catch (Exception e) {
            Assert.fail("Error al validar la aplicación: " + e.getMessage());
        }
    }

    /**
     * AND: Valida que los productos carguen correctamente en la galería
     * Punto crítico - Verifica que haya acceso a los productos
     * Criterio: Validar carga de aplicación (2 puntos)
     */
    @And("valido que carguen correctamente los productos en la galeria")
    public void validoQueCarguenCorrectamenteLosProductos() {
        try {
            // Crear instancia local de Page Object
            GalleryScreen galleryScreen = new GalleryScreen(getDriver());

            // Si el escenario anterior dejó la app en detalle de producto, regresamos a galería.
            galleryScreen.ensureOnGallery();
            
            boolean isLoaded = galleryScreen.isGalleryLoaded();
            
            Assert.assertTrue(
                    "✗ FALLO: La galería de productos no cargó correctamente", 
                    isLoaded
            );
            
            System.out.println("✓ La galería de productos se cargó correctamente");
            
        } catch (AssertionError e) {
            Assert.fail("Error al validar la carga de productos: " + e.getMessage());
        }
    }

    /**
     * WHEN: Agrega una cantidad específica de un producto al carrito
     * Pasos ejecutados:
     * 1. Selecciona el producto por nombre
     * 2. Aumenta la cantidad
     * 3. Agrega el producto al carrito
     * Criterio: Agregar Producto (4 puntos)
     * 
     * @param unidades número de unidades a agregar
     * @param producto nombre del producto
     */
    @When("agrego {int} del siguiente producto {string}")
    public void agregoDelSiguienteProducto(int unidades, String producto) {
        try {
            Assert.assertTrue("Las unidades deben ser mayor a 0", unidades > 0);
            
            System.out.println("\n--- Iniciando adición de producto ---");
            System.out.println("Producto: " + producto);
            System.out.println("Unidades: " + unidades);
            
            // Guardar las unidades esperadas para la validación posterior
            this.expectedUnits = unidades;
            
            // Crear instancias locales de Page Objects
            GalleryScreen galleryScreen = new GalleryScreen(getDriver());
            ProductScreen productScreen = new ProductScreen(getDriver());
            CartBadgeScreen cartBadgeScreen = new CartBadgeScreen(getDriver());

            // Guardar el estado inicial del carrito para validar incremento real.
            this.initialCartCount = cartBadgeScreen.getCartItemCountOrZero();
            System.out.println("Carrito inicial: " + this.initialCartCount);

            // Blindaje adicional antes de seleccionar el producto del ejemplo actual.
            galleryScreen.ensureOnGallery();
            
            // Paso 1: Seleccionar el producto
            System.out.println("1. Seleccionando producto...");
            galleryScreen.selectProduct(producto);
            
            // Paso 2: Aumentar la cantidad
            System.out.println("2. Aumentando cantidad a " + unidades + " unidad(es)...");
            productScreen.addQuantity(unidades);
            
            // Paso 3: Agregar al carrito
            System.out.println("3. Agregando al carrito...");
            productScreen.addToCart();
            
            System.out.println("✓ Producto agregado exitosamente al carrito");
            
        } catch (AssertionError e) {
            Assert.fail("Error al agregar el producto: " + e.getMessage());
        }
    }

    /**
     * THEN: Valida que el carrito de compra se actualice correctamente
     * Verifica que la cantidad de items en el badge del carrito sea igual a las unidades agregadas
     * Criterio: Validar Agregar Producto (4 puntos)
     */
    @Then("valido el carrito de compra actualice correctamente")
    public void validoElCarritoDeCompraActualice() {
        try {
            Assert.assertTrue("Las unidades esperadas no fueron definidas", expectedUnits > 0);
            
            System.out.println("\n--- Validando actualización del carrito ---");
            System.out.println("Unidades esperadas: " + expectedUnits);
            
            // Crear instancia local de Page Object
            CartBadgeScreen cartBadgeScreen = new CartBadgeScreen(getDriver());
            
            // Obtener la cantidad actual del carrito
            String actualUnitsStr = cartBadgeScreen.getCartItemCount();
            int actualUnits = Integer.parseInt(actualUnitsStr);
                int expectedFinalCount = initialCartCount + expectedUnits;
            
            System.out.println("Unidades en el carrito: " + actualUnits);
                System.out.println("Unidades esperadas finales: " + expectedFinalCount +
                    " (inicial " + initialCartCount + " + agregadas " + expectedUnits + ")");
            
            // Validar que el carrito tenga la cantidad correcta
            Assert.assertEquals(
                    "✗ FALLO: El carrito no se actualizó con el incremento esperado",
                    expectedFinalCount,
                    actualUnits
            );
            
            System.out.println("✓ El carrito se actualizó correctamente con " + actualUnits + " item(s)");
            
        } catch (NumberFormatException e) {
            Assert.fail("Error: El contador del carrito no es un número válido: " + e.getMessage());
        } catch (AssertionError e) {
            Assert.fail("Error en la validación del carrito: " + e.getMessage());
        }
    }
}