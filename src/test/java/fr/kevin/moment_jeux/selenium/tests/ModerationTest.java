package fr.kevin.moment_jeux.selenium.tests;

import fr.kevin.moment_jeux.selenium.pages.LoginPage;
import fr.kevin.moment_jeux.selenium.pages.ModerationPage;
import io.qameta.allure.Allure;
import io.qameta.allure.Description;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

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
}
