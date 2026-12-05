package utils;

import org.openqa.selenium.By;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

/**
 * Base class for page objects. All interactions wait explicitly; the framework
 * does not configure an implicit wait, so waits are predictable and composable.
 */
public abstract class BasePage {

    /** Only verified advertising containers are removed; genuine obstructions still fail. */
    private static final By[] KNOWN_AD_OVERLAYS = {
            By.cssSelector("iframe[id^='aswift_']"),
            By.cssSelector("iframe[name^='aswift_']"),
            By.cssSelector("iframe[src*='doubleclick.net']"),
            By.cssSelector("iframe[src*='googleads']"),
            By.cssSelector("ins.adsbygoogle"),
            By.id("google_vignette"),
            By.cssSelector("[id^='google_vignette']"),
            By.cssSelector("iframe[id^='google_ads_iframe']"),
            By.cssSelector("div[id^='google_ads_iframe']")
    };

    protected final WebDriver driver;
    protected final WebDriverWait wait;

    protected BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, DriverFactory.defaultTimeout());
        PageFactory.initElements(driver, this);
    }

    protected WebElement visible(WebElement element) {
        return wait.until(ExpectedConditions.visibilityOf(element));
    }

    protected WebElement clickable(WebElement element) {
        return wait.until(ExpectedConditions.elementToBeClickable(element));
    }

    protected void click(WebElement element) {
        WebElement target = clickable(element);
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].scrollIntoView({block: 'center', inline: 'center'});", target);

        dismissKnownAdOverlays();
        try {
            verifyClickTarget(target);
            target.click();
        } catch (ElementClickInterceptedException firstAttempt) {
            // One justified retry: remove a verified ad container that appeared
            // after the initial check, then perform a normal Selenium click again.
            // Any other obstruction still fails the test.
            logBlockingElement(target);
            dismissKnownAdOverlays();
            verifyClickTarget(target);
            target.click();
        }
    }

    protected void dismissKnownAdOverlays() {
        for (By by : KNOWN_AD_OVERLAYS) {
            for (WebElement overlay : driver.findElements(by)) {
                try {
                    ((JavascriptExecutor) driver).executeScript("arguments[0].remove();", overlay);
                } catch (StaleElementReferenceException ignored) {
                    // The overlay was already detached by the page; that is the
                    // desired state. Other WebDriver failures must stay visible.
                }
            }
        }
    }

    /**
     * Verifies that the target element is the topmost element at its click point.
     * Throws ElementClickInterceptedException with diagnostic details if another element
     * would receive the click.
     */
    private void verifyClickTarget(WebElement target) {
        String hitTest = (String) ((JavascriptExecutor) driver).executeScript(
                "var el = arguments[0];" +
                "var rect = el.getBoundingClientRect();" +
                "var x = rect.left + rect.width / 2;" +
                "var y = rect.top + rect.height / 2;" +
                "var top = document.elementFromPoint(x, y);" +
                "if (top === el) return null;" +
                "return top ? top.tagName + '#' + top.id + '.' + top.className + ' outerHTML:' + top.outerHTML.substring(0,200) : 'null';",
                target);
        if (hitTest != null && !hitTest.isEmpty()) {
            throw new ElementClickInterceptedException(
                    "Click intercepted by element: " + hitTest);
        }
    }

    private void logBlockingElement(WebElement target) {
        try {
            String info = (String) ((JavascriptExecutor) driver).executeScript(
                    "var el = arguments[0];" +
                    "var rect = el.getBoundingClientRect();" +
                    "var x = rect.left + rect.width / 2;" +
                    "var y = rect.top + rect.height / 2;" +
                    "var top = document.elementFromPoint(x, y);" +
                    "return top ? {tag: top.tagName, id: top.id, class: top.className, html: top.outerHTML.substring(0,300)} : null;",
                    target);
            System.err.println("Blocking element at click point: " + info);
        } catch (Exception ignored) {
            // Diagnostic logging must not mask the original failure.
        }
    }

    protected void type(WebElement element, String text) {
        WebElement field = visible(element);
        field.clear();
        field.sendKeys(text);
    }

    protected String textOf(WebElement element) {
        return visible(element).getText();
    }

    protected boolean isDisplayed(WebElement element) {
        try {
            return element.isDisplayed();
        } catch (NoSuchElementException | StaleElementReferenceException ignored) {
            return false;
        }
    }

    protected void waitForUrl(String fragment) {
        wait.until(ExpectedConditions.urlContains(fragment));
    }
}
