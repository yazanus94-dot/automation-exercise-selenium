package pages;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import utils.BasePage;

public class ProductPage extends BasePage {

    @FindBy(id = "quantity")
    private WebElement quantityInput;

    @FindBy(css = "button.btn.btn-default.cart")
    private WebElement addToCartButton;

    @FindBy(css = ".modal-body a[href='/view_cart']")
    private WebElement viewCartLink;

    @FindBy(css = ".product-information h2")
    private WebElement productName;

    @FindBy(css = ".product-information span span")
    private WebElement productPrice;

    public ProductPage(WebDriver driver) {
        super(driver);
    }

    public boolean isLoaded() {
        return isDisplayed(quantityInput) && isDisplayed(addToCartButton);
    }

    public String getProductName() {
        return textOf(productName);
    }

    public String getProductPrice() {
        return textOf(productPrice);
    }

    public ProductPage setQuantity(String qty) {
        type(quantityInput, qty);
        return this;
    }

    public ProductPage clickAddToCart() {
        click(addToCartButton);
        return this;
    }

    public CartPage clickViewCart() {
        click(viewCartLink);
        waitForUrl("view_cart");
        return new CartPage(driver);
    }
}
