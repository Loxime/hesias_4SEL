package fr.kevin.moment_jeux.selenium.tests;

import fr.kevin.moment_jeux.selenium.pages.LoginPage;
import fr.kevin.moment_jeux.selenium.pages.GamePage;
import fr.kevin.moment_jeux.selenium.pages.HomePage;
import fr.kevin.moment_jeux.selenium.pages.NewGamePage;
import fr.kevin.moment_jeux.selenium.data.TestData;
import fr.kevin.moment_jeux.selenium.pages.ModerationPage;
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

@Feature("Modération")
public class ModerationTest extends BaseTest {
    @Test
    @DisplayName("Annuler la suppression d’un avis en attente")
    @Story("Un modérateur conserve un avis après avoir annulé le refus")
    @Description("L’interface demande confirmation avant la suppression. Annuler laisse le nombre d’avis en attente inchangé.")
    @Severity(SeverityLevel.NORMAL)
    void testCancelReviewDeletion() {
        new LoginPage(driver).open().loginAs("admin", "123");

        ModerationPage moderationPage = new ModerationPage(driver);
        moderationPage.showPendingReviews();
        int reviewCount = moderationPage.reviewCount();

        moderationPage.refuseFirstReview();
        Allure.step("Vérifier la demande de confirmation", () -> {
            assertEquals("Supprimer définitivement ce commentaire ?", moderationPage.getAlertText());
        });
        moderationPage.dismissAlert();

        Allure.step("Vérifier que le nombre d’avis est inchangé", () -> {
            assertEquals(reviewCount, moderationPage.reviewCount());
        });
    }

    @Test
    @DisplayName("Accepter le premier commentaire en attente")
    @Story("Un modérateur publie un commentaire en attente")
    @Description("Vérifie le message affiché lors de l’acceptation du premier avis.")
    @Severity(SeverityLevel.CRITICAL)
    void testAcceptReview() throws Exception {
        ModerationPage moderation = openAsModerator();
        moderation.showPendingReviews();
        var originalState = TestData.moderationState(moderation.firstReviewId());
        cleanUpWith(originalState::restore);

        moderation.acceptFirstReview();
        Allure.step("Vérifier la confirmation de modération",
                () -> assertEquals("Le commentaire a bien été modéré !", moderation.getFlashMessage()));
    }

    @Test
    @DisplayName("Vérifier qu’un joueur ne peut pas modérer")
    @Story("Un joueur ne dispose que des actions autorisées à son rôle")
    @Description("Vérifie l’absence des contrôles de modération et le refus d’accès à l’ajout de jeu.")
    @Severity(SeverityLevel.CRITICAL)
    void testGamerCannotModerate() {
        new LoginPage(driver).open().loginAs("jacklynhyde", "123");
        ModerationPage moderation = new ModerationPage(driver);
        Allure.step("Vérifier l’absence du filtre de modération et de l’export", () -> {
            assertFalse(moderation.isModerationFilterPresent());
            assertFalse(moderation.isExportLinkPresent());
        });
        NewGamePage newGame = new NewGamePage(driver);
        newGame.open();
        Allure.step("Vérifier le refus d’accès à l’ajout de jeu", () -> assertTrue(newGame.isAccessDenied()));
    }

    @Test
    @DisplayName("Suivre un commentaire jusqu’à sa publication")
    @Story("Un joueur retrouve son commentaire après l’approbation du modérateur")
    @Description("Vérifie où apparaît un avis en attente, puis son affichage sur la fiche après acceptation.")
    @Severity(SeverityLevel.CRITICAL)
    void testReviewIsModerated() {
        String description = "Avis de modération " + UUID.randomUUID();
        cleanUpWith(() -> TestData.deleteReview(description));
        new LoginPage(driver).open().loginAs("jacklynhyde", "123");
        GamePage portal = new GamePage(driver).open("portal-2");
        portal.openReviewForm().addReview(description, "15.5");

        HomePage home = new HomePage(driver).open();
        ModerationPage gamerReviews = new ModerationPage(driver);
        Allure.step("Vérifier que l’auteur voit son avis en attente en premier à l’accueil", () -> {
            assertEquals(description, gamerReviews.getFirstReviewExcerpt());
            assertTrue(gamerReviews.getFirstReviewModeration().contains("En attente de moderation"));
        });
        portal.open("portal-2");
        Allure.step("Vérifier que la fiche ne publie pas l’avis en attente",
                () -> assertFalse(portal.getReviewExcerpts().contains(description)));

        home.logout();
        ModerationPage moderation = openAsModerator();
        Allure.step("Vérifier que le modérateur voit le même avis en premier",
                () -> assertEquals(description, moderation.getFirstReviewExcerpt()));
        moderation.acceptFirstReview();

        portal.open("portal-2");
        Allure.step("Vérifier que la fiche montre d’abord l’avis modéré par admin", () -> {
            assertEquals(description, portal.getFirstReviewExcerpt());
            assertTrue(portal.getFirstReviewModeration().contains("Modéré par admin"));
        });
    }

    @Test
    @DisplayName("Filtrer les commentaires par état de modération")
    @Story("Un modérateur sépare les avis traités et les avis en attente")
    @Description("Vérifie l’état de chaque avis affiché dans les deux filtres.")
    @Severity(SeverityLevel.NORMAL)
    void testFilterModeratedReviews() {
        ModerationPage moderation = openAsModerator();
        moderation.showModeratedReviews();
        Allure.step("Vérifier que tous les avis affichés sont modérés", () -> {
            var states = moderation.getReviewModerations();
            assertFalse(states.isEmpty());
            assertEquals(moderation.reviewCount(), states.size());
            assertTrue(states.stream().allMatch(state -> state.contains("Modéré par")));
        });
        moderation.showPendingReviews();
        Allure.step("Vérifier qu’aucun avis affiché n’a été modéré", () -> {
            var states = moderation.getReviewModerations();
            assertFalse(states.isEmpty());
            assertEquals(moderation.reviewCount(), states.size());
            assertTrue(states.stream().noneMatch(state -> state.contains("Modéré par")));
        });
    }

    private ModerationPage openAsModerator() {
        new LoginPage(driver).open().loginAs("admin", "123");
        return new ModerationPage(driver);
    }
}
