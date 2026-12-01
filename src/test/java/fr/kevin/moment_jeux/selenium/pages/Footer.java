package fr.kevin.moment_jeux.selenium.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;

import java.util.List;

public class Footer extends BasePage {
    private static final By TOP_GENRES = By.cssSelector("footer.site-footer .footer-top-genres h2");

    public Footer(WebDriver driver) {
        super(driver);
    }

    public void scrollToTopGenres() {
        new Actions(driver).scrollToElement(waitVisible(TOP_GENRES)).perform();
    }

    public String topGenresTitle() {
        return waitVisible(TOP_GENRES).getText();
    }

    public List<Integer> linkCounts() {
        WebElement footer = waitVisible(By.cssSelector("footer.site-footer"));
        return footer.findElements(By.cssSelector("section > ol")).stream()
                .map(list -> list.findElements(By.cssSelector("li a[href]")).size())
                .toList();
    }
}
