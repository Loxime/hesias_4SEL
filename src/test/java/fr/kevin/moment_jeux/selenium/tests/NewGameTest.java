package fr.kevin.moment_jeux.selenium.tests;

import fr.kevin.moment_jeux.selenium.pages.HomePage;
import fr.kevin.moment_jeux.selenium.pages.LoginPage;
import fr.kevin.moment_jeux.selenium.pages.NewGamePage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class NewGameTest extends BaseTest {
    private NewGamePage newGamePage;

    @BeforeEach
    void openNewGamePage() {
        new LoginPage(driver).login("admin", "123");
        new HomePage(driver).awaitOpen();
        newGamePage = new NewGamePage(driver);
        newGamePage.open();
    }

    @Test
    void testSelectGameFields() {
        newGamePage.selectFields("RPG", "PEGI 16", "Nintendo");

        assertEquals("RPG", newGamePage.selectedGenre());
        assertEquals("PEGI 16", newGamePage.selectedClassification());
        assertEquals("Nintendo", newGamePage.selectedPublisher());
    }

    @Test
    void testSelectPlatforms() {
        newGamePage.selectPlatform("PC");
        newGamePage.selectPlatform("PS5");
        newGamePage.selectPlatform("Switch");
        assertEquals(3, newGamePage.selectedPlatformCount());

        newGamePage.deselectPlatform("PS5");
        assertEquals(2, newGamePage.selectedPlatformCount());
        assertEquals(List.of("PC", "Switch"), newGamePage.displayedPlatforms());
    }

    @Test
    void testCreateGameWithoutPlatform() {
        newGamePage.fillDetails("Test Game", LocalDate.of(2024, 1, 15),
                "A game used to check platform validation.");
        newGamePage.submit();

        assertEquals("Choisissez au moins une plateforme", newGamePage.platformError());
    }
}
