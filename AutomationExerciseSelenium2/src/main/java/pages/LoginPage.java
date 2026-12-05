package pages;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.ui.ExpectedConditions;
import utils.BasePage;

public class LoginPage extends BasePage {

    // Signup fields
    @FindBy(css = "input[data-qa='signup-name']")
    private WebElement signupName;

    @FindBy(css = "input[data-qa='signup-email']")
    private WebElement signupEmail;

    @FindBy(css = "button[data-qa='signup-button']")
    private WebElement signupButton;

    // Detailed account info
    @FindBy(id = "password")
    private WebElement password;

    @FindBy(id = "first_name")
    private WebElement firstName;

    @FindBy(id = "last_name")
    private WebElement lastName;

    @FindBy(id = "address1")
    private WebElement address1;

    @FindBy(id = "state")
    private WebElement state;

    @FindBy(id = "city")
    private WebElement city;

    @FindBy(id = "zipcode")
    private WebElement zipcode;

    @FindBy(id = "mobile_number")
    private WebElement mobileNumber;

    @FindBy(css = "button[data-qa='create-account']")
    private WebElement createAccountButton;

    @FindBy(css = "a[data-qa='continue-button']")
    private WebElement continueButton;

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    public void registerNewUser() {
        // 1. Fill out initial signup form
        type(signupName, "Test User");
        type(signupEmail, "testuser" + System.currentTimeMillis() + "@example.com");
        click(signupButton);

        // 2. Fill out detailed form once it is rendered
        wait.until(ExpectedConditions.visibilityOf(password));
        type(password, "Password123");
        type(firstName, "Test");
        type(lastName, "User");
        type(address1, "123 Test Street");
        type(state, "Test State");
        type(city, "Test City");
        type(zipcode, "12345");
        type(mobileNumber, "1234567890");
        click(createAccountButton);

        // 3. Wait for the 'Continue' button to appear, then click it
        click(continueButton);
    }
}
