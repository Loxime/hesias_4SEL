package fr.kevin.moment_jeux.selenium.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

public class LoginPage extends BasePage {
    private static final String PATH = "/login";
    private static final By USERNAME = By.name("username");
    private static final By PASSWORD = By.name("password");

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    public void open() {
        goTo(PATH);
    }

    public String url() {
        return BASE_URL + PATH;
    }

    public void awaitOpen() {
        waitForUrl(url());
    }

    public void login(String username, String password) {
        open();
        type(USERNAME, username);
        waitVisible(PASSWORD).sendKeys(password, Keys.ENTER);
    }

    public boolean isUsernameDisplayed() {
        return driver.findElement(USERNAME).isDisplayed();
    }

    public String usernamePlaceholder() {
        return waitVisible(USERNAME).getDomAttribute("placeholder");
    }

    public String passwordType() {
        return waitVisible(PASSWORD).getDomAttribute("type");
    }

    public String heading() {
        return waitVisible(By.cssSelector("form h1")).getText();
    }

    public boolean isRegisterLinkDisplayed() {
        return driver.findElement(By.linkText("S'inscrire")).isDisplayed();
    }

    public String loginError() {
        wait.until(ExpectedConditions.urlContains("error"));
        return waitVisible(By.cssSelector("form .invalid-feedback")).getText();
    }

    public String registrationSuccess() {
        return waitVisible(By.cssSelector(".alert-success")).getText();
    }
}
