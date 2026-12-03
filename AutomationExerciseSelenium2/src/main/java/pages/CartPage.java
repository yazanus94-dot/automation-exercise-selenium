package pages;

import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import utils.BasePage;
import utils.DriverFactory;

public class CartPage extends BasePage {

    @FindBy(css = "a.check_out")
    private WebElement proceedToCheckoutButton;

    @FindBy(css = ".modal-body a[href='/login']")
    private WebElement registerLoginLink;

    public CartPage(WebDriver driver) {
        super(driver);
    }

    /**
     * Proceeds to checkout. When the guest-cart login modal appears, follows it
     * and returns {@code null}; otherwise returns the checkout page.
     */
    public CheckoutPage clickProceedToCheckout() {
        click(proceedToCheckoutButton);

        try {
            new WebDriverWait(driver, DriverFactory.defaultTimeout()).until(
                    ExpectedConditions.or(
                            ExpectedConditions.visibilityOf(registerLoginLink),
                            ExpectedConditions.urlContains("checkout")
                    )
            );
        } catch (TimeoutException e) {
            waitForUrl("checkout");
        }

        if (isDisplayed(registerLoginLink)) {
            click(registerLoginLink);
            return null;
        }

        waitForUrl("checkout");
        return new CheckoutPage(driver);
    }
}
