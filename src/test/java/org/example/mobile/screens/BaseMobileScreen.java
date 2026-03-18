package org.example.mobile.screens;

import org.openqa.selenium.WebDriver;
import net.serenitybdd.core.pages.PageObject;

/**
 * Clase Base Personalizada para Page Objects Móviles
 * Compatible con Serenity BDD y Appium
 * 
 * Soluciona el problema de inyección de AppiumDriver en Serenity
 * Proporciona métodos comunes para operaciones móviles
 */
public class BaseMobileScreen extends PageObject {
    
    /**
     * Constructor que acepta WebDriver (Appium compatible)
     * Requerido por Serenity para inyección correcta
     */
    public BaseMobileScreen(WebDriver driver) {
        super(driver);
    }
    
    /**
     * Método para obtener el driver actual
     * @return WebDriver (AppiumDriver en runtime)
     */
    @Override
    public WebDriver getDriver() {
        return super.getDriver();
    }
}
