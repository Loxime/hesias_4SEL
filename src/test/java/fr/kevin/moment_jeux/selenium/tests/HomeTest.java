package fr.kevin.moment_jeux.selenium.tests;

import fr.kevin.moment_jeux.selenium.pages.HomePage;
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

import java.util.Comparator;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Feature("Page d'accueil")
// Review ordering must remain stable while it is inspected.
@ResourceLock(value = "reviews", mode = ResourceAccessMode.READ)
public class HomeTest extends BaseTest {
    @Test
    @DisplayName("Trier les avis par note dans les deux sens")
    @Story("Un modérateur classe les commentaires par note")
    @Description("Vérifie l’ordre décroissant puis croissant des notes affichées.")
    @Severity(SeverityLevel.NORMAL)
    void testSortReviewsByRating() {
        HomePage home = new LoginPage(driver).open().loginAs("admin", "123");
        home.sortByRatingDesc();
        Allure.step("Vérifier l’ordre décroissant des notes", () -> {
            var ratings = home.getReviewRatings();
            assertTrue(ratings.size() > 1);
            assertEquals(ratings.stream().sorted(Comparator.reverseOrder()).toList(), ratings);
        });
        home.sortByRatingAsc();
        Allure.step("Vérifier l’ordre croissant des notes", () -> {
            var ratings = home.getReviewRatings();
            assertTrue(ratings.size() > 1);
            assertEquals(ratings.stream().sorted().toList(), ratings);
        });
    }

}
