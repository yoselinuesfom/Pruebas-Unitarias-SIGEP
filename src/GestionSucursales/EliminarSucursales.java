package GestionSucursales;

import java.time.Duration;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.*;
import org.testng.Assert;
import org.testng.annotations.*;

public class EliminarSucursales {

    protected WebDriver driver;
    protected WebDriverWait wait;

    // Credenciales de administrador
    private static final String ADMIN_EMAIL = "elroble.ferreteria.sv@gmail.com";
    private static final String ADMIN_PASSWORD = "1234";

    private static final String BASE_URL = "https://sigep-el-roble-production.up.railway.app";
    private static final int WAIT_TIME = 2000; // espera general

    // Nombre de sucursal a eliminar
    private static final String NOMBRE_SUCURSAL = "Sucursal 1 edit";

    @BeforeClass
    public void setup() {
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        driver.get(BASE_URL + "/");
    }

    //  Inicio de sesión
    @Test(priority = 1)
    public void inicioSesion() {
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("email"))).sendKeys(ADMIN_EMAIL);
        driver.findElement(By.id("password")).sendKeys(ADMIN_PASSWORD);
        driver.findElement(By.xpath("//input[@value='Iniciar Sesión']")).click();
        try { Thread.sleep(WAIT_TIME); } catch (InterruptedException e) {}
        WebElement panelAdmin = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.xpath("//h3[contains(text(),'Panel de Administración')]"))
        );
        Assert.assertNotNull(panelAdmin, "❌ No se cargó el panel de administración");
        System.out.println("Panel de administración cargado");
    }

    //  Ir al módulo de Sucursales 
    @Test(priority = 2)
    public void irModuloSucursales() {
        WebElement contenedorSucursales = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//a[.//p[text()='Sucursales']]")
        ));
        contenedorSucursales.click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//h1[contains(text(),'Lista de sucursales')]")
        ));
        System.out.println("Módulo de sucursales abierto");
    }

    //  Eliminar sucursal 
    @Test(priority = 3)
    public void eliminarSucursalExistente() {
        try { 
            // Esperar que la tarjeta con la sucursal cargue
            WebElement tarjetaSucursal = wait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.xpath("//h3[contains(text(),'" + NOMBRE_SUCURSAL + "')]")
            ));

            // Botón Eliminar dentro de la tarjeta
            WebElement btnEliminar = tarjetaSucursal.findElement(By.xpath(
                    "./ancestor::div[contains(@class,'group')]//button[contains(text(),'Eliminar')]"
            ));
            btnEliminar.click();

            // Manejar el confirm JS
            Alert alert = wait.until(ExpectedConditions.alertIsPresent());
            System.out.println("Alerta detectada: " + alert.getText());
            alert.accept(); // aceptar confirmación

            // Esperar a que la sucursal desaparezca
            boolean sucursalEliminada = wait.until(ExpectedConditions.invisibilityOf(tarjetaSucursal));

            Assert.assertTrue(sucursalEliminada, "❌ La sucursal NO se eliminó correctamente");
            System.out.println("Sucursal eliminada correctamente: " + NOMBRE_SUCURSAL);

        } catch (NoSuchElementException e) {
            Assert.fail("No se encontró la sucursal para eliminar: " + e.getMessage());
        }
    }


    //  Cierre de sesión
    @AfterClass
    public void cerrarDriver() {
        try {
            WebElement btnCerrar = driver.findElement(By.xpath("//button[contains(.,'Cerrar sesión')]"));
            btnCerrar.click();
            Thread.sleep(WAIT_TIME);
        } catch (Exception ignored) {}
        if (driver != null) driver.quit();
    }
} 