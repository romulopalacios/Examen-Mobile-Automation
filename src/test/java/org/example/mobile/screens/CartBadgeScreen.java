package org.example.mobile.screens;

import io.appium.java_client.MobileBy;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.junit.Assert;

/**
 * Pantalla del Badge del Carrito
 * Maneja la validación del contador de items en el carrito
 */
public class CartBadgeScreen extends BaseMobileScreen {

    private static final int WAIT_TIMEOUT = 20;
    private static final String CART_BADGE_ID = "com.saucelabs.mydemoapp.android:id/cartTV";
    
    public CartBadgeScreen(WebDriver driver) {
        super(driver);
    }

    /**
     * Obtiene la cantidad de items en el carrito desde el badge
     * Utiliza espera explícita para asegurar que el badge sea visible
     * 
     * @return String con la cantidad de items en el carrito
     */
    public String getCartItemCount() {
        try {
            WebDriverWait wait = new WebDriverWait(getDriver(), WAIT_TIMEOUT);
            
            // Espera explícita: El badge debe ser visible antes de leer su texto
            WebElement badge = wait.until(ExpectedConditions.visibilityOfElementLocated(
                MobileBy.id(CART_BADGE_ID)
            ));
            
            Assert.assertNotNull("El badge del carrito no se encuentra", badge);
            
            String itemCount = badge.getText();
            
            // Validar que el texto no esté vacío
            Assert.assertTrue("El badge del carrito no contiene texto", !itemCount.isEmpty());
            
            return itemCount;
            
        } catch (Exception e) {
            Assert.fail("Error al obtener la cantidad de items del carrito: " + e.getMessage());
            return null;
        }
    }

    /**
     * Obtiene la cantidad de items del badge si existe; si no existe, retorna 0.
     * Útil para escenarios que pueden iniciar con carrito vacío.
     */
    public int getCartItemCountOrZero() {
        try {
            WebElement badge = getDriver().findElement(MobileBy.id(CART_BADGE_ID));
            String text = badge.getText();
            if (text == null || text.trim().isEmpty()) {
                return 0;
            }
            return Integer.parseInt(text.trim());
        } catch (NoSuchElementException e) {
            return 0;
        } catch (Exception e) {
            Assert.fail("Error al obtener contador inicial del carrito: " + e.getMessage());
            return 0;
        }
    }

    /**
     * Valida que el carrito contenga exactamente el número de items esperado
     * 
     * @param expectedCount cantidad esperada de items
     * @return true si el carrito contiene la cantidad esperada
     */
    public boolean validateCartItemCount(int expectedCount) {
        try {
            String actualCount = getCartItemCount();
            int actual = Integer.parseInt(actualCount);
            
            boolean isValid = actual == expectedCount;
            Assert.assertEquals("El carrito no contiene la cantidad esperada de items", 
                    expectedCount, actual);
            
            return isValid;
            
        } catch (NumberFormatException e) {
            Assert.fail("El contador del carrito no es un número válido: " + e.getMessage());
            return false;
        }
    }
}