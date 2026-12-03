package fr.kevin.moment_jeux.selenium.pages;

import io.qameta.allure.Param;
import io.qameta.allure.Step;
import io.qameta.allure.model.Parameter;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import java.util.List;

public class GamePage extends AuthenticatedPage {
    private static final By OPEN_REVIEW = By.cssSelector("button[title='Ajouter un commentaire']");
    private static final By REVIEW_CONTAINER = By.cssSelector("[data-hide-show-container='formReview']");
    private static final By REVIEW_FORM = By.id("reviewDto");

    public GamePage(WebDriver driver) {
        super(driver);
    }

    @Step("Ouvrir la fiche du jeu « {slug} »")
    public GamePage open(String slug) {
        goTo("/jeu/" + slug);
        return this;
    }

    @Step("Ouvrir le formulaire d’ajout d’un commentaire")
    public GamePage openReviewForm() {
        WebElement openButton = waitClickable(OPEN_REVIEW);
        scrollToCenter(openButton);
        openButton.click();
        waitVisible(REVIEW_CONTAINER);
        return this;
    }

    @Step("Envoyer le commentaire avec la note {rating} sur 20")
    public GamePage addReview(@Param(mode = Parameter.Mode.MASKED) String description, String rating) {
        protectStepParameters();
        type(By.cssSelector("#reviewDto #description"), description);
        type(By.cssSelector("#reviewDto #rating"), rating);
        WebElement form = waitVisible(REVIEW_FORM);
        WebElement submitButton = waitClickable(By.cssSelector("#reviewDto button[type='submit']"));
        scrollToCenter(submitButton);
        submitButton.click();
        wait.until(ExpectedConditions.stalenessOf(form));
        return this;
    }

    private static final By REVIEWS = By.cssSelector("#game-reviews .main-review-card");
    private static final By EXCERPT = By.cssSelector("p.review-description:not(.user-text)");
    private static final By FULL_TEXT = By.cssSelector("p.review-description.user-text");
    private static final By IMAGE = By.cssSelector(".container-img img");

    public String getName() {
        return getText(By.cssSelector("div.row h1"));
    }

    public String getPublisher() {
        return getText(By.xpath("//p[starts-with(normalize-space(), 'Editeur')]/a"));
    }

    public String getGenre() {
        return getText(By.xpath("//p[starts-with(normalize-space(), 'Genre')]/a"));
    }

    public String getReleaseDate() {
        return getText(By.xpath("//p[starts-with(normalize-space(), 'Sortie le')]"))
                .replace("Sortie le :", "").strip();
    }

    public List<String> getPlatforms() {
        return getTexts(By.cssSelector("ul.list-unstyled li a"));
    }

    public boolean isDisplayed() {
        return currentUrl().startsWith(BASE_URL + "/jeu/") && isVisible(By.cssSelector("div.row h1"));
    }

    public boolean opensAtReviews() {
        return currentUrl().endsWith("#game-reviews");
    }

    public boolean isReviewFormDisplayed() {
        return isVisible(REVIEW_FORM);
    }

    public boolean hasAddReviewButton() {
        return isPresent(OPEN_REVIEW);
    }

    public List<String> getReviewFormErrors() {
        return getTexts(By.cssSelector("#reviewDto .invalid-feedback"));
    }

    public int getReviewCount() {
        return driver.findElements(REVIEWS).size();
    }

    private WebElement firstReview() {
        return waitVisible(REVIEWS);
    }

    public String getFirstReviewExcerpt() {
        return firstReview().findElement(EXCERPT).getText();
    }

    public List<String> getReviewExcerpts() {
        return driver.findElements(REVIEWS).stream()
                .map(card -> card.findElement(EXCERPT).getText()).toList();
    }

    public boolean isFirstReviewFullTextDisplayed() {
        return firstReview().findElement(FULL_TEXT).isDisplayed();
    }

    @Step("Déplier le premier commentaire")
    public void expandFirstReview() {
        WebElement excerpt = firstReview().findElement(EXCERPT);
        scrollToCenter(excerpt);
        excerpt.click();
        wait.until(ExpectedConditions.visibilityOf(firstReview().findElement(FULL_TEXT)));
    }

    public String getFirstReviewFullText() {
        return firstReview().findElement(FULL_TEXT).getText();
    }

    public String getFirstReviewModeration() {
        return firstReview().findElement(By.tagName("figcaption")).getText();
    }

    @Step("Ouvrir le formulaire de téléversement du jeu")
    public UploadImagePage openUploadImage() {
        clickAndWaitReload(By.cssSelector("h1 a.link-green"));
        return new UploadImagePage(driver);
    }

    public boolean displaysUploadedImage(String slug) {
        WebElement image = waitVisible(IMAGE);
        return ("/resources/image/game/" + slug + ".jpg").equals(image.getDomAttribute("src"))
                && wait.until(browser -> Integer.parseInt(image.getDomProperty("naturalWidth")) > 0);
    }

    public String getPaginationText() {
        return getText(By.cssSelector("#game-reviews div.mt-auto.mb-2 > span"));
    }

    public boolean hasNextReviewsPage() {
        return isPresent(By.cssSelector("#game-reviews .pagination a.next"));
    }

    @Step("Afficher la page suivante des commentaires du jeu")
    public void nextReviewsPage() {
        clickAndWaitReload(By.cssSelector("#game-reviews .pagination a.next"));
    }
}
