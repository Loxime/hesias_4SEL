package fr.kevin.moment_jeux.selenium.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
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

    public void open() {
        goTo("/jeu/nouveau");
    }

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

    public void selectPlatform(String platform) {
        select(PLATFORMS).selectByVisibleText(platform);
    }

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

    public void fillDetails(String name, LocalDate releaseDate, String description) {
        type(By.name("name"), name);
        setDate(By.name("publishedAt"), releaseDate);
        type(By.name("description"), description);
    }

    public void submit() {
        WebElement button = waitClickable(By.cssSelector("form#gameDto button[type='submit']"));
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].scrollIntoView({block: 'center', behavior: 'instant'});", button);
        button.click();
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
