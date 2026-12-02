package fr.kevin.moment_jeux.selenium.pages;

import io.qameta.allure.Step;
import org.openqa.selenium.WebDriver;

public class GameListPage extends BasePage {
    public GameListPage(WebDriver driver) {
        super(driver);
    }

    @Step("Ouvrir le catalogue des jeux")
    public GameListPage open() {
        goTo("/jeu");
        return this;
    }
}
