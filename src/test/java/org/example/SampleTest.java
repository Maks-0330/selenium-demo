package org.example;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.remote.options.BaseOptions;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import java.net.MalformedURLException;
import java.net.URL;
import java.time.Duration;
import java.util.List;

public class SampleTest {

    private AndroidDriver driver;
    private final Duration WAIT_TIME = Duration.ofSeconds(10); // Загальний час очікування

    @BeforeClass
    public void setUp() throws MalformedURLException {
        // Налаштування Capabilities
        BaseOptions options = new BaseOptions();
        options.setCapability("platformName", "Android");
        options.setCapability("appium:deviceName", "emulator-5554");
        options.setCapability("appium:automationName", "UiAutomator2");
        options.setCapability("appium:appPackage", "com.androidsample.generalstore");
        options.setCapability("appium:app", "/Users/maksimohrimenko/Downloads/testApp.apk");
        options.setCapability("appium:autoGrantPermissions", true);
        options.setCapability("appium:newCommandTimeout", 120);

        driver = new AndroidDriver(new URL("http://127.0.0.1:4723/wd/hub"), options);
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
    }

    // --- Тест 1: Перевірка валідації імені (Priority 1) ---
    @Test(priority = 1)
    public void submitFormWithoutNameTest() {
        System.out.println("Тест 1: Перевірка валідації імені");

        driver.findElement(By.id("com.androidsample.generalstore:id/btnLetsShop")).click();

        WebDriverWait wait = new WebDriverWait(driver, WAIT_TIME);
        String toastMessageXPath = "//android.widget.Toast[1]";

        wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath(toastMessageXPath)));
        String toastMessage = driver.findElement(By.xpath(toastMessageXPath)).getText();

        Assert.assertEquals(toastMessage, "Please enter your name", "Повідомлення про помилку не співпадає.");
    }

    // --- Тест 2: Успішний вхід (Priority 2) ---
    @Test(priority = 2)
    public void successfulLoginTest() {
        System.out.println("Тест 2: Успішний вхід");

        WebElement nameField = driver.findElement(By.id("com.androidsample.generalstore:id/nameField"));
        nameField.clear();
        nameField.sendKeys("Maksim Ohrymenko");

        driver.findElement(By.id("com.androidsample.generalstore:id/spinnerCountry")).click();
        driver.findElement(AppiumBy.androidUIAutomator("new UiScrollable(new UiSelector()).scrollIntoView(text(\"Argentina\"));"));
        driver.findElement(By.xpath("//android.widget.TextView[@text='Argentina']")).click();

        driver.findElement(By.id("com.androidsample.generalstore:id/radioFemale")).click();

        driver.findElement(By.id("com.androidsample.generalstore:id/btnLetsShop")).click();

        // ВИПРАВЛЕННЯ StaleElementReferenceException: очікуємо елемент і отримуємо його текст в одному потоці
        WebDriverWait wait = new WebDriverWait(driver, WAIT_TIME);
        wait.until(ExpectedConditions.presenceOfElementLocated(By.id("com.androidsample.generalstore:id/toolbar_title")));

        String actualTitle = driver.findElement(By.id("com.androidsample.generalstore:id/toolbar_title")).getText();
        Assert.assertEquals(actualTitle, "Products", "Не вдалося перейти на сторінку Products.");
    }

    // --- Тест 3: Додавання товару в кошик та перевірка суми (Priority 3) ---
    @Test(priority = 3)
    public void addItemToCartAndVerifyTotalTest() {
        System.out.println("Тест 3: Додавання товару в кошик");

        WebDriverWait wait = new WebDriverWait(driver, WAIT_TIME);

        By addToCartId = By.id("com.androidsample.generalstore:id/productAddCart");

        // 1. Додаємо товари
        driver.findElements(addToCartId).get(0).click();
        driver.findElements(addToCartId).get(0).click();

        // 2. Додаємо явну паузу для оновлення DOM/лічильника (ВИПРАВЛЕННЯ TimeoutException)
        try {
            Thread.sleep(1500); // 1.5 секунди
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        // 3. Переходимо до кошика
        By cartButtonId = By.id("com.androidsample.generalstore:id/appbar_btn_cart");

        WebElement cartButton = wait.until(ExpectedConditions.elementToBeClickable(cartButtonId));
        cartButton.click();

        // 4. Перевірка, що ми на сторінці кошика
        wait.until(ExpectedConditions.presenceOfElementLocated(By.id("com.androidsample.generalstore:id/toolbar_title")));

        Assert.assertEquals(driver.findElement(By.id("com.androidsample.generalstore:id/toolbar_title")).getText(),
                "Cart", "Не вдалося перейти на сторінку Cart.");

        // 5. Розрахунок та перевірка загальної суми
        List<WebElement> priceList = driver.findElements(By.id("com.androidsample.generalstore:id/productPrice"));
        double totalSum = 0;
        for (WebElement priceElement : priceList) {
            String priceText = priceElement.getText().substring(1).trim();
            totalSum += Double.parseDouble(priceText);
        }

        String cleanDisplayedTotal = driver.findElement(By.id("com.androidsample.generalstore:id/totalAmountLbl")).getText()
                .replace("Total Amount: ", "")
                .replace("$", "")
                .trim();
        double displayedTotal = Double.parseDouble(cleanDisplayedTotal);

        Assert.assertEquals(totalSum, displayedTotal, 0.001, "Розрахована сума не співпадає з відображеною.");
    }

    // --- Тест 4: Перехід назад та завершення (Priority 4) ---
    @Test(priority = 4)
    public void navigateBackAndCheckExit() {
        System.out.println("Тест 4: Перевірка навігації назад та завершення");

        WebDriverWait wait = new WebDriverWait(driver, WAIT_TIME);

        // 1. Натискаємо стрілку "Назад" (ми на сторінці Cart після Тесту 3)
        // Елемент "Navigate up" існує на сторінці Cart
        By navigateUpButton = By.xpath("//android.widget.ImageButton[@content-desc='Navigate up']");
        wait.until(ExpectedConditions.presenceOfElementLocated(navigateUpButton)).click();

        // 2. Перевіряємо, що ми повернулися на сторінку "Products"
        wait.until(ExpectedConditions.presenceOfElementLocated(By.id("com.androidsample.generalstore:id/toolbar_title")));

        Assert.assertEquals(driver.findElement(By.id("com.androidsample.generalstore:id/toolbar_title")).getText(),
                "Products", "Не вдалося повернутися на сторінку Products.");

        // 3. Емуляція виходу
        driver.navigate().back(); // На сторінку реєстрації
    }

    @AfterClass
    public void tearDown() {
        if (driver != null) {
            // driver.navigate().back(); // Додатковий бек для чистоти, якщо потрібно
            driver.quit(); // Закриває додаток і сесію Appium
        }
    }
}