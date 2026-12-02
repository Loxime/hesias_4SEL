package fr.kevin.moment_jeux.selenium.tests;

import fr.kevin.moment_jeux.selenium.pages.LoginPage;
import fr.kevin.moment_jeux.selenium.pages.SearchBar;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class SearchTest extends BaseTest {
    private SearchBar searchBar;

    @BeforeEach
    void openSearch() {
        searchBar = new LoginPage(driver).open().loginAs("admin", "123").getSearchBar();
    }

    @Test
    void testSearchCraft() {
        List<String> names = searchBar.search("craft").getResultNames();
        assertEquals(4, names.size());
        assertEquals("Minecraft", names.getFirst());
    }

    @Test
    void testSearchWithoutResult() {
        assertTrue(searchBar.search("zzz").isNoResultDisplayed());
    }

    @Test
    void testSearchByGenre() {
        assertEquals(List.of("FPS", "FPS", "FPS", "FPS"), searchBar.search("fps").getResultGenres());
        assertEquals(5, searchBar.search("rpg").getResultNames().size());
    }

    @Test
    void testSearchTooShort() {
        searchBar.search("w");
        assertFalse(searchBar.isResultListDisplayed());
    }

    @Test
    void testSearchEscapeAndClick() {
        assertFalse(searchBar.search("pok").getResultNames().isEmpty());
        searchBar.close();
        assertFalse(searchBar.isResultListDisplayed());
        assertEquals("", searchBar.getInputValue());

        String game = "Zelda : Tears of the Kingdom";
        assertEquals(game, searchBar.search("zelda").openResult(game).getName());
    }
}
