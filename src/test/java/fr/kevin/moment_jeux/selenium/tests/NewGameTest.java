package fr.kevin.moment_jeux.selenium.tests;

import fr.kevin.moment_jeux.selenium.pages.LoginPage;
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

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

@Feature("Ajout d'un jeu")
public class NewGameTest extends BaseTest {
    private NewGamePage newGamePage;

    @BeforeEach
    void openNewGamePage() {
        new LoginPage(driver).open().loginAs("admin", "123");
        newGamePage = new NewGamePage(driver);
        newGamePage.open();
    }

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
}
