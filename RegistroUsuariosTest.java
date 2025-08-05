package test1;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.monte.media.Format;
import org.monte.media.math.Rational;
import org.monte.screenrecorder.ScreenRecorder;

import java.awt.*;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.time.Duration;
import java.util.Date;
import java.util.concurrent.TimeUnit;

import static org.monte.media.FormatKeys.*;
import static org.monte.media.VideoFormatKeys.*;

public class RegistroUsuariosTest {

    private static final String EXCEL_FILE = "C:\\Users\\Acero\\trabajofinalmartes\\TrabajoDavidFinal\\src\\main\\java\\test1\\pruebarobotjava.xlsx";
    private static final String URL = "http://localhost:5173/";
    private WebDriver driver;
    private WebDriverWait wait;
    private ScreenRecorder screenRecorder;

    @Test
    public void testRegistroUsuariosDesdeExcel() throws IOException, InterruptedException, AWTException {
        FileInputStream fileInputStream = new FileInputStream(EXCEL_FILE);
        Workbook workbook = new XSSFWorkbook(fileInputStream);
        Sheet sheet = workbook.getSheet("Sheet1");

        boolean isFirstRow = true;
        for (Row row : sheet) {
            if (isFirstRow) {
                isFirstRow = false;
                continue;
            }

            UsuarioData usuario = extraerDatosUsuario(row);
            procesarRegistroUsuario(usuario);
        }

        workbook.close();
        fileInputStream.close();
    }

    private UsuarioData extraerDatosUsuario(Row row) {
        UsuarioData usuario = new UsuarioData();
        usuario.cedula = getStringValueFromCell(row.getCell(0));
        usuario.nombre = getStringValueFromCell(row.getCell(1));
        usuario.primerApellido = getStringValueFromCell(row.getCell(2));
        usuario.segundoApellido = getStringValueFromCell(row.getCell(3));
        usuario.fechaNacimiento = getFormattedDateValueFromCell(row.getCell(4));
        usuario.telefono = getStringValueFromCell(row.getCell(5));
        usuario.correoElectronico = getStringValueFromCell(row.getCell(6));
        usuario.contraseña = getStringValueFromCell(row.getCell(7));
        usuario.confirmarContraseña = getStringValueFromCell(row.getCell(8));
        return usuario;
    }

    private void procesarRegistroUsuario(UsuarioData usuario) throws IOException, InterruptedException, AWTException {
        inicializarDriver();
        iniciarGrabacion("registro_" + usuario.nombre + "_" + System.currentTimeMillis());
        
        try {
            navegarAPagina();
            abrirFormularioRegistro();
            llenarFormularioRegistro(usuario);
            confirmarRegistro();
            Thread.sleep(3000);
        } finally {
            detenerGrabacion();
            cerrarDriver();
        }
    }

    private void inicializarDriver() {
        driver = new ChromeDriver();
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        driver.manage().timeouts().implicitlyWait(10, TimeUnit.SECONDS);
        driver.manage().window().maximize();
    }

    private void navegarAPagina() {
        driver.get(URL);
        wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//a[contains(text(),'Inicio')]"))).click();
        sleep(2000);
    }

    private void abrirFormularioRegistro() {
        WebElement dropdownToggle = wait.until(ExpectedConditions.elementToBeClickable(
            By.xpath("//a[@class='nav-link dropdown-toggle']")));
        dropdownToggle.click();
        sleep(2000);

        WebElement registrarseLink = wait.until(ExpectedConditions.elementToBeClickable(
            By.xpath("//a[@class='dropdown-item' and @data-bs-target='#registro']")));
        registrarseLink.click();
        sleep(2000);
    }

    private void llenarFormularioRegistro(UsuarioData usuario) {
        wait.until(ExpectedConditions.elementToBeClickable(By.id("inputCedula")));
        
        driver.findElement(By.id("inputCedula")).sendKeys(usuario.cedula);
        driver.findElement(By.id("inputNombre")).sendKeys(usuario.nombre);
        driver.findElement(By.id("inputApellido1")).sendKeys(usuario.primerApellido);
        driver.findElement(By.id("inputApellido2")).sendKeys(usuario.segundoApellido);
        driver.findElement(By.id("inputFechaNac")).sendKeys(usuario.fechaNacimiento);
        driver.findElement(By.id("inputTelefono")).sendKeys(usuario.telefono);
        driver.findElement(By.id("inputCorreo")).sendKeys(usuario.correoElectronico);
        driver.findElement(By.id("inputContraseña1")).sendKeys(usuario.contraseña);
        driver.findElement(By.id("inputContraseña2")).sendKeys(usuario.confirmarContraseña);
        
        sleep(2000);
        
        WebElement registrarButton = driver.findElement(By.xpath("//button[@type='submit' and text()='Registrar']"));
        registrarButton.click();
    }

    private void confirmarRegistro() {
        try {
            WebElement okButton = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//button[contains(text(),'OK')]")));
            okButton.click();
            sleep(3000);
        } catch (Exception e) {
            System.out.println("No se encontró el botón OK de confirmación: " + e.getMessage());
        }
    }

    private void iniciarGrabacion(String fileName) throws IOException, AWTException {
        GraphicsConfiguration gc = GraphicsEnvironment
                .getLocalGraphicsEnvironment()
                .getDefaultScreenDevice()
                .getDefaultConfiguration();

        this.screenRecorder = new ScreenRecorder(gc, 
            new Format(MediaTypeKey, MediaType.FILE, MimeTypeKey, MIME_AVI),
            new Format(MediaTypeKey, MediaType.VIDEO, EncodingKey, ENCODING_AVI_TECHSMITH_SCREEN_CAPTURE,
                    CompressorNameKey, ENCODING_AVI_TECHSMITH_SCREEN_CAPTURE, DepthKey, 24, 
                    FrameRateKey, Rational.valueOf(15), QualityKey, 1.0f, KeyFrameIntervalKey, 15 * 60),
            new Format(MediaTypeKey, MediaType.VIDEO, EncodingKey, "black", FrameRateKey, Rational.valueOf(30)),
            null);
        this.screenRecorder.start();
    }

    private void detenerGrabacion() throws IOException {
        if (this.screenRecorder != null) {
            this.screenRecorder.stop();
        }
    }

    private void cerrarDriver() {
        if (driver != null) {
            driver.quit();
        }
    }

    private void sleep(long milliseconds) {
        try {
            Thread.sleep(milliseconds);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private String getStringValueFromCell(Cell cell) {
        if (cell == null) {
            return "";
        }
        if (cell.getCellType() == CellType.NUMERIC) {
            return String.valueOf((long) cell.getNumericCellValue());
        }
        return cell.getStringCellValue();
    }

    private String getFormattedDateValueFromCell(Cell cell) {
        if (cell == null) {
            return "";
        }
        if (cell.getCellType() == CellType.NUMERIC && DateUtil.isCellDateFormatted(cell)) {
            Date date = cell.getDateCellValue();
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
            return dateFormat.format(date);
        }
        return cell.toString();
    }

    private static class UsuarioData {
        String cedula;
        String nombre;
        String primerApellido;
        String segundoApellido;
        String fechaNacimiento;
        String telefono;
        String correoElectronico;
        String contraseña;
        String confirmarContraseña;
    }
}