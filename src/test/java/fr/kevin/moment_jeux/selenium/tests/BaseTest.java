package fr.kevin.moment_jeux.selenium.tests;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import io.qameta.allure.*;
import io.qameta.allure.Feature;



import java.util.Map;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.DEFINED_PORT)
@ActiveProfiles("test")
public abstract class BaseTest {

    protected WebDriver driver;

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
