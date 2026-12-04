package fr.kevin.moment_jeux.selenium.tests;

import fr.kevin.moment_jeux.selenium.report.AccessibilityReport;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AccessibilityReportTest {
    @Test
    void writesEscapedFindingsAndMarksIncompleteAudits(@TempDir Path directory) throws Exception {
        var finding = new AccessibilityReport.Finding("rule<1>", "Texte <script>alert(1)</script>", "serious", 2);
        var page = new AccessibilityReport.Page("Page <test>", 12, List.of(finding), List.of());

        AccessibilityReport.write(directory, List.of(page), 8);

        String html = Files.readString(directory.resolve("index.html"));
        assertTrue(html.contains("Audit incomplet"));
        assertTrue(html.contains("Page &lt;test&gt;"));
        assertTrue(html.contains("rule&lt;1&gt;"));
        assertTrue(html.contains("Texte &lt;script&gt;alert(1)&lt;/script&gt;"));
        assertTrue(html.contains("serious, 2 élément(s)"));
        assertFalse(html.contains("<script>"));
    }

    @Test
    void showsManualChecksEvenWithoutViolations(@TempDir Path directory) throws Exception {
        var manual = new AccessibilityReport.Finding("contrast", "Contrôler le contraste", null, 1);
        var page = new AccessibilityReport.Page("Accueil", 4, List.of(), List.of(manual));

        AccessibilityReport.write(directory, List.of(page), 1);

        String html = Files.readString(directory.resolve("index.html"));
        assertTrue(html.contains("Vérifications manuelles"));
        assertTrue(html.contains("non précisé, 1 élément(s)"));
        assertFalse(html.contains("Audit incomplet"));
    }
}
