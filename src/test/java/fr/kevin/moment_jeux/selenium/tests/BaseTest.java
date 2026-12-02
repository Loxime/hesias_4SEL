package fr.kevin.moment_jeux.selenium.tests;

import fr.kevin.moment_jeux.selenium.data.TestData;
import io.qameta.allure.Allure;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.AfterTestExecutionCallback;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.io.ByteArrayInputStream;
import java.util.Map;
import java.util.ArrayDeque;
import java.util.Deque;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.DEFINED_PORT)
@ActiveProfiles("test")
public abstract class BaseTest {

    protected WebDriver driver;
    private final Deque<Executable> cleanups = new ArrayDeque<>();

    @Autowired
    private Environment environment;

    protected void cleanUpWith(Executable cleanup) {
        cleanups.push(cleanup);
    }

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
        String datasource = environment.getRequiredProperty("spring.datasource.url");
        TestData.verifyTestUrl(datasource);
        if (!datasource.equals(TestData.property("spring.datasource.url"))) {
            throw new IllegalStateException("Spring and cleanup must use the same test datasource");
        }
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
        try {
            Assertions.assertAll("Nettoyage des données de test", cleanups.stream());
        } finally {
            if (driver != null) {
                driver.quit();
            }
        }
    }

}
