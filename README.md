# AutomationExercise Selenium — Java TestNG UI Automation

[![CI](https://github.com/yazanus94-dot/automation-exercise-selenium/actions/workflows/ci.yml/badge.svg?branch=master)](https://github.com/yazanus94-dot/automation-exercise-selenium/actions/workflows/ci.yml)

End-to-end UI automation for [automationexercise.com](https://automationexercise.com/),
written in **Java 21** with **Selenium WebDriver 4.33**, **TestNG**, **Maven**,
and **ExtentReports**.

The repository demonstrates a small but production-shaped Page Object Model
framework: explicit waits only, thread-local driver lifecycle, CI-aware headless
Chrome options, failure screenshots, and GitHub Actions reporting.

> This project is a learning exercise kept for reference. The main QA portfolio
> uses Playwright (TypeScript) and Cypress (JavaScript); this repository shows
> the same testing concepts in Java/Selenium.

## Project layout

```text
automation-exercise-selenium/
├── .github/workflows/ci.yml          # GitHub Actions (master)
├── AutomationExerciseSelenium2/      # Maven project
│   ├── pom.xml
│   ├── testng.xml
│   └── src/
│       ├── main/java/
│       │   ├── pages/                # Page objects
│       │   └── utils/                # DriverFactory, BasePage
│       └── test/java/
│           ├── listeners/            # TestNG/ExtentReports listener
│           └── tests/                # OrderPlacementTest
├── LICENSE
└── README.md
```

## Prerequisites

- JDK 21+
- Maven 3.9+
- Google Chrome (local runs)
- Internet access to `automationexercise.com`

## Run locally

```bash
git clone https://github.com/yazanus94-dot/automation-exercise-selenium.git
cd automation-exercise-selenium/AutomationExerciseSelenium2
mvn clean test
```

A visible Chrome window opens by default. For a headless local run:

```powershell
# PowerShell
$env:HEADLESS = "true"
mvn clean test
```

```bash
# bash/zsh
HEADLESS=true mvn clean test
```

Driver resolution uses Selenium Manager, which downloads the ChromeDriver that
matches the installed Chrome. No manual driver download is required.

## CI

`.github/workflows/ci.yml` runs on pushes and pull requests to `master`:

1. JDK 21 (Temurin) with Maven cache.
2. Google Chrome stable installed with `browser-actions/setup-chrome`.
3. `mvn -B -ntp clean test` with `CI=true`, which makes `DriverFactory` use
   `--headless=new`, `--no-sandbox`, `--disable-dev-shm-usage`, and
   `--window-size=1920,1080`.
4. TestNG/Surefire reports, ExtentReports, and failure screenshots are uploaded
   as the `selenium-test-reports` artifact even when a test fails.

The workflow intentionally does not skip or retry failing tests to force a
green build. A failing assertion fails the job.

## Reporting

| Report | Location |
|---|---|
| Surefire/TestNG HTML and XML | `target/surefire-reports/` |
| ExtentReports dashboard | `target/ExtentReport.html` |
| Failure screenshots | `target/screenshots/` |

## Covered scenarios

`ProductCatalogTest` (3 independent tests, no account or payment):

1. Home page loads the featured product catalogue.
2. Product details expose name, price, quantity, and add-to-cart controls.
3. Adding quantity `2` results in the correct product and quantity in the cart.

`OrderPlacementTest` performs a guest checkout: open a product, set quantity,
add to cart, proceed through login/registration, complete payment with test
data, and assert the `ORDER PLACED` confirmation.

## Known limitations

- The suite depends on a public third-party site; upstream UI or availability
  changes can fail the test without any local code change.
- No parallel cross-browser matrix yet.
- The test registers a disposable account on each run using a timestamped email.
- Payment data is fake test data; no real transaction is performed.
- The site is not controlled by this repository, so results are not a guarantee
  of the site's quality.
- Verified advertising containers are removed before a click, with one normal
  retry. Genuine obstructions still fail; clicks are never forced via generic
  JavaScript.
- Selenium 4.33 may log a CDP-version warning for newer Chrome builds. The
  project uses WebDriver, not Chrome DevTools Protocol, so no CDP dependency is
  added to silence it.

## License

MIT — see [LICENSE](LICENSE).

## Author

**Yazan Aljabari** — QA Automation Engineer
GitHub: [@yazanus94-dot](https://github.com/yazanus94-dot)
