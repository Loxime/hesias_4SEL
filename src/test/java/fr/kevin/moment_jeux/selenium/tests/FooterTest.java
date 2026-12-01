package fr.kevin.moment_jeux.selenium.tests;

import fr.kevin.moment_jeux.selenium.pages.Footer;
import fr.kevin.moment_jeux.selenium.pages.LoginPage;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class FooterTest extends BaseTest {
    @Test
    void testScrollToFooter() {
        new LoginPage(driver).login("admin", "123");

        Footer footer = new Footer(driver);
        footer.scrollToTopGenres();
        assertEquals("Les genres les plus représentés", footer.topGenresTitle());

        List<Integer> linkCounts = footer.linkCounts();
        assertEquals(3, linkCounts.size());
        assertTrue(linkCounts.stream().allMatch(count -> count > 0),
                "Expected at least one link per footer list, but found: " + linkCounts);
    }
}
