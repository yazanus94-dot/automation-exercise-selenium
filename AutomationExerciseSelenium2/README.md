# AutomationExercise Selenium 2 — Java TestNG Framework

End-to-end web test automation for [automationexercise.com](https://automationexercise.com/),
built with **Java 21**, **Selenium WebDriver 4.33**, **TestNG**, **Maven**, and
**ExtentReports**. The project demonstrates the Page Object Model, explicit
waits, a thread-local driver lifecycle, CI-aware headless Chrome, and failure
screenshots.

> This is a learning/reference project. The main QA portfolio uses Playwright
> (TypeScript) and Cypress (JavaScript); this repository demonstrates the same
> testing approach in Java/Selenium.

## Covered scenario

| Test | Flow |
|---|---|
| `OrderPlacementTest` | Product selection → add to cart → checkout → login/register → payment → order confirmation |

## Project structure

```text
AutomationExerciseSelenium2/
├── pom.xml
├── testng.xml
└── src/
    ├── main/java/
    │   ├── pages/
    │   │   ├── CartPage.java
    │   │   ├── CheckoutPage.java
    │   │   ├── HomePage.java
    │   │   ├── LoginPage.java
    │   │   ├── OrderConfirmationPage.java
    │   │   ├── PaymentPage.java
    │   │   └── ProductPage.java
    │   └── utils/
    │       ├── BasePage.java          # explicit-wait helpers shared by pages
    │       └── DriverFactory.java     # CI-aware Chrome options + lifecycle
    └── test/java/
        ├── listeners/
        │   └── TestListener.java      # ExtentReports + failure screenshots
        └── tests/
            └── OrderPlacementTest.java
```

## Key technical decisions

| Area | Choice | Rationale |
|---|---|---|
| Language | Java 21 | Current LTS with modern syntax |
| Build | Maven | Standard Java build and CI integration |
| Test framework | TestNG | Suite XML, listeners, flexible annotations |
| Driver management | Selenium Manager | Resolves a ChromeDriver matching the installed Chrome |
| Wait strategy | Explicit waits only | Predictable, composable waits; no implicit wait is configured |
| Driver lifecycle | `ThreadLocal<WebDriver>` | Safe cleanup per test thread and no cross-test leakage |
| Reporting | ExtentReports 5 + Surefire | HTML dashboard plus machine-readable TestNG reports |
| Locators | `@FindBy` + CSS | Readable and maintainable page objects |

## Prerequisites

- JDK 21 or later
- Maven 3.9 or later
- Google Chrome (local visible-mode runs)

## Run locally

```bash
git clone https://github.com/yazanus94-dot/automation-exercise-selenium.git
cd automation-exercise-selenium/AutomationExerciseSelenium2

# Visible Chrome window (default)
mvn clean test

# Headless Chrome
# PowerShell: $env:HEADLESS = "true"
# bash/zsh:   HEADLESS=true
mvn clean test
```

`DriverFactory` reads:

| Variable / property | Effect |
|---|---|
| `CI=true` | Enables headless mode and Linux container flags |
| `HEADLESS=true` | Enables headless mode for a local run |
| `BROWSER=chrome` | Selects the browser (Chrome is the only implementation) |

The Linux flags (`--no-sandbox`, `--disable-dev-shm-usage`) are applied only on
CI or Linux, so local Windows execution remains normal.

## IDE setup

1. Import `AutomationExerciseSelenium2` as a Maven project.
2. Configure JDK 21.
3. Install the TestNG plugin if you want to run `testng.xml` from the IDE.

## CI

`.github/workflows/ci.yml` at the repository root runs on pushes and pull
requests to `master`:

- JDK 21 (Temurin) with Maven cache.
- Chrome stable installed via `browser-actions/setup-chrome`.
- `mvn -B -ntp clean test` with `CI=true`, producing headless Chrome.
- Artifacts uploaded even on failure:
  - `target/surefire-reports/`
  - `target/screenshots/`
  - `target/ExtentReport.html`
  - `test-output/`

Tests are not skipped or retried to manufacture a green build.

## Reporting

| Report | Location |
|---|---|
| TestNG/Surefire HTML and XML | `target/surefire-reports/` |
| ExtentReports dashboard | `target/ExtentReport.html` |
| Failure screenshots | `target/screenshots/` |

`TestListener` captures a screenshot from the existing test driver on failure
and attaches it to the ExtentReports entry. It does not create a second browser.

## Extending the framework

### Add a page object

```java
// src/main/java/pages/NewPage.java
package pages;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import utils.BasePage;

public class NewPage extends BasePage {
    @FindBy(css = "selector")
    private WebElement element;

    public NewPage(WebDriver driver) {
        super(driver);
    }

    public void doSomething() {
        click(element);   // explicit wait + click
    }
}
```

### Add a test

```java
// src/test/java/tests/NewTest.java
package tests;

import org.testng.annotations.*;
import utils.DriverFactory;

public class NewTest {
    @BeforeClass(alwaysRun = true)
    public void setUp() {
        DriverFactory.createDriver();
    }

    @Test
    public void myTest() {
        // Use page objects...
    }

    @AfterClass(alwaysRun = true)
    public void tearDown() {
        DriverFactory.quitDriver();
    }
}
```

## Dependencies

| Dependency | Version | Purpose |
|---|---|---|
| `selenium-java` | 4.33.0 | WebDriver API and Selenium Manager |
| `testng` | 7.8.0 | Test framework |
| `extentreports` | 5.1.1 | HTML reporting |

## Known limitations

- The suite depends on a public third-party site; upstream UI or availability
  changes can fail the test without a local code change.
- One end-to-end scenario only; no cross-browser or parallel matrix yet.
- A disposable account is registered on each run with a timestamped email.
- Payment data is fake test data; no real transaction is performed.

## License

MIT — see [LICENSE](../LICENSE).

## Author

**Yazan Aljabari** — QA Automation Engineer
GitHub: [@yazanus94-dot](https://github.com/yazanus94-dot)
