package fr.kevin.moment_jeux.selenium.pages;

import io.qameta.allure.Step;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.By;

import java.util.List;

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

    public boolean isDisplayed() {
        return currentUrl().equals(BASE_URL + "/") && "Avis".equals(getPageTitle());
    }

    @Step("Trier les avis par note croissante")
    public void sortByRatingAsc() {
        clickAndWaitReload(By.cssSelector("a[data-my-sortable='sort=rating,asc']"));
    }

    @Step("Trier les avis par note décroissante")
    public void sortByRatingDesc() {
        clickAndWaitReload(By.cssSelector("a[data-my-sortable='sort=rating,desc']"));
    }

    public List<Double> getReviewRatings() {
        return getTexts(By.cssSelector(".main-review-card .review-card .d-flex > p")).stream()
                .map(rating -> Double.parseDouble(rating.replace("/ 20", "").strip().replace(',', '.')))
                .toList();
    }
}
