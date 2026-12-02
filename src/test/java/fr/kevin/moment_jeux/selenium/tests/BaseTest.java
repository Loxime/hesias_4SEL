package fr.kevin.moment_jeux.selenium.tests;

import io.qameta.allure.Allure;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.AfterTestExecutionCallback;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.io.ByteArrayInputStream;
import java.util.Map;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.DEFINED_PORT)
@ActiveProfiles("test")
public abstract class BaseTest {

    protected WebDriver driver;

    @RegisterExtension
    final AfterTestExecutionCallback screenshotOnFailure = context -> {
        if (context.getExecutionException().isEmpty() || !(driver instanceof TakesScreenshot browser)) {
            return;
        }
        try {
            byte[] screenshot = browser.getScreenshotAs(OutputType.BYTES);
            Allure.addAttachment("Capture d’écran au moment de l’échec", "image/png",
                    new ByteArrayInputStream(screenshot), ".png");
        } catch (RuntimeException captureFailure) {
            Throwable testFailure = context.getExecutionException().orElseThrow();
            if (testFailure != captureFailure) {
                testFailure.addSuppressed(captureFailure);
            }
        }
    };

    @BeforeEach
    public void setUp() {
        boolean headless = Boolean.parseBoolean(System.getenv("HEADLESS"));
        ChromeOptions options = new ChromeOptions();
        String chromeBinary = System.getenv("SELENIUM_CHROME_BINARY");
        if (chromeBinary != null && !chromeBinary.isBlank()) {
            options.setBinary(chromeBinary);
        }
        // Disable the check passsword security from the web browser
        options.setExperimentalOption("prefs", Map.of(
                "profile.password_manager_leak_detection", false
        ));
        if (headless) {
            options.addArguments("--headless", "--window-size=1920,1080");
        }
        driver = new ChromeDriver(options);
        if (!headless) {
            driver.manage().window().maximize();
        }
    }

    @AfterEach
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

}
