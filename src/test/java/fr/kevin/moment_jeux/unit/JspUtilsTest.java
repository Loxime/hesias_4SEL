package fr.kevin.moment_jeux.unit;

import fr.kevin.moment_jeux.utils.JspUtils;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class JspUtilsTest {
    private final JspUtils utils = new JspUtils();

    @Test
    void excerptsRemoveMarkupAndPreserveCompleteWords() {
        assertEquals("", utils.excerpt(null, 10));
        assertEquals("Bonjour monde", utils.excerpt("<b>Bonjour</b><br> monde", 20));
        assertEquals("Bonjour...", utils.excerpt("Bonjour monde", 9));
        assertEquals("Bon...", utils.excerpt("Bonjour", 3));
        assertEquals("abc", utils.excerpt("abc", 3));
    }

    @Test
    void ratingClassesIncludeEachBoundary() {
        assertEquals("rating-5", utils.getCssClas(5));
        assertEquals("rating-10", utils.getCssClas(5.1f));
        assertEquals("rating-10", utils.getCssClas(10));
        assertEquals("rating-15", utils.getCssClas(10.1f));
        assertEquals("rating-15", utils.getCssClas(15));
        assertEquals("rating-19", utils.getCssClas(15.1f));
        assertEquals("rating-19", utils.getCssClas(19.9f));
        assertEquals("rating-20", utils.getCssClas(20));
    }

    @Test
    void filterUrlsPreserveOtherFiltersAndResetPagination() {
        assertEquals("http://localhost/jeu?genre=rpg&classification=pegi-18",
                utils.generateFilterUrl("http://localhost/jeu", "genre=rpg&page=3", "classification", "pegi-18"));
        assertEquals("http://localhost/jeu?genre=rpg",
                utils.generateFilterUrl("http://localhost/jeu", "genre=rpg&page=3&classification=pegi-18", "classification", ""));
        assertEquals("http://localhost/jeu?genre=fps",
                utils.generateFilterUrl("http://localhost/jeu", null, "genre", "fps"));
    }

    @Test
    void ratingFormattingRemovesOnlyWholeNumberSuffix() {
        assertEquals("10", utils.getStringRating(10));
        assertEquals("10.5", utils.getStringRating(10.5f));
    }
}
