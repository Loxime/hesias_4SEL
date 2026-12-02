package fr.kevin.moment_jeux.selenium.tests;

import fr.kevin.moment_jeux.selenium.pages.LoginPage;
import fr.kevin.moment_jeux.selenium.pages.ModerationPage;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class ModerationTest extends BaseTest {
    @Test
    void testCancelReviewDeletion() {
        new LoginPage(driver).open().loginAs("admin", "123");

        ModerationPage moderationPage = new ModerationPage(driver);
        moderationPage.showPendingReviews();
        int reviewCount = moderationPage.reviewCount();

        moderationPage.refuseFirstReview();
        assertEquals("Supprimer définitivement ce commentaire ?", moderationPage.getAlertText());
        moderationPage.dismissAlert();

        assertEquals(reviewCount, moderationPage.reviewCount());
    }
}
