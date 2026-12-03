package fr.kevin.moment_jeux.selenium.pages;

import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.util.List;
import java.util.Set;

public class Footer extends BasePage {
    private static final By FOOTER = By.cssSelector("footer.site-footer");
    private static final By MOST_REVIEWED = By.cssSelector(".footer-most-reviewed ol a");
    private static final By BEST_REVIEWS = By.cssSelector(".footer-best-reviews ol a");
    private static final By TOP_GENRES = By.cssSelector(".footer-top-genres ol a");

    public Footer(WebDriver driver) {
        super(driver);
    }

    @Step("Afficher les classements du pied de page")
    public Footer scrollTo() {
        new Actions(driver).scrollToElement(waitVisible(By.cssSelector(".footer-top-genres h2"))).perform();
        return this;
    }

    public int getMostReviewedGamesCount() {
        return links(MOST_REVIEWED).size();
    }

    public int getBestReviewsCount() {
        return links(BEST_REVIEWS).size();
    }

    public int getTopGenresCount() {
        return links(TOP_GENRES).size();
    }

    public String getMostReviewedGameName(int index) {
        return links(MOST_REVIEWED).get(index).getText();
    }

    @Step("Ouvrir un jeu parmi les plus commentés")
    public GamePage openMostReviewedGame(int index) {
        openLink(MOST_REVIEWED, index);
        return new GamePage(driver);
    }

    public String getTopGenreName(int index) {
        return links(TOP_GENRES).get(index).getText();
    }

    @Step("Ouvrir le catalogue filtré par un genre populaire")
    public GameListPage openTopGenre(int index) {
        openLink(TOP_GENRES, index);
        return new GameListPage(driver);
    }

    public String getBestReviewGameName(int index) {
        return links(BEST_REVIEWS).get(index).getText();
    }

    @Step("Ouvrir le jeu d’un avis parmi les mieux notés")
    public GamePage openBestReview(int index) {
        openLink(BEST_REVIEWS, index);
        return new GamePage(driver);
    }

    private List<WebElement> links(By locator) {
        return waitVisible(FOOTER).findElements(locator);
    }

    private void openLink(By locator, int index) {
        Set<String> existing = driver.getWindowHandles();
        WebElement link = links(locator).get(index);
        String target = link.getDomProperty("href");
        scrollToCenter(link);
        link.click();
        String newTab = wait.until(browser -> browser.getWindowHandles().stream()
                .filter(handle -> !existing.contains(handle)).findFirst().orElse(null));
        driver.switchTo().window(newTab);
        wait.until(ExpectedConditions.urlToBe(target));
    }

}
