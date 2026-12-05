package tests;

import org.openqa.selenium.WebDriver;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import pages.CartPage;
import pages.HomePage;
import pages.ProductPage;
import utils.DriverFactory;

public class ProductCatalogTest {

    private WebDriver driver;

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        driver = DriverFactory.createDriver();
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        DriverFactory.quitDriver();
    }

    @Test(description = "Home page loads and exposes the featured product catalogue")
    public void homepageLoads() {
        HomePage homePage = new HomePage(driver).open();

        Assert.assertTrue(homePage.isLoaded(), "Featured products section should be visible");
        Assert.assertFalse(
                homePage.getFirstProductName().isBlank(),
                "The first featured product should have a name"
        );
    }

    @Test(description = "Product details page exposes name, price, quantity, and add-to-cart")
    public void productDetailsShowCoreFields() {
        driver.get(HomePage.BASE_URL + "/product_details/1");
        ProductPage productPage = new ProductPage(driver);

        Assert.assertTrue(productPage.isLoaded(), "Product details controls should be visible");
        Assert.assertFalse(productPage.getProductName().isBlank(), "Product name should not be empty");
        Assert.assertFalse(productPage.getProductPrice().isBlank(), "Product price should not be empty");
    }

    @Test(description = "Adding a product puts the requested quantity in the cart")
    public void addProductToCart() {
        driver.get(HomePage.BASE_URL + "/product_details/1");
        ProductPage productPage = new ProductPage(driver);
        String productName = productPage.getProductName();

        CartPage cartPage = productPage
                .setQuantity("2")
                .clickAddToCart()
                .clickViewCart();

        Assert.assertTrue(cartPage.hasItems(), "Cart should contain the added product");
        Assert.assertEquals(cartPage.getFirstQuantity(), "2", "Cart should keep the requested quantity");
        Assert.assertTrue(
                cartPage.getFirstProductName().equalsIgnoreCase(productName),
                "Cart product should match the product details page"
        );
    }
}
