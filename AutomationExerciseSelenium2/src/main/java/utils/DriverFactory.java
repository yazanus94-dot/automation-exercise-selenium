package utils;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import java.time.Duration;
import java.util.Locale;

/**
 * Creates and owns the WebDriver for the current test thread.
 *
 * <p>Headless Chrome is enabled automatically when {@code CI=true} (as set by
 * GitHub Actions) or when {@code HEADLESS=true}. Local runs keep a visible
 * browser window by default. The Linux-only flags are required for the
 * GitHub-hosted runner container, where Chrome runs as root with a small
 * {@code /dev/shm}.</p>
 */
public final class DriverFactory {

    private static final ThreadLocal<WebDriver> DRIVER = new ThreadLocal<>();
    private static final Duration DEFAULT_TIMEOUT = Duration.ofSeconds(15);

    private DriverFactory() {
    }

    public static WebDriver createDriver() {
        WebDriver existing = DRIVER.get();
        if (existing != null) {
            return existing;
        }

        String browser = System.getProperty(
                "browser",
                System.getenv().getOrDefault("BROWSER", "chrome")
        ).toLowerCase(Locale.ROOT);

        WebDriver driver = switch (browser) {
            case "chrome" -> createChrome();
            default -> throw new IllegalArgumentException("Unsupported browser: " + browser);
        };

        DRIVER.set(driver);
        return driver;
    }

    private static WebDriver createChrome() {
        ChromeOptions options = new ChromeOptions();

        boolean ci = Boolean.parseBoolean(System.getenv().getOrDefault("CI", "false"));
        boolean headless = ci || Boolean.parseBoolean(System.getenv().getOrDefault("HEADLESS", "false"));
        boolean linux = System.getProperty("os.name", "").toLowerCase(Locale.ROOT).contains("linux");

        if (headless) {
            options.addArguments("--headless=new");
            options.addArguments("--window-size=1920,1080");
        } else {
            options.addArguments("--start-maximized");
        }

        // GitHub-hosted Linux runners execute as root and have a small /dev/shm.
        if (ci || linux) {
            options.addArguments("--no-sandbox");
            options.addArguments("--disable-dev-shm-usage");
        }

        options.addArguments("--disable-gpu");
        options.addArguments("--remote-allow-origins=*");
        options.setAcceptInsecureCerts(true);

        // Selenium Manager (bundled with Selenium 4.33) resolves the matching
        // ChromeDriver for the installed Chrome, so no manual driver setup is needed.
        return new ChromeDriver(options);
    }

    public static WebDriver getDriver() {
        return DRIVER.get();
    }

    public static Duration defaultTimeout() {
        return DEFAULT_TIMEOUT;
    }

    public static void quitDriver() {
        WebDriver driver = DRIVER.get();
        if (driver == null) {
            return;
        }
        try {
            driver.quit();
        } catch (RuntimeException ignored) {
            // A crashed browser must not hide the original test result.
        } finally {
            DRIVER.remove();
        }
    }
}
