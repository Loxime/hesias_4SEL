package fr.kevin.moment_jeux.selenium.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.List;

public class SearchBar extends BasePage {
    private static final By INPUT = By.cssSelector("[data-search-bar-games]");
    private static final By RESULTS = By.cssSelector(".search-results");
    private static final By NAMES = By.cssSelector(".search-result-name");
    private static final By GENRES = By.cssSelector(".search-result-genre");
    private static final By EMPTY_RESULT = By.cssSelector(".search-no-result");

    public SearchBar(WebDriver driver) {
        super(driver);
    }

    public SearchBar search(String text) {
        WebElement input = waitVisible(INPUT);
        input.sendKeys(Keys.ESCAPE);
        input.sendKeys(text);
        return this;
    }

    public List<String> getResultNames() {
        return resultTexts(NAMES);
    }

    public List<String> getResultGenres() {
        return resultTexts(GENRES);
    }

    public boolean isNoResultDisplayed() {
        return "Aucun jeu trouvé".equals(getText(EMPTY_RESULT));
    }

    public boolean isResultListDisplayed() {
        return isVisible(RESULTS);
    }

    public SearchBar close() {
        waitVisible(INPUT).sendKeys(Keys.ESCAPE);
        return this;
    }

    public String getInputValue() {
        return waitVisible(INPUT).getDomProperty("value");
    }

    public GamePage openResult(String name) {
        waitVisible(RESULTS).findElements(NAMES).stream()
                .filter(result -> result.getText().equals(name))
                .findFirst().orElseThrow()
                .findElement(By.xpath("./parent::a")).click();
        return new GamePage(driver);
    }

    private List<String> resultTexts(By locator) {
        return waitVisible(RESULTS).findElements(locator).stream().map(WebElement::getText).toList();
    }
}
