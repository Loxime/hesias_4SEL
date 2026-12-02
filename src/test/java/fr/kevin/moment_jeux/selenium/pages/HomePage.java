package fr.kevin.moment_jeux.selenium.pages;

import io.qameta.allure.Step;
import org.openqa.selenium.WebDriver;

public class HomePage extends AuthenticatedPage {
    public HomePage(WebDriver driver) {
        super(driver);
    }

    @Step("Ouvrir l’accueil des avis")
    public HomePage open() {
        goTo("/");
        return this;
    }

    HomePage awaitOpen() {
        waitForUrl(BASE_URL + "/");
        return this;
    }
}
