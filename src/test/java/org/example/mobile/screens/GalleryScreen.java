package org.example.mobile.screens;

import io.appium.java_client.AppiumDriver;
import io.appium.java_client.MobileBy;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.junit.Assert;

/**
 * Pantalla de Galería de Productos
 * Maneja la interacción con la lista de productos disponibles
 */
public class GalleryScreen extends BaseMobileScreen {

    private static final int WAIT_TIMEOUT = 20;
    private static final String APP_PACKAGE = "com.saucelabs.mydemoapp.android";
    
    public GalleryScreen(WebDriver driver) {
        super(driver);
    }

    /**
     * Garantiza que la app quede en la galería antes de interactuar con productos.
     * Si estamos en detalle, regresa con back hasta encontrar marcadores de galería.
     */
    public void ensureOnGallery() {
        try {
            if (isGalleryViewPresent()) {
                return;
            }

            // En esta app normalmente un solo back vuelve a la galería.
            for (int attempt = 1; attempt <= 2; attempt++) {
                getDriver().navigate().back();
                try {
                    Thread.sleep(700);
                } catch (InterruptedException ignored) {
                    Thread.currentThread().interrupt();
                }

                if (isGalleryViewPresent()) {
                    return;
                }
            }

            Assert.fail("No fue posible volver a la galería de productos con navegación back.");
        } catch (Exception e) {
            Assert.fail("Error al garantizar la pantalla de galería: " + e.getMessage());
        }
    }

    /**
     * Valida que la galería de productos haya cargado correctamente
     * Verifica: 
     * - Presencia del título "Products"
     * - Visibilidad de los elementos
     * @return true si la galería se cargó exitosamente
     */
    public boolean isGalleryLoaded() {
        Exception lastError = null;

        for (int attempt = 1; attempt <= 2; attempt++) {
            try {
                WebDriverWait wait = new WebDriverWait(getDriver(), WAIT_TIMEOUT);

                WebElement title = wait.until(ExpectedConditions.visibilityOfElementLocated(
                    MobileBy.xpath("//*[@resource-id='com.saucelabs.mydemoapp.android:id/productTV' and @text='Products']")
                ));

                boolean isDisplayed = title.isDisplayed();
                Assert.assertTrue("El título 'Products' no está visible", isDisplayed);

                // Elementos exclusivos de la galería (no aparecen en detalle de producto).
                wait.until(ExpectedConditions.presenceOfElementLocated(
                    MobileBy.id("com.saucelabs.mydemoapp.android:id/sortIV")
                ));

                wait.until(ExpectedConditions.presenceOfElementLocated(
                    MobileBy.id("com.saucelabs.mydemoapp.android:id/productRV")
                ));

                return true;
            } catch (Exception e) {
                lastError = e;

                // Recuperación simple cuando la app no termina de arrancar entre escenarios.
                if (attempt < 2 && getDriver() instanceof AppiumDriver) {
                    ((AppiumDriver<?>) getDriver()).resetApp();
                }
            }
        }

        Assert.fail("La galería de productos no cargó correctamente: " + lastError.getMessage());
        return false;
    }

    private boolean isGalleryViewPresent() {
        try {
            WebDriverWait wait = new WebDriverWait(getDriver(), 4);
            wait.until(ExpectedConditions.visibilityOfElementLocated(
                MobileBy.xpath("//*[@resource-id='com.saucelabs.mydemoapp.android:id/productTV' and @text='Products']")
            ));
            wait.until(ExpectedConditions.presenceOfElementLocated(
                MobileBy.id("com.saucelabs.mydemoapp.android:id/productRV")
            ));
            return true;
        } catch (Exception ignored) {
            return false;
        }
    }

