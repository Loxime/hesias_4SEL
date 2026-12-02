package fr.kevin.moment_jeux.selenium.tests;

import fr.kevin.moment_jeux.selenium.pages.GameListPage;
import fr.kevin.moment_jeux.selenium.pages.HomePage;
import fr.kevin.moment_jeux.selenium.pages.LoginPage;
import fr.kevin.moment_jeux.selenium.pages.RegisterPage;
import io.qameta.allure.Allure;
import io.qameta.allure.Description;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Feature("Connexion")
public class LoginTest extends BaseTest {

    @Test
    @DisplayName("Consulter la page de connexion")
    @Story("Un visiteur accède à son espace")
    @Description("Le formulaire est visible et la page s’intitule « Se connecter ».")
    @Severity(SeverityLevel.TRIVIAL)
    void testLoginPageIsDisplayed() {
        LoginPage loginPage = new LoginPage(driver).open();
        Allure.step("Vérifier le formulaire et le titre", () -> {
            assertTrue(loginPage.isDisplayed());
            assertEquals("Se connecter", loginPage.getPageTitle());
        });
    }

    @Test
    @DisplayName("Rediriger un visiteur vers la connexion")
    @Story("Un visiteur accède au catalogue")
    @Description("L’accès au catalogue sans session mène au formulaire de connexion.")
    @Severity(SeverityLevel.NORMAL)
    void testGamesPageRedirectsToLogin() {
        new GameListPage(driver).open();
        Allure.step("Vérifier le retour à la connexion", () -> {
            assertTrue(new LoginPage(driver).isDisplayed());
        });
    }

    @Test
    @DisplayName("Revenir à la connexion puis avancer vers l’inscription")
    @Story("Un visiteur navigue entre la connexion et l’inscription")
    @Description("L’historique ramène au formulaire de connexion puis rétablit la page d’inscription.")
    @Severity(SeverityLevel.MINOR)
    void testNavigateBackToLogin() {
        LoginPage loginPage = new LoginPage(driver).open();
        RegisterPage registerPage = loginPage.goToRegister();
        Allure.step("Vérifier l’arrivée sur l’inscription", () -> {
            assertEquals(registerPage.url(), registerPage.currentUrl());
        });

        registerPage.back();
        Allure.step("Vérifier le retour à la connexion", () -> {
            assertTrue(loginPage.isDisplayed());
        });

        loginPage.forward();
        Allure.step("Vérifier le retour à l’inscription", () -> {
            assertEquals(registerPage.url(), registerPage.currentUrl());
        });
    }

    @Test
    @DisplayName("Afficher les repères du formulaire de connexion")
    @Story("Un visiteur identifie les champs de connexion")
    @Description("Le champ d’identifiant indique les formats admis, le mot de passe est masqué et l’inscription reste accessible.")
    @Severity(SeverityLevel.TRIVIAL)
    void testLoginFormElements() {
        LoginPage loginPage = new LoginPage(driver).open();
        Allure.step("Vérifier les champs, le titre et le lien d’inscription", () -> {
            assertTrue(loginPage.isDisplayed());
            assertEquals("Pseudo ou email", loginPage.getUsernamePlaceholder());
            assertEquals("password", loginPage.getPasswordFieldType());
            assertTrue(loginPage.getHeading().contains("Se connecter"));
            assertTrue(loginPage.hasRegisterLink());
        });
    }

    @Test
    @DisplayName("Se connecter avec un pseudo valide")
    @Story("Un joueur ouvre une session")
    @Description("Le pseudo valide mène à l’accueil des avis où le joueur retrouve son identité.")
    @Severity(SeverityLevel.BLOCKER)
    void testLoginAsGamer() {
        HomePage homePage = new LoginPage(driver).open().loginAs("jacklynhyde", "123");
        Allure.step("Vérifier l’accueil des avis et l’identité du joueur", () -> {
            assertEquals("Avis", homePage.getPageTitle());
            assertEquals("jacklynhyde", homePage.getLoggedUserName());
        });
    }

    @Test
    @DisplayName("Se connecter par courriel avec la touche Entrée")
    @Story("Un administrateur ouvre une session")
    @Description("La validation au clavier avec une adresse valide ouvre la session du compte administrateur.")
    @Severity(SeverityLevel.BLOCKER)
    void testLoginWithEmail() {
        HomePage homePage = new LoginPage(driver).open().loginWithEnter("admin@gmail.com", "123");
        Allure.step("Vérifier l’identité de l’administrateur connecté", () -> {
            assertEquals("admin", homePage.getLoggedUserName());
        });
    }

    @Test
    @DisplayName("Refuser un mot de passe incorrect")
    @Story("Un utilisateur comprend pourquoi sa connexion a échoué")
    @Description("Le mot de passe invalide laisse l’utilisateur sur l’écran de connexion avec un message explicite.")
    @Severity(SeverityLevel.NORMAL)
    void testLoginWithWrongPassword() {
        LoginPage loginPage = new LoginPage(driver).open().loginExpectingError("admin", "wrong-password");
        Allure.step("Vérifier le message de refus", () -> {
            assertEquals("Identifiants sont incorrects !", loginPage.getErrorMessage());
            assertTrue(loginPage.currentUrl().contains("error"));
        });
    }

    @Test
    @DisplayName("Fermer la session et protéger le catalogue")
    @Story("Un utilisateur quitte son espace")
    @Description("La déconnexion ramène au formulaire et l’accès suivant au catalogue demande une nouvelle connexion.")
    @Severity(SeverityLevel.NORMAL)
    void testLogout() {
        LoginPage loginPage = new LoginPage(driver).open().loginAs("admin", "123").logout();
        Allure.step("Vérifier le retour au formulaire de connexion", () -> {
            assertTrue(loginPage.isDisplayed());
        });

        new GameListPage(driver).open();
        Allure.step("Vérifier que le catalogue est à nouveau protégé", () -> {
            assertTrue(loginPage.isDisplayed());
        });
    }
}
