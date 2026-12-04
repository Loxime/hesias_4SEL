package fr.kevin.moment_jeux.selenium.tests;

import com.deque.html.axecore.selenium.AxeBuilder;
import fr.kevin.moment_jeux.selenium.report.AccessibilityReport;
import fr.kevin.moment_jeux.selenium.pages.GameListPage;
import fr.kevin.moment_jeux.selenium.pages.GamePage;
import fr.kevin.moment_jeux.selenium.pages.LoginPage;
import fr.kevin.moment_jeux.selenium.pages.RegisterPage;
import io.qameta.allure.Allure;
import io.qameta.allure.Feature;
import io.qameta.allure.model.Status;
import io.qameta.allure.model.StepResult;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.ResourceAccessMode;
import org.junit.jupiter.api.parallel.ResourceLock;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.nio.file.Path;
import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertTrue;

@Feature("Accessibilité")
@ResourceLock(value = "catalog", mode = ResourceAccessMode.READ)
@ResourceLock(value = "reviews", mode = ResourceAccessMode.READ)
class AccessibilityTest extends BaseTest {
    @Test
    @DisplayName("Auditer les parcours publics et le catalogue avec axe-core")
    void auditBrowsingJourney() throws IOException {
        List<String> violations = new ArrayList<>();
        List<AccessibilityReport.Page> pages = new ArrayList<>();
        try {
            new RegisterPage(driver).open();
            audit("Inscription", violations, pages);
            LoginPage login = new LoginPage(driver).open();
            audit("Connexion", violations, pages);
            login.loginExpectingError("jacklynhyde", "wrong-password");
            audit("Erreur de connexion", violations, pages);
            login.loginAs("jacklynhyde", "123");
            audit("Accueil", violations, pages);
            new GameListPage(driver).open();
            audit("Catalogue", violations, pages);
            new GameListPage(driver).openGenre("rpg");
            audit("Catalogue filtré", violations, pages);
            GamePage game = new GamePage(driver).open("pokemon--violet");
            audit("Fiche de jeu", violations, pages);
            game.openReviewForm();
            audit("Formulaire d’avis", violations, pages);
        } finally {
            AccessibilityReport.write(Path.of("target/axe-core-report"), pages, 8);
        }
        assertTrue(violations.isEmpty(), () -> "Violations axe-core : " + String.join(", ", violations));
    }

    private void audit(String page, List<String> violations, List<AccessibilityReport.Page> pages) {
        String stepId = UUID.randomUUID().toString();
        var lifecycle = Allure.getLifecycle();
        lifecycle.startStep(stepId, new StepResult().setName("Audit axe-core : " + page));
        try {
            var results = new AxeBuilder().analyze(driver);
            int failed = results.getViolations().size();
            int passed = results.getPasses().size();
            int incomplete = results.getIncomplete().size();
            pages.add(new AccessibilityReport.Page(page, passed,
                    results.getViolations().stream().map(AccessibilityReport.Finding::from).toList(),
                    results.getIncomplete().stream().map(AccessibilityReport.Finding::from).toList()));
            Allure.step("Règles réussies : " + passed);
            Allure.step("Violations : " + failed, failed == 0 ? Status.PASSED : Status.FAILED);
            for (var violation : results.getViolations()) {
                String summary = page + " : " + violation.getId() + " (" + violation.getImpact()
                        + ", " + violation.getNodes().size() + " éléments)";
                violations.add(summary);
                Allure.step(summary, Status.FAILED);
            }
            Allure.step("Règles nécessitant une vérification manuelle : " + incomplete);
            lifecycle.updateStep(stepId, step -> step
                    .setName("Audit axe-core : " + page + " — " + failed + " violation(s)")
                    .setStatus(failed == 0 ? Status.PASSED : Status.FAILED));
        } catch (RuntimeException | Error failure) {
            lifecycle.updateStep(stepId, step -> step.setStatus(Status.BROKEN));
            throw failure;
        } finally {
            lifecycle.stopStep(stepId);
        }
    }
}
