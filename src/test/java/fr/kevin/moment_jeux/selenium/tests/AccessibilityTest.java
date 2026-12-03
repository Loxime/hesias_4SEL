package fr.kevin.moment_jeux.selenium.tests;

import com.deque.html.axecore.selenium.AxeBuilder;
import fr.kevin.moment_jeux.selenium.pages.GameListPage;
import fr.kevin.moment_jeux.selenium.pages.LoginPage;
import io.qameta.allure.Allure;
import io.qameta.allure.Feature;
import io.qameta.allure.model.Status;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.ResourceAccessMode;
import org.junit.jupiter.api.parallel.ResourceLock;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;

@Feature("Accessibilité")
@ResourceLock(value = "catalog", mode = ResourceAccessMode.READ)
@ResourceLock(value = "reviews", mode = ResourceAccessMode.READ)
class AccessibilityTest extends BaseTest {
    @Test
    @DisplayName("Auditer la connexion, l’accueil et le catalogue avec axe-core")
    void auditBrowsingJourney() {
        List<String> violations = new ArrayList<>();
        LoginPage login = new LoginPage(driver).open();
        audit("Connexion", violations);
        login.loginAs("jacklynhyde", "123");
        audit("Accueil", violations);
        new GameListPage(driver).open();
        audit("Catalogue", violations);
        assertTrue(violations.isEmpty(), () -> "Violations axe-core : " + String.join(", ", violations));
    }

    private void audit(String page, List<String> violations) {
        Allure.step("Audit axe-core : " + page, () -> {
            var results = new AxeBuilder().analyze(driver);
            for (var violation : results.getViolations()) {
                String summary = page + " : " + violation.getId() + " (" + violation.getImpact()
                        + ", " + violation.getNodes().size() + " éléments)";
                violations.add(summary);
                Allure.step(summary, Status.FAILED);
            }
            Allure.step("Règles à vérifier manuellement : " + results.getIncomplete().size());
        });
    }
}
