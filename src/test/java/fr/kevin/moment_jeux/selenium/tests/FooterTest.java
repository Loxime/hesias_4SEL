package fr.kevin.moment_jeux.selenium.tests;

import fr.kevin.moment_jeux.selenium.pages.Footer;
import fr.kevin.moment_jeux.selenium.pages.LoginPage;
import io.qameta.allure.Allure;
import io.qameta.allure.Description;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

@Feature("Footer")
public class FooterTest extends BaseTest {
    @Test
    @DisplayName("Consulter les trois classements du pied de page")
    @Story("Un joueur découvre les classements du site")
    @Description("Le pied de page présente au moins un lien dans chacun des classements de jeux, d’avis et de genres.")
    @Severity(SeverityLevel.MINOR)
    void testScrollToFooter() {
        Footer footer = new LoginPage(driver).open().loginAs("admin", "123").getFooter().scrollTo();

        Allure.step("Vérifier que chacun des trois classements propose un lien", () -> {
            assertTrue(footer.getMostReviewedGamesCount() > 0);
            assertTrue(footer.getBestReviewsCount() > 0);
            assertTrue(footer.getTopGenresCount() > 0);
        });
    }
}
