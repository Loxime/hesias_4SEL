package fr.kevin.moment_jeux.selenium.tests;

import fr.kevin.moment_jeux.selenium.pages.LoginPage;
import fr.kevin.moment_jeux.selenium.pages.RegisterPage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class RegisterTest extends BaseTest {
    private static final String BIRTH_DATE = "2000-01-15";
    private static final String PASSWORD = "TestPassword123";

    private RegisterPage registerPage;

    @BeforeEach
    void openRegistration() {
        registerPage = new RegisterPage(driver).open();
    }

    @Test
    void testRegisterNewGamer() {
        String nickname = "gamer-" + UUID.randomUUID().toString().substring(0, 18);
        LoginPage loginPage = registerPage.fillForm(nickname, nickname + "@example.com", BIRTH_DATE, PASSWORD)
                .submit();
        assertTrue(loginPage.isDisplayed());
        assertEquals("Votre compte a été créé avec succès !", loginPage.getFlashMessage());
        assertEquals(nickname, loginPage.loginAs(nickname, PASSWORD).getLoggedUserName());
    }

    @Test
    void testRegisterWithEmptyForm() {
        List<String> errors = registerPage.submitExpectingErrors().getErrorMessages();
        assertEquals(registerPage.url(), registerPage.currentUrl());
        assertEquals(4, errors.size());
        assertTrue(errors.contains("Le pseudo est obligatoire"));
    }

    @Test
    void testRegisterWithInvalidNickname() {
        registerPage.fillForm("é", "gamer-" + UUID.randomUUID() + "@example.com", BIRTH_DATE, PASSWORD)
                .submitExpectingErrors();
        assertTrue(registerPage.getNicknameError().startsWith("Le pseudo doit contenir entre 3 et 30 caractères"));
    }
}
