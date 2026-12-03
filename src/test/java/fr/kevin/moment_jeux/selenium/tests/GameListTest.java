package fr.kevin.moment_jeux.selenium.tests;

import fr.kevin.moment_jeux.selenium.pages.GameListPage;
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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Feature("Catalogue des jeux")
// Shared catalogue counts and ordering must stay stable while tests read them.
@ResourceLock(value = "catalog", mode = ResourceAccessMode.READ)
public class GameListTest extends BaseTest {
    @Test
    @Story("Un joueur retire le filtre de genre")
    void testRemoveGenreFilter() {
        GameListPage games = openCatalogue().openGenre("fps");
        assertEquals(4, games.getGameNames().size());
        assertTrue(games.getGameGenres().stream().allMatch("FPS"::equals));
        games.removeGenreFilter();
        assertEquals("page 1 sur 4", games.getPaginationText());
    }

    @Test
    @Story("Un joueur trie les jeux du plus ancien au plus récent")
    void testSortGamesByOldest() {
        GameListPage games = openCatalogue().sortByOldest();
        assertEquals("StarCraft II", games.getGameNames().getFirst());
        var dates = games.getReleaseDates();
        assertEquals(dates.stream().sorted().toList(), dates);
    }
    @Test
    @DisplayName("Afficher la première page")
    @Story("Un joueur découvre les jeux récents")
    @Description("Vérifie le nombre de jeux, la pagination et le premier jeu du catalogue.")
    @Severity(SeverityLevel.NORMAL)
    void testGamesFirstPage() {
        GameListPage games = openCatalogue();
        Allure.step("Vérifier la première page du catalogue", () -> {
            var names = games.getGameNames();
            assertEquals(6, names.size());
            assertEquals("page 1 sur 4", games.getPaginationText());
            assertEquals("Counter Strike 2", names.getFirst());
        });
    }

    @Test
    @DisplayName("Parcourir les pages du catalogue")
    @Story("Un joueur navigue jusqu’à la fin du catalogue")
    @Description("Vérifie les pages intermédiaire et finale et les liens de navigation.")
    @Severity(SeverityLevel.MINOR)
    void testGamesPagination() {
        GameListPage games = openCatalogue().nextPage();
        Allure.step("Vérifier la deuxième page", () -> assertEquals("page 2 sur 4", games.getPaginationText()));
        games.lastPage();
        Allure.step("Vérifier la dernière page du catalogue", () -> {
            assertEquals("page 4 sur 4", games.getPaginationText());
            assertEquals(3, games.getGameNames().size());
            assertFalse(games.hasNextPage());
            assertFalse(games.hasLastPage());
        });
    }

    @Test
    @DisplayName("Trier les jeux par nom")
    @Story("Un joueur parcourt les jeux par ordre alphabétique")
    @Description("Vérifie le tri par nom et le retour au classement initial.")
    @Severity(SeverityLevel.NORMAL)
    void testSortGamesByName() {
        GameListPage games = openCatalogue().sortByNameAsc();
        Allure.step("Vérifier les six jeux triés par nom", () -> {
            var names = games.getGameNames();
            assertEquals(6, names.size());
            assertEquals("Anno 1800", names.getFirst());
            assertEquals(names.stream().sorted(String.CASE_INSENSITIVE_ORDER).toList(), names);
        });
        games.resetFilters();
        Allure.step("Vérifier le retour au tri initial",
                () -> assertEquals("Counter Strike 2", games.getGameNames().getFirst()));
    }

    private GameListPage openCatalogue() {
        new LoginPage(driver).open().loginAs("jacklynhyde", "123");
        return new GameListPage(driver).open();
    }
}
