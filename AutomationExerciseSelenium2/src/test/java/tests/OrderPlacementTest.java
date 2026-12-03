package tests;

import org.openqa.selenium.WebDriver;
import org.testng.Assert;
import org.testng.TestNG;
import org.testng.annotations.*;
import pages.*;
import utils.DriverFactory;

public class OrderPlacementTest {

    private WebDriver driver;

    @BeforeClass(alwaysRun = true)
    public void setUp() {
        driver = DriverFactory.createDriver();
    }

    @Test(description = "Guest checkout: add a product, register, pay, and confirm the order")
    public void placeOrderTest() {
        // STEP 2 & 3: Navigate directly to a specific product page.
        driver.get("https://automationexercise.com/product_details/1");
        
        ProductPage productPage = new ProductPage(driver);
        productPage.setQuantity("2");
        productPage.clickAddToCart();

        // Navigate to cart and proceed to checkout
        CartPage cartPage = productPage.clickViewCart();
        CheckoutPage checkoutPage = cartPage.clickProceedToCheckout();

        // If checkoutPage is null, it means the Login popup appeared
        if (checkoutPage == null) {
            // We are on the Login page. Register a new user.
            LoginPage loginPage = new LoginPage(driver);
            loginPage.registerNewUser();
            
            // After registering, the website takes us to the Home page.
            // We need to go BACK to the cart to checkout.
            driver.get("https://automationexercise.com/view_cart");
            
            // Now we are logged in, so clicking checkout will go straight to the Checkout page
            CartPage cartPageAfterLogin = new CartPage(driver);
            checkoutPage = cartPageAfterLogin.clickProceedToCheckout();
        }

        // Now that we are finally on the Checkout page, we can Place Order!
        PaymentPage paymentPage = checkoutPage.clickPlaceOrder();

        OrderConfirmationPage confirmationPage = paymentPage.completePayment(
                "Test User", "123456789", "100", "12", "2025");

        String message = confirmationPage.getConfirmationMessage();
        System.out.println("Order Confirmation: " + message);

        // The website renders "ORDER PLACED!" on the confirmation page.
        Assert.assertTrue(
                message.toUpperCase().contains("ORDER PLACED"),
                "Expected an order confirmation message, but got: " + message
        );
    }

    @AfterClass(alwaysRun = true)
    public void tearDown() {
        DriverFactory.quitDriver();
    }

    // This main method bypasses Eclipse's broken TestNG GUI runner
    public static void main(String[] args) {
        TestNG testng = new TestNG();
        testng.setTestClasses(new Class[] { OrderPlacementTest.class });
        testng.run();
    }
}