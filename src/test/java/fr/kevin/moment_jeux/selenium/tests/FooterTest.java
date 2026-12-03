package fr.kevin.moment_jeux.selenium.tests;

import fr.kevin.moment_jeux.selenium.pages.Footer;
import fr.kevin.moment_jeux.selenium.pages.LoginPage;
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

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

@Feature("Footer")
// Shared catalogue counts and ordering must stay stable while tests read them.
@ResourceLock(value = "catalog", mode = ResourceAccessMode.READ)
// Review changes can also affect the displayed rankings.
@ResourceLock(value = "reviews", mode = ResourceAccessMode.READ)
public class FooterTest extends BaseTest {
    @Test
    @DisplayName("Consulter les trois classements du pied de page")
    @Story("Un joueur découvre les classements du site")
    @Description("Le pied de page présente au moins un lien dans chacun des classements de jeux, d’avis et de genres.")
    @Severity(SeverityLevel.MINOR)
    void testScrollToFooter() {
        Footer footer = new LoginPage(driver).open().loginAs("admin", "123").getFooter().scrollTo();

        Allure.step("Vérifier que chacun des trois classements propose un lien", () -> {
            assertTrue(footer.getMostReviewedGamesCount() > 0);
            assertTrue(footer.getBestReviewsCount() > 0);
            assertTrue(footer.getTopGenresCount() > 0);
        });
    }

    @Test
    @DisplayName("Ouvrir un jeu populaire dans un nouvel onglet")
    @Story("Un joueur ouvre une fiche depuis le classement des jeux commentés")
    @Description("Vérifie le nouvel onglet, la fiche du jeu et le retour à l’onglet initial.")
    @Severity(SeverityLevel.NORMAL)
    void testMostReviewedGameOpensInNewTab() {
        var home = new LoginPage(driver).open().loginAs("admin", "123");
        var footer = home.getFooter();
        String original = home.tabId();
        String name = footer.getMostReviewedGameName(0);
        var game = footer.openMostReviewedGame(0);
        Allure.step("Vérifier le nouvel onglet et la fiche du jeu sélectionné", () -> {
            assertNotEquals(original, game.tabId());
            assertTrue(game.isDisplayed());
            assertEquals(name, game.getPageTitle());
        });
        game.closeTab();
        Allure.step("Vérifier le retour à l’onglet d’origine", () -> assertEquals(original, home.tabId()));
    }

    @Test
    @DisplayName("Ouvrir le catalogue filtré par le genre populaire")
    @Story("Un joueur explore les jeux du premier genre représenté")
    @Description("Vérifie le genre du titre et celui de toutes les cartes du nouvel onglet.")
    @Severity(SeverityLevel.NORMAL)
    void testTopGenreLink() {
        var home = new LoginPage(driver).open().loginAs("admin", "123");
        var footer = home.getFooter();
        String original = home.tabId();
        String genre = footer.getTopGenreName(0);
        var games = footer.openTopGenre(0);
        Allure.step("Vérifier le titre et les genres des jeux affichés", () -> {
            assertNotEquals(original, games.tabId());
            assertTrue(games.getHeading().contains(genre));
            var genres = games.getGameGenres();
            assertFalse(genres.isEmpty());
            assertEquals(games.getGameNames().size(), genres.size());
            assertTrue(genres.stream().allMatch(genre::equals));
        });
        games.closeTab();
    }

    @Test
    @DisplayName("Accéder au commentaire depuis les avis les mieux notés")
    @Story("Un joueur rejoint les commentaires du jeu d’un avis bien noté")
    @Description("Vérifie le nouvel onglet, l’ancre des commentaires et le nom du jeu.")
    @Severity(SeverityLevel.NORMAL)
    void testBestReviewLink() {
        var home = new LoginPage(driver).open().loginAs("admin", "123");
        var footer = home.getFooter();
        String original = home.tabId();
        String name = footer.getBestReviewGameName(0);
        var game = footer.openBestReview(0);
        Allure.step("Vérifier le jeu et l’arrivée à ses commentaires", () -> {
            assertNotEquals(original, game.tabId());
            assertTrue(game.opensAtReviews());
            assertEquals(name, game.getName());
        });
        game.closeTab();
    }
}
