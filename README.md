# Examen Mobile Automation - QA Evidence

## Objetivo
Automatizar la validacion del flujo de carrito de compras en la app Android SauceLabs para detectar defectos antes de QA manual.

## Cobertura de prueba
Se ejecutan 3 casos en un Scenario Outline:

| Caso | Producto | Unidades | Resultado |
|---|---|---:|---|
| CP001 | Sauce Labs Backpack | 1 | PASS |
| CP002 | Sauce Labs Bolt T-Shirt | 1 | FAIL |
| CP003 | Sauce Labs Bike Light | 2 | FAIL |

## Stack tecnico
- Java 8
- Maven
- Serenity BDD
- Cucumber
- Appium + UiAutomator2

## Estructura del proyecto
```
src/test/java/org/example/mobile/
	runners/TestRunner.java
	screens/
		BaseMobileScreen.java
		GalleryScreen.java
		ProductScreen.java
		CartBadgeScreen.java
	steps/CompraPasos.java

src/test/resources/
	app/mda-2.0.2-23.apk
	features/compra_productos.feature
```

## Que se implemento en la prueba
1. Page Object Model para galeria, detalle de producto y badge de carrito.
2. Esperas explicitas para visibilidad, presencia y clickabilidad.
3. Navegacion defensiva para volver a galeria entre escenarios.
4. Reintento y recuperacion cuando la app se vuelve inestable al abrir productos.
5. Validaciones del carrito y mensajes de error orientados a evidencia QA.

## Defectos funcionales encontrados

### DEFECTO 1 - Inconsistencia de contador en carrito (CP002)
- Accion: agregar 1 unidad de Sauce Labs Bolt T-Shirt.
- Esperado: contador final coherente con la operacion.
- Observado: badge devuelve 11.
- Impacto: alto, afecta confiabilidad del flujo de compra.

### DEFECTO 2 - Producto no seleccionable/estable (CP003)
- Accion: seleccionar Sauce Labs Bike Light para comprar 2 unidades.
- Esperado: abrir detalle del producto y permitir compra.
- Observado: no se abre correctamente el detalle y el flujo queda bloqueado.
- Impacto: critico, el producto no es comprable.

## Documento PDF
- Ver documento de soporte: [Steps-Prueba-Mobile.pdf](Steps-Prueba-Mobile.pdf)


## Ejecucion local

### 1) Prerequisitos
```
java -version
mvn -version
```

Iniciar Appium y emulador en terminales separadas:
```
appium
emulator -avd emulator-5554
```

### 2) Ejecutar pruebas
```
mvn clean verify
```

### 3) Ver reportes
- Serenity HTML: target/site/serenity/index.html
- Surefire: target/surefire-reports/

## Estado final
- Automatizacion: operativa
- Deteccion de defectos: confirmada
- Aprobacion funcional del APK: NO

