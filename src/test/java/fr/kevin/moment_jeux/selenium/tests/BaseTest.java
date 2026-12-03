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
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.openqa.selenium.remote.LocalFileDetector;
import org.openqa.selenium.Dimension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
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
    public void setUp() throws IOException {
        String datasource = environment.getRequiredProperty("spring.datasource.url");
        TestData.verifyTestUrl(datasource);

        if (!datasource.equals(TestData.property("spring.datasource.url"))) {
            throw new IllegalStateException("Spring and cleanup must use the same test datasource");
        }

        boolean headless = Boolean.parseBoolean(System.getenv("HEADLESS"));
        String browser = System.getenv().getOrDefault("BROWSER", "chrome");
        String gridUrl = System.getenv("GRID_URL");

        // System.out.println("Browser: " + browser);
        if ("chrome".equalsIgnoreCase(browser)) {
            ChromeOptions options = new ChromeOptions();
            String chromeBinary = System.getenv("SELENIUM_CHROME_BINARY");

            if (chromeBinary != null && !chromeBinary.isBlank() && (gridUrl == null || gridUrl.isBlank())) {
                options.setBinary(chromeBinary);
            }

            options.setExperimentalOption("prefs", Map.of("profile.password_manager_leak_detection", false));
            options.addArguments("--lang=fr-FR");

            if (headless) options.addArguments("--headless=new");
            driver = gridUrl == null || gridUrl.isBlank() ? new ChromeDriver(options)
                    : new RemoteWebDriver(URI.create(gridUrl).toURL(), options);

        } else if ("firefox".equalsIgnoreCase(browser)) {
            FirefoxOptions options = new FirefoxOptions();
            options.addPreference("intl.accept_languages", "fr-FR,fr");

            if (headless) options.addArguments("-headless");

            driver = gridUrl == null || gridUrl.isBlank() ? new FirefoxDriver(options)
                    : new RemoteWebDriver(URI.create(gridUrl).toURL(), options);

        } else if ("edge".equalsIgnoreCase(browser)) {
            EdgeOptions options = new EdgeOptions();
            options.addArguments("--window-size=1920,1080");
            if (headless) options.addArguments("--headless");

            driver = gridUrl == null || gridUrl.isBlank() ? new EdgeDriver(options)
                    : new RemoteWebDriver(URI.create(gridUrl).toURL(), options);

        } else {
            throw new IllegalArgumentException("Unsupported browser: " + browser);
        }

        if (gridUrl != null && !gridUrl.isBlank()) {
            ((RemoteWebDriver) driver).setFileDetector(new LocalFileDetector());
        }

        driver.manage().window().setSize(new Dimension(1920, 1080));
        writeEnvironment((RemoteWebDriver) driver, gridUrl);
    }

    private static synchronized void writeEnvironment(RemoteWebDriver browser, String gridUrl) throws IOException {
        Path directory = Path.of(System.getProperty("allure.results.directory", "target/allure-results"));
        Files.createDirectories(directory);
        Properties properties = new Properties();
        properties.setProperty("Browser", browser.getCapabilities().getBrowserName());
        properties.setProperty("Browser.version", browser.getCapabilities().getBrowserVersion());
        properties.setProperty("Grid", gridUrl == null || gridUrl.isBlank() ? "local" : gridUrl);

        try (var output = Files.newOutputStream(directory.resolve("environment.properties"))) {
            properties.store(output, null);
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
