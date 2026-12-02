package fr.kevin.moment_jeux.selenium.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.time.LocalDate;
import java.util.List;

public class RegisterPage extends BasePage {
    private static final String PATH = "/inscription";
    private static final By SUBMIT = By.cssSelector("form.form-signin button[type='submit']");

    public RegisterPage(WebDriver driver) {
        super(driver);
    }

    public RegisterPage open() {
        goTo(PATH);
        return this;
    }

    public String url() {
        return BASE_URL + PATH;
    }

    public RegisterPage fillForm(String nickname, String email, String birthDate, String password) {
        type(By.name("nickname"), nickname);
        type(By.name("email"), email);
        setDate(By.name("birthedAt"), LocalDate.parse(birthDate));
        type(By.name("password"), password);
        return this;
    }

    public LoginPage submit() {
        click(SUBMIT);
        return new LoginPage(driver).awaitOpen();
    }

    public RegisterPage submitExpectingErrors() {
        click(SUBMIT);
        return this;
    }

    public List<String> getErrorMessages() {
        return wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(
                By.cssSelector("form.form-signin .invalid-feedback")))
                .stream().map(WebElement::getText).toList();
    }

    public String getNicknameError() {
        return waitVisible(By.id("nickname.errors")).getText();
    }
}