    /**
     * Selecciona un producto de la galería por su nombre
     * Usa scroll dinámico para encontrar el producto incluso si no está visible inicialmente
     * 
     * @param productName nombre del producto a seleccionar
     */
    public void selectProduct(String productName) {
        Exception lastError = null;

        for (int attempt = 1; attempt <= 2; attempt++) {
            try {
                WebDriverWait wait = new WebDriverWait(getDriver(), WAIT_TIMEOUT);

                if (!isAppInForeground()) {
                    throw new AssertionError("La aplicación no está en foreground (posible cierre/crash). ");
                }

                // Asegura que productos fuera de la primera fila entren en viewport.
                try {
                    getDriver().findElement(MobileBy.AndroidUIAutomator(
                        "new UiScrollable(new UiSelector().scrollable(true)).scrollIntoView(" +
                        "new UiSelector().descriptionContains(\"" + productName + "\"))"
                    ));
                } catch (Exception ignored) {
                    // Si no pudo hacer scroll, intentaremos igualmente con otros localizadores.
                }

                WebElement product = findFirstClickable(wait,
                    // Localizador validado del APK: imagen del producto clickable por content-desc
                    MobileBy.AccessibilityId(productName),
                    MobileBy.xpath("//*[@resource-id='com.saucelabs.mydemoapp.android:id/productIV' and @content-desc='" + productName + "']"),
                    MobileBy.xpath("//*[@text='" + productName + "']/preceding-sibling::*[@resource-id='com.saucelabs.mydemoapp.android:id/productIV']"),
                    MobileBy.AndroidUIAutomator(
                        "new UiScrollable(new UiSelector().resourceId(\"com.saucelabs.mydemoapp.android:id/scrollView\")).scrollIntoView(" +
                        "new UiSelector().description(\"" + productName + "\"))"
                    )
                );

                Assert.assertNotNull("El producto '" + productName + "' no se encontró", product);
                product.click();

                // Confirmar que realmente navegamos al detalle del producto.
                wait.until(ExpectedConditions.or(
                        ExpectedConditions.presenceOfElementLocated(MobileBy.id("com.saucelabs.mydemoapp.android:id/cartBt")),
                        ExpectedConditions.presenceOfElementLocated(MobileBy.id("com.saucelabs.mydemoapp.android:id/plusIV")),
                        ExpectedConditions.presenceOfElementLocated(MobileBy.xpath("//*[@text='Add to cart' or @text='Add To Cart' or @text='ADD TO CART']"))
                ));

                return;
            } catch (Exception e) {
                lastError = e;

                // Recuperación ante bug de app: relanza y vuelve a galería para reintentar.
                if (attempt < 2 && getDriver() instanceof AppiumDriver) {
                    try {
                        ((AppiumDriver<?>) getDriver()).resetApp();
                        ensureOnGallery();
                    } catch (Exception ignored) {
                        // Si falla recuperación, el segundo intento fallará con el error final.
                    }
                }
            }
        }

        if (!isAppInForeground()) {
            Assert.fail("Defecto detectado en APK: al seleccionar '" + productName +
                    "' la aplicación se cerró/crasheó. Detalle técnico: " +
                    (lastError != null ? lastError.getMessage() : "sin detalle"));
        }

        Assert.fail("Defecto detectado en APK: no fue posible abrir el producto '" + productName +
                "' tras reintento. Posible cierre/crash de la app. Detalle técnico: " +
                (lastError != null ? lastError.getMessage() : "sin detalle"));
    }

    private boolean isAppInForeground() {
        try {
            if (getDriver() instanceof AndroidDriver) {
                String currentPackage = ((AndroidDriver<?>) getDriver()).getCurrentPackage();
                return APP_PACKAGE.equals(currentPackage);
            }
            return true;
        } catch (Exception ignored) {
            return true;
        }
    }

    private WebElement findFirstClickable(WebDriverWait wait, By... locators) {
        for (By locator : locators) {
            try {
                return wait.until(ExpectedConditions.elementToBeClickable(locator));
            } catch (TimeoutException ignored) {
                // Intenta siguiente localizador
            }
        }
        throw new AssertionError("No se encontró elemento clickable para seleccionar el producto.");
    }
}