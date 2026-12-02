package fr.kevin.moment_jeux.selenium.pages;

import org.openqa.selenium.WebDriver;

public class GameListPage extends BasePage {
    public GameListPage(WebDriver driver) {
        super(driver);
    }

    public GameListPage open() {
        goTo("/jeu");
        return this;
    }
}
