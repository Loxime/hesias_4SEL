package fr.kevin.moment_jeux.selenium.pages;

import io.qameta.allure.Param;
import io.qameta.allure.Step;
import io.qameta.allure.model.Parameter;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

public class GamePage extends BasePage {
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

    public String getName() {
        return getPageTitle();
    }
}
