package fr.kevin.moment_jeux.selenium.pages;

import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public abstract class AuthenticatedPage extends BasePage {
    private static final By LOGGED_USER = By.cssSelector("a.logged-user");
    private static final By LOGOUT = By.cssSelector("form[action='/logout'] button[type='submit']");

    protected AuthenticatedPage(WebDriver driver) {
        super(driver);
    }

    public String getLoggedUserName() {
        return getText(LOGGED_USER);
    }

    @Step("Se déconnecter")
    public LoginPage logout() {
        click(LOGOUT);
        return new LoginPage(driver).awaitOpen();
    }

    @Step("Ouvrir son profil")
    public ProfilePage openProfile() {
        click(LOGGED_USER);
        return new ProfilePage(driver);
    }

    public SearchBar getSearchBar() {
        return new SearchBar(driver);
    }

    public Footer getFooter() {
        return new Footer(driver);
    }
}
