package fr.kevin.moment_jeux.selenium.pages;

import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

public class NewGamePage extends AuthenticatedPage {
    private static final By GENRE = By.name("genre");
    private static final By CLASSIFICATION = By.name("classification");
    private static final By PUBLISHER = By.name("publisher");
    private static final By PLATFORMS = By.name("platforms");

    public NewGamePage(WebDriver driver) {
        super(driver);
    }

    @Step("Ouvrir le formulaire d’ajout de jeu")
    public void open() {
        goTo("/jeu/nouveau");
    }

    @Step("Choisir le genre « {genre} », la classification « {classification} » et l’éditeur « {publisher} »")
    public void selectFields(String genre, String classification, String publisher) {
        select(GENRE).selectByVisibleText(genre);
        select(CLASSIFICATION).selectByVisibleText(classification);
        select(PUBLISHER).selectByVisibleText(publisher);
    }

    public String selectedGenre() {
        return selectedText(GENRE);
    }

    public String selectedClassification() {
        return selectedText(CLASSIFICATION);
    }

    public String selectedPublisher() {
        return selectedText(PUBLISHER);
    }

    @Step("Ajouter la plateforme « {platform} »")
    public void selectPlatform(String platform) {
        select(PLATFORMS).selectByVisibleText(platform);
    }

    @Step("Retirer la plateforme « {platform} »")
    public void deselectPlatform(String platform) {
        select(PLATFORMS).deselectByVisibleText(platform);
    }

    public int selectedPlatformCount() {
        return select(PLATFORMS).getAllSelectedOptions().size();
    }

    public List<String> displayedPlatforms() {
        String value = waitVisible(By.cssSelector("[data-multiple-select-input='platforms']"))
                .getDomProperty("value");
        assert value != null;
        return Arrays.stream(value.split("\\|"))
                .map(String::strip)
                .filter(platform -> !platform.isEmpty())
                .sorted()
                .toList();
    }

    @Step("Renseigner le nom, la date de sortie et la description du jeu")
    public void fillDetails(String name, LocalDate releaseDate, String description) {
        type(By.name("name"), name);
        setDate(By.name("publishedAt"), releaseDate);
        type(By.name("description"), description);
    }

    @Step("Envoyer le formulaire d’ajout de jeu")
    public GamePage submit() {
        WebElement button = waitClickable(By.cssSelector("form#gameDto button[type='submit']"));
        scrollToCenter(button);
        button.click();
        wait.until(ExpectedConditions.stalenessOf(button));
        return new GamePage(driver);
    }

    @Step("Choisir le modèle économique « {model} »")
    public void selectBusinessModel(String model) {
        select(By.name("businessModel")).selectByVisibleText(model);
    }

    public boolean isAccessDenied() {
        return getText(By.tagName("body")).contains("403");
    }

    public String platformError() {
        return waitVisible(By.id("platforms.errors")).getText();
    }

    private Select select(By locator) {
        return new Select(waitVisible(locator));
    }

    private String selectedText(By locator) {
        return select(locator).getFirstSelectedOption().getText();
    }
}
