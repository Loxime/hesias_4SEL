package fr.kevin.moment_jeux.selenium.tests;

import fr.kevin.moment_jeux.selenium.pages.GameListPage;
import fr.kevin.moment_jeux.selenium.pages.GamePage;
import fr.kevin.moment_jeux.selenium.pages.HomePage;
import fr.kevin.moment_jeux.selenium.pages.LoginPage;
import fr.kevin.moment_jeux.selenium.pages.ProfilePage;
import io.qameta.allure.Allure;
import io.qameta.allure.Description;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.ResourceLock;
import org.junit.jupiter.api.parallel.ResourceAccessMode;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Feature("Catalogue des jeux")
// Shared catalogue counts and ordering must stay stable while tests read them.
@ResourceLock(value = "catalog", mode = ResourceAccessMode.READ)
// Review changes can also affect the displayed rankings.
@ResourceLock(value = "reviews", mode = ResourceAccessMode.READ)
public class GameTest extends BaseTest {
    @Test
    @DisplayName("Consulter une fiche depuis le catalogue")
    @Story("Un joueur consulte les caractéristiques d’un jeu")
    @Description("Vérifie les informations de The witcher III après ouverture depuis une carte.")
    @Severity(SeverityLevel.NORMAL)
    void testGameDetails() {
        signIn();
        GamePage game = new GameListPage(driver).open().openGame("The witcher III");
        Allure.step("Vérifier les informations de The witcher III", () -> {
            assertEquals("The witcher III", game.getName());
            assertEquals("CD Projekt Red", game.getPublisher());
            assertEquals("RPG", game.getGenre());
            assertEquals("18/01/2017", game.getReleaseDate());
            assertFalse(game.getPlatforms().isEmpty());
        });
    }

    @Test
    @DisplayName("Consulter le profil du joueur")
    @Story("Un joueur retrouve son identité et ses avis")
    @Description("Vérifie le pseudo, l’âge et l’auteur de tous les avis visibles.")
    @Severity(SeverityLevel.NORMAL)
    void testGamerProfile() {
        ProfilePage profile = signIn().openProfile();
        Allure.step("Vérifier le profil et les auteurs de ses commentaires", () -> {
            assertEquals("jacklynhyde", profile.getNickname());
            assertTrue(profile.getAge().matches("(?s).*\\d+\\s+ans.*"));
            var authors = profile.getReviewAuthors();
            assertFalse(authors.isEmpty());
            assertTrue(authors.stream().allMatch("jacklynhyde"::equals));
        });
    }

    @Test
    @DisplayName("Naviguer avec le fil d’Ariane")
    @Story("Un joueur revient de la fiche à l’accueil")
    @Description("Vérifie les libellés puis les destinations du fil d’Ariane.")
    @Severity(SeverityLevel.MINOR)
    void testBreadcrumb() {
        signIn();
        GamePage game = new GamePage(driver).open("elden-ring");
        Allure.step("Vérifier les deux derniers éléments du fil d’Ariane", () -> {
            var breadcrumb = game.getBreadcrumb();
            assertTrue(breadcrumb.size() >= 2);
            assertEquals("Elden Ring", breadcrumb.get(breadcrumb.size() - 2));
            assertEquals("Les commentaires", breadcrumb.getLast());
        });
        GameListPage games = game.goToGames();
        Allure.step("Vérifier que le catalogue est affiché", () -> assertTrue(games.isDisplayed()));
        var home = games.goToHome();
        Allure.step("Vérifier le retour à l’accueil", () -> assertTrue(home.isDisplayed()));
    }

    @Test
    @DisplayName("Parcourir les commentaires de Minecraft")
    @Story("Un joueur lit la page suivante des avis d’un jeu")
    @Description("Vérifie le nombre d’avis, la pagination et la fiche après navigation.")
    @Severity(SeverityLevel.MINOR)
    void testGameReviewsPagination() {
        signIn();
        GamePage game = new GamePage(driver).open("minecraft");
        Allure.step("Vérifier la première page des commentaires", () -> {
            assertEquals(6, game.getReviewCount());
            assertTrue(game.getPaginationText().matches("page 1 sur (?:[2-9]|[1-9]\\d+)"));
            assertTrue(game.hasNextReviewsPage());
        });
        game.nextReviewsPage();
        Allure.step("Vérifier la deuxième page sur la fiche Minecraft", () -> {
            assertTrue(game.getPaginationText().startsWith("page 2 sur "));
            assertEquals("Minecraft", game.getName());
        });
    }

    private HomePage signIn() {
        return new LoginPage(driver).open().loginAs("jacklynhyde", "123");
    }
}
