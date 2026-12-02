package fr.kevin.moment_jeux.selenium.tests;

import fr.kevin.moment_jeux.selenium.pages.GameListPage;
import fr.kevin.moment_jeux.selenium.pages.HomePage;
import fr.kevin.moment_jeux.selenium.pages.LoginPage;
import fr.kevin.moment_jeux.selenium.pages.RegisterPage;
import io.qameta.allure.*;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Feature("Connexion")
public class LoginTest extends BaseTest {

    @Test
    @Story("Se connecter avec son pseudo")
    @Severity(SeverityLevel.BLOCKER)
    @Description("L'admin se connecte avec son pseudo")
    void testLoginPageIsDisplayed() {
        LoginPage loginPage = new LoginPage(driver).open();
        assertTrue(loginPage.isDisplayed());
        assertEquals("Se connecter", loginPage.getPageTitle());
    }

    @Test
    void testGamesPageRedirectsToLogin() {
        new GameListPage(driver).open();
        assertTrue(new LoginPage(driver).isDisplayed());
    }

    @Test
    void testNavigateBackToLogin() {
        LoginPage loginPage = new LoginPage(driver).open();
        RegisterPage registerPage = loginPage.goToRegister();
        assertEquals(registerPage.url(), registerPage.currentUrl());

        registerPage.back();
        assertTrue(loginPage.isDisplayed());

        loginPage.forward();
        assertEquals(registerPage.url(), registerPage.currentUrl());
    }

    @Test
    void testLoginFormElements() {
        LoginPage loginPage = new LoginPage(driver).open();
        assertTrue(loginPage.isDisplayed());
        assertEquals("Pseudo ou email", loginPage.getUsernamePlaceholder());
        assertEquals("password", loginPage.getPasswordFieldType());
        assertTrue(loginPage.getHeading().contains("Se connecter"));
        assertTrue(loginPage.hasRegisterLink());
    }

    @Test
    void testLoginAsGamer() {
        HomePage homePage = new LoginPage(driver).open().loginAs("jacklynhyde", "123");
        assertEquals("Avis", homePage.getPageTitle());
        assertEquals("jacklynhyde", homePage.getLoggedUserName());
    }

    @Test
    void testLoginWithEmail() {
        HomePage homePage = new LoginPage(driver).open().loginWithEnter("admin@gmail.com", "123");
        assertEquals("admin", homePage.getLoggedUserName());
    }

    @Test
    void testLoginWithWrongPassword() {
        LoginPage loginPage = new LoginPage(driver).open().loginExpectingError("admin", "wrong-password");
        assertEquals("Identifiants sont incorrects !", loginPage.getErrorMessage());
        assertTrue(loginPage.currentUrl().contains("error"));
    }

    @Test
    void testLogout() {
        LoginPage loginPage = new LoginPage(driver).open().loginAs("admin", "123").logout();
        assertTrue(loginPage.isDisplayed());

        new GameListPage(driver).open();
        assertTrue(loginPage.isDisplayed());
    }
}
