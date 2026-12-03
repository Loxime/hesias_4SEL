package fr.kevin.moment_jeux.selenium.tests;

import fr.kevin.moment_jeux.selenium.data.TestData;

import fr.kevin.moment_jeux.selenium.pages.LoginPage;
import fr.kevin.moment_jeux.selenium.pages.RegisterPage;
import io.qameta.allure.Allure;
import io.qameta.allure.Description;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Feature("Inscription")
public class RegisterTest extends BaseTest {
    private static final String BIRTH_DATE = "2000-01-15";
    private static final String PASSWORD = "TestPassword123";

    private RegisterPage registerPage;

    @Test
    @Story("Une inscription avec un pseudo existant protège le compte")
    void testRegisterWithExistingNickname() {
        String email = UUID.randomUUID() + "@example.com";
        cleanUpWith(() -> TestData.deleteAccount("admin", email));
        LoginPage login = registerPage.fillForm("admin", email, BIRTH_DATE, PASSWORD).submit();
        assertEquals("Votre compte a été créé avec succès !", login.getFlashMessage());
        assertTrue(login.loginExpectingError("admin", PASSWORD).hasLoginError());
        assertEquals("admin", login.open().loginAs("admin", "123").getLoggedUserName());
    }

    @BeforeEach
    void openRegistration() {
        registerPage = new RegisterPage(driver).open();
    }

    @Test
    @DisplayName("Créer un compte joueur et s’y connecter")
    @Story("Un visiteur crée son compte")
    @Description("Un compte aux coordonnées uniques est confirmé et permet immédiatement une connexion sous le pseudo choisi.")
    @Severity(SeverityLevel.CRITICAL)
    void testRegisterNewGamer() {
        String nickname = "gamer-" + UUID.randomUUID().toString().substring(0, 18);
        String email = nickname + "@example.com";
        cleanUpWith(() -> TestData.deleteAccount(nickname, email));
        LoginPage loginPage = registerPage.fillForm(nickname, email, BIRTH_DATE, PASSWORD)
                .submit();
        Allure.step("Vérifier la confirmation et la connexion avec le nouveau compte", () -> {
            assertTrue(loginPage.isDisplayed());
            assertEquals("Votre compte a été créé avec succès !", loginPage.getFlashMessage());
            assertEquals(nickname, loginPage.loginAs(nickname, PASSWORD).getLoggedUserName());
        });
    }

    @Test
    @DisplayName("Signaler les champs obligatoires de l’inscription")
    @Story("Un visiteur corrige son inscription")
    @Description("Un formulaire vide reste affiché avec quatre erreurs, dont celle du pseudo obligatoire.")
    @Severity(SeverityLevel.NORMAL)
    void testRegisterWithEmptyForm() {
        List<String> errors = registerPage.submitExpectingErrors().getErrorMessages();
        Allure.step("Vérifier le maintien du formulaire et les quatre erreurs", () -> {
            assertEquals(registerPage.url(), registerPage.currentUrl());
            assertEquals(4, errors.size());
            assertTrue(errors.contains("Le pseudo est obligatoire"));
        });
    }

    @Test
    @DisplayName("Refuser un pseudo trop court")
    @Story("Un visiteur choisit un pseudo valide")
    @Description("Un pseudo d’un seul caractère est refusé avec un message qui indique les longueurs admises.")
    @Severity(SeverityLevel.NORMAL)
    void testRegisterWithInvalidNickname() {
        registerPage.fillForm("é", "gamer-" + UUID.randomUUID() + "@example.com", BIRTH_DATE, PASSWORD)
                .submitExpectingErrors();
        Allure.step("Vérifier le message sur la longueur du pseudo", () -> {
            assertTrue(registerPage.getNicknameError().startsWith("Le pseudo doit contenir entre 3 et 30 caractères"));
        });
    }
}
