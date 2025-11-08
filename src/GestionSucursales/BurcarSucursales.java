package GestionSucursales;

import java.time.Duration;
import java.util.List;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.*;
import org.testng.Assert;
import org.testng.annotations.*;

public class BurcarSucursales {

    protected WebDriver driver;
    protected WebDriverWait wait;

    // Credenciales de administrador
    private static final String ADMIN_EMAIL = "elroble.ferreteria.sv@gmail.com";
    private static final String ADMIN_PASSWORD = "1234";

    private static final String BASE_URL = "https://sigep-el-roble-production.up.railway.app";
    private static final int WAIT_TIME = 2000; // espera general

    @BeforeClass
    public void setup() {
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        driver.get(BASE_URL + "/");
    }
 
    // Inicio de sesión 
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
        System.out.println(" Panel de administración cargado");
    }

    // Ir al módulo de Sucursales 
    @Test(priority = 2)
    public void irModuloSucursales() {
        WebElement contenedorSucursales = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//a[.//p[text()='Sucursales']]")
        ));
        contenedorSucursales.click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//h1[contains(text(),'Lista de sucursales')]")
        ));
        System.out.println(" Módulo de sucursales abierto");
    }

    // Buscar sucursal existente 
    @Test(priority = 3)
    public void buscarSucursalExistente() {
        WebElement input = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//input[@placeholder='Buscar...']")
        ));
        input.clear();
        input.sendKeys("Sucursal 1");

        WebElement btnBuscar = driver.findElement(By.xpath("//button[contains(text(),'Buscar')]"));
        btnBuscar.click();

        // Verificar que haya resultados
        List<WebElement> resultados = wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(
                By.xpath("//div[contains(@class,'group bg-white')]")
        ));

        Assert.assertTrue(resultados.size() > 0, "No se encontraron resultados para 'Sucursal 1'");
        System.out.println(" Búsqueda exitosa: 'Sucursal 1' encontrada");
    }

    //Buscar sucursal inexistente ------------------
    @Test(priority = 4)
    public void buscarSucursalInexistente() {
        WebElement input = driver.findElement(By.xpath("//input[@placeholder='Buscar...']"));
        input.clear();
        input.sendKeys("XYZ");

        WebElement btnBuscar = driver.findElement(By.xpath("//button[contains(text(),'Buscar')]"));
        btnBuscar.click();

        WebElement mensaje = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//*[contains(text(),'No hay sucursales disponibles.')]")
        ));

        Assert.assertEquals(mensaje.getText(), "No hay sucursales disponibles.");
        System.out.println("Mensaje correcto para búsqueda inexistente");
    }

    // ------------------ Resetear búsqueda ------------------
    @Test(priority = 5)
    public void resetearBusqueda() {
        WebElement btnEliminarFiltro = driver.findElement(By.xpath("//button[contains(text(),'Eliminar filtro')]"));
        btnEliminarFiltro.click();

        List<WebElement> listaSucursales = wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(
                By.xpath("//div[contains(@class,'group bg-white')]")
        ));

        Assert.assertTrue(listaSucursales.size() > 0, "La lista no se recargó tras eliminar el filtro");
        System.out.println("Lista de sucursales restaurada correctamente");
    }

    // ------------------ Cierre de sesión ------------------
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
