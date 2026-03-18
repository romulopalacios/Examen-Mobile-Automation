package org.example.mobile.screens;

import io.appium.java_client.MobileBy;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.junit.Assert;

/**
 * Pantalla de Detalle del Producto
 * Maneja la interacción con los controles de cantidad y carrito
 */
public class ProductScreen extends BaseMobileScreen {

    private static final int WAIT_TIMEOUT = 20;
    private static final String PLUS_BUTTON_ID = "com.saucelabs.mydemoapp.android:id/plusIV";
    private static final String ADD_TO_CART_ID = "com.saucelabs.mydemoapp.android:id/cartBt";
    private static final String ADD_TO_CART_TEXT = "Add to cart";
    
    public ProductScreen(WebDriver driver) {
        super(driver);
    }

    /**
     * Aumenta la cantidad de producto según el número de unidades especificadas
     * Utiliza esperas explícitas para cada incremento
     * 
     * @param units número de unidades a agregar (se incrementa en 1 para cada unidad después de la primera)
     */
    public void addQuantity(int units) {
        try {
            WebDriverWait wait = new WebDriverWait(getDriver(), WAIT_TIMEOUT);
            
            // Validar que units sea mayor a 0
            Assert.assertTrue("Las unidades deben ser mayor a 0", units > 0);
            
            // Incrementar la cantidad (units - 1) veces porque la cantidad inicial es 1
            for (int i = 1; i < units; i++) {
                WebElement btnIncrease = findFirstClickable(wait,
                    MobileBy.id(PLUS_BUTTON_ID),
                    MobileBy.xpath("//*[@resource-id='" + PLUS_BUTTON_ID + "']"),
                    MobileBy.AndroidUIAutomator("new UiSelector().descriptionContains(\"plus\")")
                );
                
                Assert.assertNotNull("El botón de incremento no se encontró", btnIncrease);
                btnIncrease.click();
                
                // Pequeña espera entre clics para estabilidad
                Thread.sleep(300);
            }
            
        } catch (Exception e) {
            Assert.fail("Error al incrementar la cantidad de productos: " + e.getMessage());
        }
    }

    /**
     * Agrega el producto al carrito
     * Utiliza scroll dinámico para encontrar el botón "Add to cart"
     * Estrategia robusta contra cambios en IDs de recursos en APKs inestables
     */
    public void addToCart() {
        try {
            WebDriverWait wait = new WebDriverWait(getDriver(), WAIT_TIMEOUT);

            WebElement addToCartButton = findFirstClickable(wait,
                MobileBy.id(ADD_TO_CART_ID),
                MobileBy.xpath("//*[@resource-id='" + ADD_TO_CART_ID + "']"),
                MobileBy.xpath("//*[@text='Add to cart' or @text='Add To Cart' or @text='ADD TO CART']"),
                MobileBy.AndroidUIAutomator("new UiSelector().textContains(\"Add\")")
            );
            
            Assert.assertNotNull("El botón 'Add to cart' no se encontró", addToCartButton);
            
            // Click en el botón
            addToCartButton.click();
            
            // Espera para que el producto se agregue al carrito
            Thread.sleep(1500);
            
        } catch (Exception e) {
            Assert.fail("Error al agregar el producto al carrito: " + e.getMessage());
        }
    }

    /**
     * Intenta múltiples localizadores en orden y retorna el primer elemento clickable.
     */
    private WebElement findFirstClickable(WebDriverWait wait, By... locators) {
        for (By locator : locators) {
            try {
                return wait.until(ExpectedConditions.elementToBeClickable(locator));
            } catch (TimeoutException ignored) {
                // Intentar el siguiente localizador
            }
        }
        throw new AssertionError("No se encontró un elemento clickable con los localizadores configurados.");
    }
}