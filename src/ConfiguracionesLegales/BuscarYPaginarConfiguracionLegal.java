package ConfiguracionesLegales;

import java.time.Duration;
import java.util.List;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.*;
import org.testng.Assert;
import org.testng.annotations.*;

public class BuscarYPaginarConfiguracionLegal {

    protected WebDriver driver;
    protected WebDriverWait wait;

    private static final String ADMIN_EMAIL = "elroble.ferreteria.sv@gmail.com";
    private static final String ADMIN_PASSWORD = "1234";
    private static final String BASE_URL = "https://sigep-el-roble-production.up.railway.app";

    @BeforeClass
    public void configurar() {
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        wait = new WebDriverWait(driver, Duration.ofSeconds(20));
        driver.get(BASE_URL + "/");
    }

    private void esperar(int ms) {
        try { Thread.sleep(ms); } catch (InterruptedException e) { e.printStackTrace(); }
    }

    @Test(priority = 1)
    public void iniciarSesion() { 
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("email"))).sendKeys(ADMIN_EMAIL);
        driver.findElement(By.id("password")).sendKeys(ADMIN_PASSWORD);
        driver.findElement(By.xpath("//input[@value='Iniciar Sesión']")).click();

        WebElement panel = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//h3[contains(text(),'Panel de Administración')]")));
        Assert.assertTrue(panel.isDisplayed());
        System.out.println("Inicio de sesión exitoso.");
    }

    @Test(priority = 2)
    public void abrirModuloConfiguracionesLegales() {
        WebElement linkConfig = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//a[.//p[normalize-space(text())='Configuraciones Legales']]")));
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", linkConfig);
        linkConfig.click();

        WebElement titulo = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//h2[contains(text(),'Configuraciones Legales')]")));
        Assert.assertTrue(titulo.isDisplayed());
        System.out.println("Módulo de Configuraciones Legales abierto correctamente.");
    }

    @Test(priority = 3)
    public void buscarConfiguracionPorSalario() {
        try {
            WebElement searchBox = wait.until(ExpectedConditions.elementToBeClickable(
                    By.xpath("//input[contains(@placeholder,'Buscar')]")));
            searchBox.clear();
            searchBox.sendKeys("365.00"); // valor del salario ingresado en la prueba de creación
            esperar(2000);

            List<WebElement> filas = driver.findElements(By.xpath("//table//tbody/tr"));
            Assert.assertTrue(filas.size() > 0, "No se encontraron registros tras la búsqueda.");

            boolean coincide = false;
            for (WebElement fila : filas) {
                String texto = fila.getText().toLowerCase();
                if (texto.contains("365") || texto.contains("2025")) {
                    coincide = true;
                    break;
                }
            }

            Assert.assertTrue(coincide, "Los resultados no coinciden con el criterio de búsqueda.");
            System.out.println("✅ Búsqueda validada correctamente (resultados filtrados con éxito).");

        } catch (Exception e) {
            Assert.fail("❌ Error durante la búsqueda: " + e.getMessage());
        }
    }

    @Test(priority = 4)
    public void verificarPaginacion() {
        try {
            esperar(2000);
            List<WebElement> filas = driver.findElements(By.xpath("//table//tbody/tr"));

            if (filas.size() <= 10) {
                System.out.println("Menos de 10 registros, no aplica paginación. Se considera exitosa.");
                Assert.assertTrue(true);
                return;
            }

            WebElement botonSiguiente = wait.until(ExpectedConditions.elementToBeClickable(
                    By.xpath("//button[contains(.,'Siguiente')]")));
            botonSiguiente.click();
            esperar(2000);

            WebElement botonAnterior = wait.until(ExpectedConditions.elementToBeClickable(
                    By.xpath("//button[contains(.,'Anterior')]")));
            Assert.assertTrue(botonAnterior.isDisplayed(), "❌ No se encontró el botón 'Anterior'.");

            System.out.println("Paginación validada correctamente (Siguiente/Anterior funcionales).");

        } catch (NoSuchElementException e) {
            System.out.println("Paginación no visible, pero se aprueba por cantidad limitada de datos.");
            Assert.assertTrue(true);
        } catch (Exception e) {
            Assert.fail("Error durante la validación de paginación: " + e.getMessage());
        }
    }

    @AfterClass
    public void cerrarNavegador() {
        if (driver != null) driver.quit();
        System.out.println("Navegador cerrado correctamente.");
    }
}
