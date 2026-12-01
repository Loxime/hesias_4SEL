package fr.kevin.moment_jeux.selenium.tests;

import fr.kevin.moment_jeux.selenium.pages.HomePage;
import fr.kevin.moment_jeux.selenium.pages.LoginPage;
import fr.kevin.moment_jeux.selenium.pages.RegisterPage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class RegisterTest extends BaseTest {
    private static final LocalDate BIRTH_DATE = LocalDate.of(2000, 1, 15);
    private static final String PASSWORD = "TestPassword123";

    private RegisterPage registerPage;

    @BeforeEach
    void openRegistration() {
        registerPage = new RegisterPage(driver);
        registerPage.open();
    }

    @Test
    void testRegisterNewGamer() {
        String nickname = "gamer-" + UUID.randomUUID().toString().substring(0, 18);
        registerPage.fillForm(nickname, nickname + "@example.com", BIRTH_DATE, PASSWORD);
        registerPage.submit();

        LoginPage loginPage = new LoginPage(driver);
        loginPage.awaitOpen();
        assertEquals("Votre compte a été créé avec succès !", loginPage.registrationSuccess());

        loginPage.login(nickname, PASSWORD);
        assertEquals(nickname, new HomePage(driver).loggedInNickname());
    }

    @Test
    void testRegisterWithEmptyForm() {
        registerPage.submit();

        List<String> errors = registerPage.errors();
        assertEquals(registerPage.url(), registerPage.currentUrl());
        assertEquals(4, errors.size());
        assertTrue(errors.contains("Le pseudo est obligatoire"));
    }

    @Test
    void testRegisterWithInvalidNickname() {
        registerPage.fillForm("é", "gamer-" + UUID.randomUUID() + "@example.com", BIRTH_DATE, PASSWORD);
        registerPage.submit();

        assertTrue(registerPage.nicknameError().startsWith("Le pseudo doit contenir entre 3 et 30 caractères"));
    }
}
