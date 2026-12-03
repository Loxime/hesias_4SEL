package fr.kevin.moment_jeux.selenium.tests;

import fr.kevin.moment_jeux.selenium.pages.LoginPage;
import fr.kevin.moment_jeux.selenium.pages.SearchBar;
import io.qameta.allure.Allure;
import io.qameta.allure.Description;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.ResourceLock;
import org.junit.jupiter.api.parallel.ResourceAccessMode;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Feature("Recherche")
// Shared catalogue counts and ordering must stay stable while tests read them.
@ResourceLock(value = "catalog", mode = ResourceAccessMode.READ)
public class SearchTest extends BaseTest {
    private SearchBar searchBar;

    @ParameterizedTest(name = "Recherche {0}")
    @ValueSource(strings = {"craft", "CRAFT", "CrAfT"})
    @Story("La recherche ignore la casse")
    void testSearchIsCaseInsensitive(String query) {
        var expected = searchBar.search("craft").getResultNames();
        searchBar.close();
        assertEquals(expected, searchBar.search(query).getResultNames());
    }

    @BeforeEach
    void openSearch() {
        searchBar = new LoginPage(driver).open().loginAs("admin", "123").getSearchBar();
    }

    @Test
    @DisplayName("Trouver Minecraft en recherchant « craft »")
    @Story("Un joueur retrouve un jeu par son nom")
    @Description("La recherche renvoie quatre jeux et présente Minecraft en premier.")
    @Severity(SeverityLevel.NORMAL)
    void testSearchCraft() {
        List<String> names = searchBar.search("craft").getResultNames();
        Allure.step("Vérifier les quatre résultats et Minecraft en tête", () -> {
            assertEquals(4, names.size());
            assertEquals("Minecraft", names.getFirst());
        });
    }

    @Test
    @DisplayName("Signaler une recherche sans résultat")
    @Story("Un joueur comprend qu’aucun jeu ne correspond")
    @Description("Une recherche infructueuse affiche le message « Aucun jeu trouvé ».")
    @Severity(SeverityLevel.NORMAL)
    void testSearchWithoutResult() {
        Allure.step("Vérifier le message d’absence de résultat", () -> {
            assertTrue(searchBar.search("zzz").isNoResultDisplayed());
        });
    }

    @Test
    @DisplayName("Rechercher les jeux par genre")
    @Story("Un joueur retrouve les jeux d’un genre")
    @Description("La recherche FPS renvoie quatre jeux du genre attendu et la recherche RPG est limitée à cinq résultats.")
    @Severity(SeverityLevel.NORMAL)
    void testSearchByGenre() {
        Allure.step("Vérifier les quatre résultats FPS et la limite de cinq jeux RPG", () -> {
            assertEquals(List.of("FPS", "FPS", "FPS", "FPS"), searchBar.search("fps").getResultGenres());
            assertEquals(5, searchBar.search("rpg").getResultNames().size());
        });
    }

    @Test
    @DisplayName("Attendre deux caractères avant d’afficher les résultats")
    @Story("Un joueur commence à saisir une recherche")
    @Description("Un seul caractère ne fait apparaître aucune liste de suggestions.")
    @Severity(SeverityLevel.MINOR)
    void testSearchTooShort() {
        searchBar.search("w");
        Allure.step("Vérifier qu’aucune suggestion ne s’affiche", () -> {
            assertEquals("w", searchBar.getInputValue());
            assertTrue(searchBar.remainsWithoutResults());
        });
    }

    @Test
    @DisplayName("Fermer les suggestions puis ouvrir la fiche de Zelda")
    @Story("Un joueur navigue depuis les résultats de recherche")
    @Description("Échap masque les résultats et vide le champ. Une nouvelle recherche permet d’ouvrir la fiche de Zelda.")
    @Severity(SeverityLevel.NORMAL)
    void testSearchEscapeAndClick() {
        Allure.step("Vérifier que la recherche propose des résultats", () -> {
            assertFalse(searchBar.search("pok").getResultNames().isEmpty());
        });
        searchBar.close();
        Allure.step("Vérifier que les suggestions sont fermées et le champ vidé", () -> {
            assertFalse(searchBar.isResultListDisplayed());
            assertEquals("", searchBar.getInputValue());
        });

        String game = "Zelda : Tears of the Kingdom";
        Allure.step("Vérifier la fiche de Zelda", () -> {
            assertEquals(game, searchBar.search("zelda").openResult(game).getName());
        });
    }

    @ParameterizedTest
    @CsvSource({"craft,4", "pok,2", "fps,4", "rpg,5", "zzz,0"})
    @DisplayName("Compter les suggestions pour cinq recherches")
    @Story("Un joueur retrouve les jeux correspondant à sa recherche")
    @Description("Compare le nombre de résultats aux cinq cas du TP.")
    @Severity(SeverityLevel.NORMAL)
    void testSearchResultsCount(String query, int expected) {
        int count = searchBar.search(query).getResultCount();
        Allure.step("Vérifier le nombre de résultats attendu", () -> assertEquals(expected, count));
    }
}
