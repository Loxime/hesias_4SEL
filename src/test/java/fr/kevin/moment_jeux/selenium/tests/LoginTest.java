package fr.kevin.moment_jeux.selenium.tests;

import fr.kevin.moment_jeux.selenium.pages.GamePage;
import fr.kevin.moment_jeux.selenium.pages.HomePage;
import fr.kevin.moment_jeux.selenium.pages.LoginPage;
import fr.kevin.moment_jeux.selenium.pages.RegisterPage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class LoginTest extends BaseTest {
    private LoginPage loginPage;
    private HomePage homePage;

    @BeforeEach
    void createPages() {
        loginPage = new LoginPage(driver);
        homePage = new HomePage(driver);
    }

    @Test
    void testLoginPageIsDisplayed() {
        loginPage.open();
        assertEquals("Se connecter", loginPage.title());
    }

    @Test
    void testGamesPageRedirectsToLogin() {
        new GamePage(driver).open();
        loginPage.awaitOpen();
        assertEquals(loginPage.url(), loginPage.currentUrl());
    }

    @Test
    void testNavigateBackToLogin() {
        RegisterPage registerPage = new RegisterPage(driver);
        loginPage.open();
        registerPage.open();

        registerPage.back();
        assertEquals(loginPage.url(), loginPage.currentUrl());
        loginPage.forward();
        assertEquals(registerPage.url(), registerPage.currentUrl());
    }

    @Test
    void testLoginFormElements() {
        loginPage.open();

        assertTrue(loginPage.isUsernameDisplayed());
        assertEquals("Pseudo ou email", loginPage.usernamePlaceholder());
        assertEquals("password", loginPage.passwordType());
        assertTrue(loginPage.heading().contains("Se connecter"));
        assertTrue(loginPage.isRegisterLinkDisplayed());
    }

    @Test
    void testLoginAsGamer() {
        String nickname = "jacklynhyde";
        loginPage.login(nickname, "123");

        homePage.awaitOpen();
        assertEquals("Avis", homePage.title());
        assertEquals(nickname, homePage.loggedInNickname());
    }

    @Test
    void testLoginWithEmail() {
        loginPage.login("admin@gmail.com", "123");
        assertEquals("admin", homePage.loggedInNickname());
    }

    @Test
    void testLoginWithWrongPassword() {
        loginPage.login("admin", "wrong-password");

        assertEquals("Identifiants sont incorrects !", loginPage.loginError());
        assertTrue(loginPage.currentUrl().contains("error"));
    }

    @Test
    void testLogout() {
        loginPage.login("admin", "123");
        homePage.logout();

        loginPage.awaitOpen();
        assertEquals(loginPage.url(), loginPage.currentUrl());

        new GamePage(driver).open();
        loginPage.awaitOpen();
        assertEquals(loginPage.url(), loginPage.currentUrl());
    }
}
