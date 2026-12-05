package pages;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.ui.ExpectedConditions;
import utils.BasePage;

public class HomePage extends BasePage {

    public static final String BASE_URL = "https://automationexercise.com";

    @FindBy(css = ".features_items .product-image-wrapper a")
    private WebElement firstProduct;

    @FindBy(css = ".features_items")
    private WebElement featuredItems;

    @FindBy(css = ".features_items .productinfo p")
    private WebElement firstProductName;

    public HomePage(WebDriver driver) {
        super(driver);
    }

    public HomePage open() {
        driver.get(BASE_URL);
        wait.until(ExpectedConditions.titleContains("Automation Exercise"));
        return this;
    }

    public boolean isLoaded() {
        return isDisplayed(featuredItems);
    }

    public String getFirstProductName() {
        return textOf(firstProductName);
    }

    public ProductPage clickOnRandomProduct() {
        click(firstProduct);
        waitForUrl("product_details");
        return new ProductPage(driver);
    }
}