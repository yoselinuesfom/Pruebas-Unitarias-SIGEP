package GestionSucursales;


import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;

import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;


public class CrearSucursales {

    protected WebDriver driver;
    protected WebDriverWait wait;

    // Credenciales de administrador
    private static final String ADMIN_EMAIL = "elroble.ferreteria.sv@gmail.com";
    private static final String ADMIN_PASSWORD = "1234";

    private static final String BASE_URL = "https://sigep-el-roble-production.up.railway.app";
    private static final int WAIT_TIME = 2000; // Espera general
    private static final int LIVEWIRE_WAIT = 3000; // Espera específica para Livewire

    //DATOS DE PREBA 
    private static final String NOMBRE_SUCURSAL = "Nombre Preba Sucursal";
    private static final String DIRECCION_SUCURSAL = "Direccion Preba de la sucursal";
    
    @BeforeClass
    public void configuracionInicial() {
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        driver.get(BASE_URL + "/"); 
    }

    //  Esperas 
    protected void esperarCargaPagina() {
        try { Thread.sleep(WAIT_TIME); } catch (InterruptedException e) { e.printStackTrace(); }
    }

    protected void esperarLivewire() {
        try { Thread.sleep(LIVEWIRE_WAIT); } catch (InterruptedException e) { e.printStackTrace(); }
    }

    //  Inicio de sesión
    @Test(priority = 1)
    public void InicioSesion() {
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("email"))).sendKeys(ADMIN_EMAIL);
        driver.findElement(By.id("password")).sendKeys(ADMIN_PASSWORD);
        driver.findElement(By.xpath("//input[@value='Iniciar Sesión']")).click();
        esperarCargaPagina();

        WebElement panelAdmin = wait.until(
            ExpectedConditions.visibilityOfElementLocated(By.xpath("//h3[contains(text(),'Panel de Administración')]"))
        );
        Assert.assertNotNull(panelAdmin, "❌ No se cargó el panel de administración");
        System.out.println(" Panel de administración cargado correctamente");
    }

    // Ir al módulo de Sucursales
    public void IrSucursales() {
        // Esperar que el panel de administración esté visible
        wait.until(ExpectedConditions.visibilityOfElementLocated(
            By.xpath("//h3[contains(text(),'Panel de Administración')]")
        ));

        // Buscar el contenedor que tiene el texto 'Sucursales'
        WebElement contenedorSucursales = wait.until(ExpectedConditions.presenceOfElementLocated(
        	By.xpath("//a[.//p[text()='Sucursales']]")

        ));

        // Hacer scroll hasta el contenedor
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", contenedorSucursales);

        // Hacer clic
        wait.until(ExpectedConditions.elementToBeClickable(contenedorSucursales)).click();

        // Esperar a que cargue la lista de sucursales
        wait.until(ExpectedConditions.visibilityOfElementLocated(
            By.xpath("//h1[contains(text(),'Lista de sucursales')]")
        ));

        System.out.println("Módulo de Sucursales abierto correctamente");
    }


    //  Abrir formulario de Crear Sucursal 
    @Test(priority = 3)
    public void IrFormularioCrearSucursales() {
    	WebElement btnCrear = wait.until(ExpectedConditions.elementToBeClickable(
    	        By.xpath("//a[contains(text(),'Crear sucursal')]")
    	    ));
    	    btnCrear.click();

    	    // Espera explícita a que el input de nombre esté visible
    	    WebElement inputNombre = wait.until(ExpectedConditions.visibilityOfElementLocated(
    	        By.xpath("//input[@placeholder='Nombre de la sucursal']")
    	    ));

    	    Assert.assertNotNull(inputNombre, "No se abrió el formulario de crear sucursal");
    	    System.out.println("Formulario de Crear Sucursal abierto correctamente");
    }

    // Crear sucursal 
 @Test(priority = 4)
    public void CrearSucursal() {
        try {
            // Localizar campos
            WebElement inputNombre = driver.findElement(By.xpath("//input[@placeholder='Nombre de la sucursal']"));
            WebElement inputDireccion = driver.findElement(By.xpath("//input[@placeholder='Dirección de la sucursal']"));

            // Nombre
            inputNombre.clear();
            inputNombre.click();
            inputNombre.sendKeys(NOMBRE_SUCURSAL);
            inputNombre.sendKeys(Keys.TAB);   // dispara evento de cambio
            Thread.sleep(1000);               // pequeña espera para que Livewire procese

            // Dirección
            inputDireccion.clear();
            inputDireccion.click();
            inputDireccion.sendKeys(DIRECCION_SUCURSAL);
            inputDireccion.sendKeys(Keys.TAB); // dispara evento de cambio
            Thread.sleep(1000);                // pequeña espera

            // Guardar
            WebElement btnGuardar = driver.findElement(By.xpath("//button[@type='submit' and contains(text(),'Guardar')]"));
            btnGuardar.click();

            Thread.sleep(2000); // esperar que se actualice la lista

            // Verificar
            WebElement sucursalCreada = driver.findElement(By.xpath("//h3[contains(text(),'" + NOMBRE_SUCURSAL + "')]"));
            Assert.assertNotNull(sucursalCreada, "❌ La sucursal no se creó correctamente");
            System.out.println("✅ Sucursal creada correctamente: " + NOMBRE_SUCURSAL);

        } catch (Exception e) {
            e.printStackTrace();
            Assert.fail("Error al crear la sucursal: " + e.getMessage());
        }
    }



    // Cierre de sesión y cierre de navegador
 	@AfterClass
    public void cerrarDriver() {
        try {
            WebElement btnCerrar = driver.findElement(By.xpath("//button[contains(.,'Cerrar sesión')]"));
            btnCerrar.click();
            esperarCargaPagina();
        } catch (Exception ignored) {}
        if (driver != null) {
            driver.quit();
        }
    }
}
