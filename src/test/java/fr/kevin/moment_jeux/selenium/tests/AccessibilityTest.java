package fr.kevin.moment_jeux.selenium.tests;

import com.deque.html.axecore.selenium.AxeBuilder;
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

import static org.junit.jupiter.api.Assertions.assertTrue;

@Feature("Accessibilité")
@ResourceLock(value = "catalog", mode = ResourceAccessMode.READ)
@ResourceLock(value = "reviews", mode = ResourceAccessMode.READ)
class AccessibilityTest extends BaseTest {
    @Test
    @DisplayName("Auditer les parcours publics et le catalogue avec axe-core")
    void auditBrowsingJourney() {
        List<String> violations = new ArrayList<>();
        new RegisterPage(driver).open();
        audit("Inscription", violations);
        LoginPage login = new LoginPage(driver).open();
        audit("Connexion", violations);
        login.loginExpectingError("jacklynhyde", "wrong-password");
        audit("Erreur de connexion", violations);
        login.loginAs("jacklynhyde", "123");
        audit("Accueil", violations);
        new GameListPage(driver).open();
        audit("Catalogue", violations);
        new GameListPage(driver).openGenre("rpg");
        audit("Catalogue filtré", violations);
        GamePage game = new GamePage(driver).open("pokemon--violet");
        audit("Fiche de jeu", violations);
        game.openReviewForm();
        audit("Formulaire d’avis", violations);
        assertTrue(violations.isEmpty(), () -> "Violations axe-core : " + String.join(", ", violations));
    }

    private void audit(String page, List<String> violations) {
        String stepId = UUID.randomUUID().toString();
        var lifecycle = Allure.getLifecycle();
        lifecycle.startStep(stepId, new StepResult().setName("Audit axe-core : " + page));
        try {
            var results = new AxeBuilder().analyze(driver);
            int failed = results.getViolations().size();
            int passed = results.getPasses().size();
            int incomplete = results.getIncomplete().size();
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
