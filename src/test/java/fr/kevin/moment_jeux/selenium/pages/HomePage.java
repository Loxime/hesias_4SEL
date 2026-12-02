package fr.kevin.moment_jeux.selenium.pages;

import org.openqa.selenium.WebDriver;

public class HomePage extends AuthenticatedPage {
    public HomePage(WebDriver driver) {
        super(driver);
    }

    public HomePage open() {
        goTo("/");
        return this;
    }

    HomePage awaitOpen() {
        waitForUrl(BASE_URL + "/");
        return this;
    }
}
