package fr.kevin.moment_jeux.selenium.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.time.LocalDate;
import java.util.List;

public class RegisterPage extends BasePage {
    private static final String PATH = "/inscription";

    public RegisterPage(WebDriver driver) {
        super(driver);
    }

    public void open() {
        goTo(PATH);
    }

    public String url() {
        return BASE_URL + PATH;
    }

    public void fillForm(String nickname, String email, LocalDate birthDate, String password) {
        type(By.name("nickname"), nickname);
        type(By.name("email"), email);
        setDate(By.name("birthedAt"), birthDate);
        type(By.name("password"), password);
    }

    public void submit() {
        click(By.cssSelector("form.form-signin button[type='submit']"));
    }

    public List<String> errors() {
        return wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(
                By.cssSelector("form.form-signin .invalid-feedback")))
                .stream().map(WebElement::getText).toList();
    }

    public String nicknameError() {
        return waitVisible(By.id("nickname.errors")).getText();
    }
}
