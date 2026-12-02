package fr.kevin.moment_jeux.selenium.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;

public class LoginPage extends BasePage {
    private static final String PATH = "/login";
    private static final By USERNAME = By.name("username");
    private static final By PASSWORD = By.name("password");
    private static final By SUBMIT = By.cssSelector("form button[type='submit']");
    private static final By REGISTER_LINK = By.cssSelector("a[href='/inscription']");
    private static final By ERROR = By.cssSelector("form .invalid-feedback");

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    public LoginPage open() {
        goTo(PATH);
        return this;
    }

    LoginPage awaitOpen() {
        waitForUrl(BASE_URL + PATH);
        waitVisible(USERNAME);
        return this;
    }

    public HomePage loginAs(String username, String password) {
        fillCredentials(username, password);
        click(SUBMIT);
        return new HomePage(driver).awaitOpen();
    }

    public HomePage loginWithEnter(String username, String password) {
        fillCredentials(username, password);
        waitVisible(PASSWORD).sendKeys(Keys.ENTER);
        return new HomePage(driver).awaitOpen();
    }

    public LoginPage loginExpectingError(String username, String password) {
        fillCredentials(username, password);
        click(SUBMIT);
        return this;
    }

    public String getUsernamePlaceholder() {
        return waitVisible(USERNAME).getDomAttribute("placeholder");
    }

    public String getPasswordFieldType() {
        return waitVisible(PASSWORD).getDomAttribute("type");
    }

    public String getHeading() {
        return getText(By.cssSelector("form h1"));
    }

    public boolean hasRegisterLink() {
        return isPresent(REGISTER_LINK);
    }

    public RegisterPage goToRegister() {
        click(REGISTER_LINK);
        return new RegisterPage(driver);
    }

    public boolean isDisplayed() {
        return isVisible(USERNAME) && isVisible(PASSWORD);
    }

    public String getErrorMessage() {
        return getText(ERROR);
    }

    private void fillCredentials(String username, String password) {
        type(USERNAME, username);
        type(PASSWORD, password);
    }
}
