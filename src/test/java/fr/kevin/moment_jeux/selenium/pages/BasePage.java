package fr.kevin.moment_jeux.selenium.pages;

import fr.kevin.moment_jeux.selenium.data.TestData;
import io.qameta.allure.Allure;
import io.qameta.allure.Step;
import io.qameta.allure.model.Parameter;
import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;
import java.time.LocalDate;

public abstract class BasePage {

    protected static final String BASE_URL = System.getenv().getOrDefault("BASE_URL",
            "http://localhost:" + TestData.property("server.port"));
    private static final By FLASH_MESSAGE = By.cssSelector(".alert");

    protected final WebDriver driver;
    protected final WebDriverWait wait;


    protected BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    protected void goTo(String path) {
        driver.get(BASE_URL + path);
    }

    protected void protectStepParameters() {
        Allure.getLifecycle().updateStep(step -> step.getParameters().stream()
                .filter(parameter -> parameter.getMode() == Parameter.Mode.MASKED)
                .forEach(parameter -> parameter.setValue("[masqué]")));
    }

    protected WebElement waitVisible(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    protected WebElement waitClickable(By locator) {
        return wait.until(ExpectedConditions.elementToBeClickable(locator));
    }

    protected void click(By locator) {
        waitClickable(locator).click();
    }

    protected void scrollToCenter(WebElement element) {
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].scrollIntoView({block: 'center', behavior: 'instant'});", element);
    }

    protected void type(By locator, String text) {
        WebElement field = waitVisible(locator);
        field.clear();
        field.sendKeys(text);
    }

    protected void setDate(By locator, LocalDate date) {
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].value = arguments[1];", waitVisible(locator), date.toString());
    }

    protected void waitForUrl(String url) {
        wait.until(ExpectedConditions.urlToBe(url));
    }

    public String getPageTitle() {
        return driver.getTitle();
    }

    public String currentUrl() {
        return driver.getCurrentUrl();
    }

    @Step("Revenir à la page précédente")
    public void back() {
        driver.navigate().back();
    }

    @Step("Revenir à la page suivante dans l’historique")
    public void forward() {
        driver.navigate().forward();
    }

    protected List<String> getTexts(By locator) {
        return driver.findElements(locator).stream().map(WebElement::getText).toList();
    }

    protected void clickAndWaitReload(By locator) {
        WebElement element = waitClickable(locator);
        scrollToCenter(element);
        element.click();
        wait.until(ExpectedConditions.stalenessOf(element));
    }

    public String tabId() {
        return driver.getWindowHandle();
    }

    protected String getText(By locator) {
        return waitVisible(locator).getText();
    }

    protected boolean isPresent(By locator) {
        return !driver.findElements(locator).isEmpty();
    }

    protected boolean isVisible(By locator) {
        return driver.findElements(locator).stream().anyMatch(WebElement::isDisplayed);
    }

    public String getFlashMessage() {
        return getText(FLASH_MESSAGE);
    }

    public boolean isFlashMessageGone() {
        return wait.until(ExpectedConditions.invisibilityOfElementLocated(FLASH_MESSAGE));
    }

    public String getAlertText() {
        return waitForAlert().getText();
    }

    @Step("Confirmer l’action demandée")
    public void acceptAlert() {
        waitForAlert().accept();
    }

    @Step("Annuler l’action demandée")
    public void dismissAlert() {
        waitForAlert().dismiss();
    }

    private Alert waitForAlert() {
        return wait.until(ExpectedConditions.alertIsPresent());
    }

    @Step("Fermer l’onglet et revenir au site")
    public void closeTab() {
        String current = driver.getWindowHandle();
        String remaining = driver.getWindowHandles().stream()
                .filter(handle -> !handle.equals(current))
                .findFirst().orElseThrow(() -> new IllegalStateException("No other tab is open"));
        driver.close();
        driver.switchTo().window(remaining);
    }
}
