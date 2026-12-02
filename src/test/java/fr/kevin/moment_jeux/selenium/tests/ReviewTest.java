package fr.kevin.moment_jeux.selenium.tests;

import fr.kevin.moment_jeux.selenium.data.TestData;
import fr.kevin.moment_jeux.selenium.pages.GamePage;
import fr.kevin.moment_jeux.selenium.pages.LoginPage;
import io.qameta.allure.Allure;
import io.qameta.allure.Description;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Feature("Commentaires")
public class ReviewTest extends BaseTest {
    @Test
    @DisplayName("Ajouter un commentaire sur Portal 2")
    @Story("Un joueur ajoute un commentaire sur un jeu")
    @Description("Vérifie l’enregistrement de l’avis et sa mise en attente de modération.")
    @Severity(SeverityLevel.CRITICAL)
    void testAddReview() {
        GamePage game = openReviewForm();
        game.addReview(newReviewDescription(), "15.5");
        Allure.step("Vérifier l’enregistrement et l’attente de modération",
                () -> assertEquals(SUCCESS, game.getFlashMessage()));
    }

    @Test
    @DisplayName("Observer la disparition de la confirmation")
    @Story("Un joueur lit la confirmation après avoir commenté")
    @Description("Vérifie que la confirmation s’affiche puis disparaît automatiquement.")
    @Severity(SeverityLevel.MINOR)
    void testFlashMessageDisappears() {
        GamePage game = openReviewForm();
        game.addReview(newReviewDescription(), "15.5");
        Allure.step("Vérifier que la confirmation est visible", () -> assertEquals(SUCCESS, game.getFlashMessage()));
        Allure.step("Attendre la disparition de la confirmation", () -> assertTrue(game.isFlashMessageGone()));
    }

    @Test
    @DisplayName("Refuser une note supérieure à vingt")
    @Story("Un joueur corrige une note hors limites")
    @Description("Vérifie que le formulaire reste ouvert et montre l’erreur de note maximale.")
    @Severity(SeverityLevel.NORMAL)
    void testAddReviewWithInvalidRating() {
        GamePage game = openReviewForm();
        game.addReview(newReviewDescription(), "25");
        Allure.step("Vérifier le formulaire et le message de validation", () -> {
            assertTrue(game.isReviewFormDisplayed());
            assertTrue(game.getReviewFormErrors().contains("La note doit être au maximum de 20"));
        });
    }

    @Test
    @DisplayName("Lire le texte complet d’un avis")
    @Story("Un joueur déplie un commentaire abrégé")
    @Description("Vérifie que le texte complet est initialement masqué et plus long après ouverture.")
    @Severity(SeverityLevel.MINOR)
    void testReadFullReview() {
        signIn();
        GamePage game = new GamePage(driver).open("minecraft");
        String excerpt = game.getFirstReviewExcerpt();
        Allure.step("Vérifier que seul l’extrait est visible", () -> {
            assertFalse(excerpt.isBlank());
            assertFalse(game.isFirstReviewFullTextDisplayed());
        });
        game.expandFirstReview();
        Allure.step("Vérifier que le texte complet est visible et plus long", () -> {
            assertTrue(game.isFirstReviewFullTextDisplayed());
            assertTrue(game.getFirstReviewFullText().length() > excerpt.length());
        });
    }

    private static final String SUCCESS =
            "Votre commentaire a bien été enregistré, il est actuellement en attente de modération !";

    private void signIn() {
        new LoginPage(driver).open().loginAs("jacklynhyde", "123");
    }

    private GamePage openReviewForm() {
        signIn();
        return new GamePage(driver).open("portal-2").openReviewForm();
    }

    private String newReviewDescription() {
        String description = "Avis de test " + UUID.randomUUID();
        cleanUpWith(() -> TestData.deleteReview(description));
        return description;
    }
}
