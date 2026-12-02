package fr.kevin.moment_jeux.selenium.pages;

import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.Select;

import java.util.Objects;

public class ModerationPage extends AuthenticatedPage {
    private static final By REVIEW_CARDS = By.cssSelector(".main-review-card");

    public ModerationPage(WebDriver driver) {
        super(driver);
    }

    @Step("Afficher les avis en attente de modération")
    public void showPendingReviews() {
        Select filter = new Select(waitClickable(By.cssSelector("select.sortable-select")));
        String filterUrl = filter.getOptions().stream()
                .filter(option -> option.getText().equals("À modérer"))
                .findFirst().orElseThrow().getDomAttribute("data-filter-url");
        filter.selectByVisibleText("À modérer");
        waitForUrl(Objects.requireNonNull(filterUrl, "Missing pending reviews URL"));
    }

    public int reviewCount() {
        return driver.findElements(REVIEW_CARDS).size();
    }

    @Step("Demander le refus du premier avis")
    public void refuseFirstReview() {
        waitVisible(REVIEW_CARDS).findElement(By.cssSelector("a[title='Refuser']")).click();
    }

}
