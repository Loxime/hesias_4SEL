package fr.kevin.moment_jeux.selenium.tests;

import fr.kevin.moment_jeux.selenium.pages.Footer;
import fr.kevin.moment_jeux.selenium.pages.LoginPage;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

public class FooterTest extends BaseTest {
    @Test
    void testScrollToFooter() {
        Footer footer = new LoginPage(driver).open().loginAs("admin", "123").getFooter().scrollTo();

        assertTrue(footer.getMostReviewedGamesCount() > 0);
        assertTrue(footer.getBestReviewsCount() > 0);
        assertTrue(footer.getTopGenresCount() > 0);
    }
}
