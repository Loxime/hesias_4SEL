package fr.kevin.moment_jeux.selenium.pages;

import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.net.URI;
import java.util.List;
import org.openqa.selenium.support.ui.Select;

import java.util.Objects;

public class ModerationPage extends AuthenticatedPage {
    private static final By REVIEW_CARDS = By.cssSelector(".main-review-card");
    private static final By FILTER = By.cssSelector("select.sortable-select");
    private static final By ACCEPT = By.cssSelector("a[title='Accepter']");

    public ModerationPage(WebDriver driver) {
        super(driver);
    }

    @Step("Afficher les avis en attente de modération")
    public void showPendingReviews() {
        filterReviews("À modérer");
    }

    @Step("Afficher les avis modérés")
    public void showModeratedReviews() {
        filterReviews("Modérés");
    }

    private void filterReviews(String optionText) {
        Select filter = new Select(waitClickable(FILTER));
        String filterUrl = filter.getOptions().stream()
                .filter(option -> option.getText().equals(optionText))
                .findFirst().orElseThrow().getDomAttribute("data-filter-url");
        filter.selectByVisibleText(optionText);
        waitForUrl(Objects.requireNonNull(filterUrl, "Missing pending reviews URL"));
    }

    public int reviewCount() {
        return driver.findElements(REVIEW_CARDS).size();
    }

    @Step("Demander le refus du premier avis")
    public void refuseFirstReview() {
        waitVisible(REVIEW_CARDS).findElement(By.cssSelector("a[title='Refuser']")).click();
    }

    public boolean isModerationFilterPresent() {
        return isPresent(FILTER);
    }

    public boolean isExportLinkPresent() {
        return isPresent(By.partialLinkText("Télécharger export Excel"));
    }

    public List<String> getReviewModerations() {
        return getTexts(By.cssSelector(".main-review-card figcaption"));
    }

    public String getFirstReviewExcerpt() {
        return firstReview().findElement(By.cssSelector("p.review-description:not(.user-text)")).getText();
    }

    public String getFirstReviewModeration() {
        return firstReview().findElement(By.tagName("figcaption")).getText();
    }

    public long firstReviewId() {
        String href = firstReview().findElement(ACCEPT).getDomProperty("href");
        String[] parts = URI.create(href).getPath().split("/");
        return Long.parseLong(parts[parts.length - 2]);
    }

    @Step("Accepter le premier avis affiché")
    public void acceptFirstReview() {
        WebElement button = firstReview().findElement(ACCEPT);
        scrollToCenter(button);
        button.click();
        wait.until(ExpectedConditions.stalenessOf(button));
    }

    private WebElement firstReview() {
        return waitVisible(REVIEW_CARDS);
    }

    private WebElement reviewByDescription(String description) {
        while (true) {
            var matches = driver.findElements(REVIEW_CARDS).stream()
                    .filter(card -> card.findElement(By.cssSelector("p.review-description.user-text"))
                            .getDomProperty("textContent").strip().equals(description)).toList();
            if (!matches.isEmpty()) return matches.getFirst();
            By next = By.cssSelector(".pagination a.next");
            if (!isPresent(next)) throw new IllegalStateException("Review not found: " + description);
            clickAndWaitReload(next);
        }
    }

    public String moderationFor(String description) {
        return reviewByDescription(description).findElement(By.tagName("figcaption")).getText();
    }

    public void acceptReview(String description) {
        WebElement button = reviewByDescription(description).findElement(ACCEPT);
        scrollToCenter(button);
        button.click();
        wait.until(ExpectedConditions.stalenessOf(button));
    }

    public void refuseReview(String description) {
        WebElement button = reviewByDescription(description).findElement(By.cssSelector("a[title='Refuser']"));
        scrollToCenter(button);
        button.click();
    }

    public boolean containsReview(String description) {
        try {
            reviewByDescription(description);
            return true;
        } catch (IllegalStateException absent) {
            return false;
        }
    }

    public String expandReview(String description) {
        WebElement card = reviewByDescription(description);
        WebElement excerpt = card.findElement(By.cssSelector("p.review-description:not(.user-text)"));
        scrollToCenter(excerpt);
        excerpt.click();
        return wait.until(ExpectedConditions.visibilityOf(card.findElement(
                By.cssSelector("p.review-description.user-text")))).getText();
    }
}
