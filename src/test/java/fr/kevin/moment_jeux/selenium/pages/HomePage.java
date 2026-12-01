package fr.kevin.moment_jeux.selenium.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class HomePage extends BasePage {
    public HomePage(WebDriver driver) {
        super(driver);
    }

    public void awaitOpen() {
        waitForUrl(BASE_URL + "/");
    }

    public String loggedInNickname() {
        return waitVisible(By.cssSelector("a.logged-user")).getText();
    }

    public void logout() {
        click(By.cssSelector("form[action='/logout'] button[type='submit']"));
    }
}
