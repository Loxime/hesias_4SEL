package fr.kevin.moment_jeux.selenium.tests;

import fr.kevin.moment_jeux.selenium.pages.LoginPage;
import fr.kevin.moment_jeux.selenium.pages.GamePage;
import fr.kevin.moment_jeux.selenium.data.TestData;
import fr.kevin.moment_jeux.selenium.pages.NewGamePage;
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

import java.time.LocalDate;
import java.nio.file.Path;
import java.util.UUID;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Feature("Ajout d'un jeu")
public class NewGameTest extends BaseTest {
    private NewGamePage newGamePage;

    @BeforeEach
    void openNewGamePage() {
        new LoginPage(driver).open().loginAs("admin", "123");
        newGamePage = new NewGamePage(driver);
        newGamePage.open();
    }

    // Prevent catalogue changes during tests that depend on its contents.
    @ResourceLock(value = "catalog", mode = ResourceAccessMode.READ_WRITE)
    @Test
    @DisplayName("Choisir le genre, la classification et l’éditeur")
    @Story("Un administrateur renseigne la fiche d’un jeu")
    @Description("Les listes conservent le genre RPG, la classification PEGI 16 et l’éditeur Nintendo.")
    @Severity(SeverityLevel.NORMAL)
    void testSelectGameFields() {
        newGamePage.selectFields("RPG", "PEGI 16", "Nintendo");

        Allure.step("Vérifier les trois valeurs sélectionnées", () -> {
            assertEquals("RPG", newGamePage.selectedGenre());
            assertEquals("PEGI 16", newGamePage.selectedClassification());
            assertEquals("Nintendo", newGamePage.selectedPublisher());
        });
    }

    // Prevent catalogue changes during tests that depend on its contents.
    @ResourceLock(value = "catalog", mode = ResourceAccessMode.READ_WRITE)
    @Test
    @DisplayName("Ajouter et retirer des plateformes")
    @Story("Un administrateur précise où le jeu est disponible")
    @Description("Retirer la PS5 laisse deux plateformes sélectionnées et le récapitulatif indique PC et Switch.")
    @Severity(SeverityLevel.NORMAL)
    void testSelectPlatforms() {
        newGamePage.selectPlatform("PC");
        newGamePage.selectPlatform("PS5");
        newGamePage.selectPlatform("Switch");
        Allure.step("Vérifier que trois plateformes sont sélectionnées", () -> {
            assertEquals(3, newGamePage.selectedPlatformCount());
        });

        newGamePage.deselectPlatform("PS5");
        Allure.step("Vérifier les deux plateformes restantes et leur récapitulatif", () -> {
            assertEquals(2, newGamePage.selectedPlatformCount());
            assertEquals(List.of("PC", "Switch"), newGamePage.displayedPlatforms());
        });
    }

    // Prevent catalogue changes during tests that depend on its contents.
    @ResourceLock(value = "catalog", mode = ResourceAccessMode.READ_WRITE)
    @Test
    @DisplayName("Refuser une fiche sans plateforme")
    @Story("Un administrateur corrige une fiche incomplète")
    @Description("Un jeu renseigné sans plateforme ne peut pas être enregistré et le formulaire indique le champ à corriger.")
    @Severity(SeverityLevel.NORMAL)
    void testCreateGameWithoutPlatform() {
        newGamePage.fillDetails("Test Game", LocalDate.of(2024, 1, 15),
                "A game used to check platform validation.");
        newGamePage.submit();

        Allure.step("Vérifier le message sur la plateforme obligatoire", () -> {
            assertEquals("Choisissez au moins une plateforme", newGamePage.platformError());
        });
    }

    // Prevent catalogue changes during tests that depend on its contents.
    @ResourceLock(value = "catalog", mode = ResourceAccessMode.READ_WRITE)
    @Test
    @DisplayName("Créer un jeu complet")
    @Story("Un modérateur ajoute un jeu au catalogue")
    @Description("Vérifie le succès et les caractéristiques enregistrées sur la fiche du jeu.")
    @Severity(SeverityLevel.CRITICAL)
    void testCreateGame() throws Exception {
        String slug = newGameSlug();
        GamePage game = createGame(slug);
        Allure.step("Vérifier le succès et les données de la fiche du jeu", () -> {
            assertTrue(game.isDisplayed());
            assertEquals("Jeu créé avec succès !", game.getFlashMessage());
            assertEquals(slug, game.getName());
            assertEquals("Nintendo", game.getPublisher());
            assertEquals("RPG", game.getGenre());
            assertEquals("15/01/2024", game.getReleaseDate());
            assertEquals(List.of("PC", "Switch"), game.getPlatforms().stream().sorted().toList());
        });
    }

    // Prevent catalogue changes during tests that depend on its contents.
    @ResourceLock(value = "catalog", mode = ResourceAccessMode.READ_WRITE)
    @Test
    @DisplayName("Rechercher un jeu nouvellement créé")
    @Story("Un modérateur retrouve sa nouvelle fiche depuis la recherche")
    @Description("Vérifie que le jeu créé apparaît parmi les suggestions et que le lien ouvre sa fiche.")
    @Severity(SeverityLevel.CRITICAL)
    void testCreatedGameIsSearchable() throws Exception {
        String slug = newGameSlug();
        GamePage game = createGame(slug);
        var search = game.getSearchBar().search(slug);
        Allure.step("Vérifier que le jeu créé apparaît dans les résultats",
                () -> assertTrue(search.getResultNames().contains(slug)));
        GamePage found = search.openResult(slug);
        Allure.step("Vérifier que le résultat ouvre la fiche du jeu", () -> {
            assertTrue(found.isDisplayed());
            assertEquals(slug, found.getName());
        });
    }

    // Prevent catalogue changes during tests that depend on its contents.
    @ResourceLock(value = "catalog", mode = ResourceAccessMode.READ_WRITE)
    @Test
    @DisplayName("Téléverser la couverture d’un jeu")
    @Story("Un modérateur illustre la fiche du jeu qu’il vient de créer")
    @Description("Vérifie la confirmation et le chargement effectif de la nouvelle couverture.")
    @Severity(SeverityLevel.CRITICAL)
    void testUploadGameImage() throws Exception {
        String slug = newGameSlug();
        GamePage game = createGame(slug);
        GamePage updated = game.openUploadImage().uploadImage(Path.of("src/test/resources/images/cover.jpg"));
        Allure.step("Vérifier la confirmation et l’image téléversée", () -> {
            assertEquals("Image téléversée avec succès !", updated.getFlashMessage());
            assertEquals(slug, updated.getName());
            assertTrue(updated.displaysUploadedImage(slug));
        });
    }

    private String newGameSlug() throws Exception {
        String slug = "jeu-test-" + UUID.randomUUID();
        TestData.requireUnusedGame(slug);
        cleanUpWith(() -> TestData.deleteGame(slug));
        return slug;
    }

    private GamePage createGame(String slug) {
        newGamePage.fillDetails(slug, LocalDate.of(2024, 1, 15), "Description du jeu de test.");
        newGamePage.selectFields("RPG", "PEGI 16", "Nintendo");
        newGamePage.selectBusinessModel("Pay-to-Play");
        newGamePage.selectPlatform("PC");
        newGamePage.selectPlatform("Switch");
        return newGamePage.submit();
    }
}
