package fr.kevin.moment_jeux.selenium.pages;

import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import java.util.List;

public class GameListPage extends AuthenticatedPage {

    private final By gameNames = By.cssSelector(".main-game-card .game-card > div:nth-child(1) > p:nth-child(1)");
    private final By gameGenres = By.cssSelector(".main-game-card .game-card > div:nth-child(3) > p:nth-child(2)");
    private final By paginationText = By.cssSelector("div.mt-auto.mb-2 > span");
    private final By nextPage = By.cssSelector(".pagination a.next");
    private final By lastPage = By.cssSelector(".pagination a.last");
    private final By sortByNameAsc = By.cssSelector("a[data-my-sortable='sort=name,asc']");
    private final By resetFilters = By.cssSelector("a[title='Réinitialiser les filtres']");

    public GameListPage(WebDriver driver) {
        super(driver);
    }

    @Step("Ouvrir le catalogue des jeux")
    public GameListPage open() {
        goTo("/jeu");
        return this;
    }

    public GameListPage openGenre(String genre) {
        goTo("/jeu?genre=" + genre);
        return this;
    }

    public void removeGenreFilter() {
        clickAndWaitReload(By.cssSelector("a[title='Retirer ce filtre']"));
    }

    public GameListPage sortByOldest() {
        clickAndWaitReload(By.cssSelector("a[data-my-sortable='sort=publishedAt,asc']"));
        return this;
    }

    public List<java.time.LocalDate> getReleaseDates() {
        var format = java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy");
        return getTexts(By.cssSelector(".main-game-card .game-card > div:nth-child(3) > p:nth-child(1)"))
                .stream().map(date -> java.time.LocalDate.parse(date, format)).toList();
    }

    public List<String> getGameNames() {
        waitVisible(gameNames);
        return getTexts(gameNames);
    }

    public List<String> getGameGenres() {
        waitVisible(gameGenres);
        return getTexts(gameGenres);
    }

    public String getPaginationText() {
        return getText(paginationText);
    }

    public boolean isDisplayed() {
        return isVisible(gameNames);
    }

    public String getHeading() {
        return getText(By.tagName("h1"));
    }

    @Step("Afficher la page suivante du catalogue")
    public GameListPage nextPage() {
        clickAndWaitReload(nextPage);
        return this;
    }

    @Step("Afficher la dernière page du catalogue")
    public GameListPage lastPage() {
        clickAndWaitReload(lastPage);
        return this;
    }

    public boolean hasNextPage() {
        return isPresent(nextPage);
    }

    public boolean hasLastPage() {
        return isPresent(lastPage);
    }

    @Step("Trier les jeux par nom croissant")
    public GameListPage sortByNameAsc() {
        clickAndWaitReload(sortByNameAsc);
        return this;
    }

    @Step("Réinitialiser les filtres du catalogue")
    public GameListPage resetFilters() {
        clickAndWaitReload(resetFilters);
        return this;
    }

    @Step("Ouvrir « {name} » depuis la liste des jeux")
    public GamePage openGame(String name) {
        while (!getGameNames().contains(name) && hasNextPage()) {
            nextPage();
        }
        click(By.xpath("//a[contains(@class, 'main-game-card')][.//p[normalize-space()='" + name + "']]"));
        return new GamePage(driver);
    }

}
