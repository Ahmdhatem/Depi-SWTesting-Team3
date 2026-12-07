# SauceDemo UI Automation Framework

Selenium + TestNG UI test framework for [SauceDemo](https://www.saucedemo.com/), built with the Page Object Model and
Extent Reports. Covers login, logout, add-to-cart and checkout flows.

## 1. Overview & Tech Stack

| Area            | Tool                          | Version |
|-----------------|-------------------------------|---------|
| Language        | Java                          | 17      |
| Build           | Maven                         | 3.9+    |
| Test runner     | TestNG                        | 7.12.0  |
| Browser driving | Selenium WebDriver            | 4.26.0  |
| Driver binaries | WebDriverManager              | 6.1.0   |
| Reporting       | Extent Reports (Spark)        | 5.1.1   |

Design rules:

- **One-way dependencies:** tests -> pages/components -> config/utils. Framework code never imports test code.
- **Tests only orchestrate and assert.** Selectors and browser interaction live in page objects.
- **No fixed sleeps.** All waits are explicit (`WebDriverWait`), configured by `timeout.explicit.seconds`.
- **No hard-coded environment values.** URL, headless mode, timeouts and output paths come from `TestConfig`.

## 2. Project Structure

```
.
├── pom.xml
├── README.md
├── docs/AUDIT_REPORT.md                       # refactoring audit + change log
├── src/
│   ├── main/
│   │   ├── java/com/graduation/automation/    # reusable framework code (no TestNG here)
│   │   │   ├── config/        TestConfig              reads config/<profile>.properties, -D and env overrides
│   │   │   ├── drivers/       DriverFactory           builds the ChromeDriver
│   │   │   ├── pages/         BasePage, LoginPage, InventoryPage, CartPage, CheckoutPage
│   │   │   │   └── components/ SideMenu               UI pieces shared across pages
│   │   │   ├── models/        CheckoutInformation     data carried between tests and pages
│   │   │   ├── reporting/     ExtentManager           Extent Reports setup
│   │   │   └── utils/         ScreenshotUtil, SlowMotion
│   │   └── resources/config/  default.properties, ci.properties   environment profiles (non-secret)
│   └── test/
│       ├── java/com/graduation/automation/
│       │   ├── tests/         BaseTest, TestGroups    browser lifecycle, reporting hooks, group names
│       │   │   ├── auth/      LoginTests, LogoutTests
│       │   │   ├── cart/      AddToCartTests
│       │   │   └── checkout/  CheckoutTests
│       │   └── data/          SauceUser, LoginData, CheckoutData     test data + TestNG data providers
│       └── resources/suites/  smoke.xml, regression.xml              TestNG suite files
└── target/                    build output, reports and screenshots (git-ignored)
```

Where new files go:

| You are adding...                       | Put it in                                              |
|-----------------------------------------|--------------------------------------------------------|
| A page or screen                        | `src/main/.../pages/`                                  |
| A reusable widget (menu, modal, header) | `src/main/.../pages/components/`                       |
| A new environment/profile               | `src/main/resources/config/<name>.properties`          |
| A test                                  | `src/test/.../tests/<feature>/`                        |
| Test data or a `@DataProvider`          | `src/test/.../data/`                                   |
| A TestNG suite                          | `src/test/resources/suites/`                           |

## 3. Naming Conventions

| Element                 | Convention                                   | Example                                              |
|-------------------------|----------------------------------------------|------------------------------------------------------|
| Packages                | lowercase, singular nouns                    | `com.graduation.automation.pages`                    |
| Classes / enums / records | `UpperCamelCase` noun with role suffix     | `LoginPage`, `DriverFactory`, `CheckoutInformation`  |
| Test classes            | `<Feature>Tests`                             | `LoginTests`, `CheckoutTests`                        |
| Methods                 | `lowerCamelCase`, starts with a verb         | `login()`, `proceedToCheckout()`, `isErrorMessageDisplayed()` |
| Test methods            | `<scenario><ExpectedOutcome>`                | `loginWithBlankPasswordShowsErrorMessage()`          |
| Constants               | `UPPER_SNAKE_CASE`                           | `LOGIN_BUTTON`, `SMOKE`                              |
| Variables / fields      | `lowerCamelCase`, meaningful names           | `checkoutPage`, `information`                        |
| Config keys             | lowercase dot-separated                      | `timeout.explicit.seconds`                           |

## 4. Prerequisites & Local Setup

- **JDK 17+** (`java -version`)
- **Maven 3.9+** (`mvn -version`)
- **Google Chrome** (any current version; WebDriverManager downloads the matching ChromeDriver)
- Internet access to `https://www.saucedemo.com/` and, on first run, to the ChromeDriver download host

```bash
git clone https://github.com/Ahmdhatem/Depi-SWTesting-Team3.git
cd Depi-SWTesting-Team3
mvn clean test-compile
```

### Configuration

Defaults live in `src/main/resources/config/default.properties`. Any key can be overridden, in this order of priority:

1. JVM property: `-Dbase.url=https://example.test/`
2. Environment variable: key upper-cased with dots replaced by underscores (`BASE_URL`, `SAUCEDEMO_PASSWORD`)
3. Selected profile: `-Denv=ci` loads `config/ci.properties` on top of `default.properties`
4. `default.properties`

| Key                        | Default                          | Purpose                                      |
|----------------------------|----------------------------------|----------------------------------------------|
| `base.url`                 | `https://www.saucedemo.com/`     | Application under test                       |
| `headless`                 | `false`                          | Run Chrome without a window                  |
| `timeout.explicit.seconds` | `10`                             | Explicit wait timeout                        |
| `slowmotion.enabled`       | `false`                          | Pause between UI steps (demos/debugging)     |
| `slowmotion.delay.millis`  | `2000`                           | Pause length when slow-motion is on          |
| `report.path`              | `target/reports/AutomationReport.html` | Extent report location                 |
| `screenshot.directory`     | `target/screenshots`             | Screenshot output folder                     |
| `saucedemo.password`       | `secret_sauce`                   | Password for the demo accounts               |

> `secret_sauce` is the public demo password printed on the SauceDemo login page, not a real secret. For any private
> environment, supply credentials with `-Dsaucedemo.password=<value>` or `SAUCEDEMO_PASSWORD=<value>` and never commit
> them. `.env*` and `*.local.properties` are git-ignored.

## 5. Running Tests

```bash
# Full suite
mvn clean test

# One test class
mvn test -Dtest=LoginTests

# One test method
mvn test -Dtest=CheckoutTests#checkoutWithBlankLastNameShowsErrorMessage

# Several classes
mvn test -Dtest=LoginTests,LogoutTests

# By group (smoke / regression)
mvn test -Dgroups=smoke
mvn test -Dgroups=regression

# By TestNG suite file
mvn test -Dsurefire.suiteXmlFiles=src/test/resources/suites/smoke.xml
mvn test -Dsurefire.suiteXmlFiles=src/test/resources/suites/regression.xml

# Environment / mode
mvn test -Denv=ci                         # headless CI profile
mvn test -Dheadless=true                  # headless without a profile
mvn test -Dbase.url=https://staging.example.test/
mvn test -Dslowmotion.enabled=true        # watch the run step by step
mvn test -Dtimeout.explicit.seconds=20    # slower environments

# Compile only
mvn test-compile
```

Groups: `smoke` = standard-user login, logout, add-to-cart. `regression` = every test (including smoke). Group names are
constants in `TestGroups`. Command-line `-D` properties are forwarded to the test JVM automatically.

## 6. Reports & Troubleshooting

### Output locations (all under `target/`, git-ignored)

| Artifact            | Path                                      |
|---------------------|-------------------------------------------|
| Extent HTML report  | `target/reports/AutomationReport.html`    |
| Screenshots         | `target/screenshots/<name>_<timestamp>.png` |
| Surefire reports    | `target/surefire-reports/`                |

Open the Extent report in a browser after the run. It is written at the end of the suite, so a run that is killed
mid-way will not produce one. Screenshots are saved as PNG files and also embedded in the report, on failures and at every `recordCheckpoint(...)` call.

### Common problems

| Symptom                                              | Fix |
|------------------------------------------------------|-----|
| `SessionNotCreatedException` / ChromeDriver mismatch | Update Chrome, or clear `~/.cache/selenium` and `~/.cache/webdrivermanager` and re-run. |
| WebDriverManager cannot download the driver          | Check proxy/firewall; configure the proxy via standard JVM `-Dhttps.proxyHost/-Dhttps.proxyPort`. |
| `TimeoutException` on a click or type                | Slow network or site; raise `-Dtimeout.explicit.seconds=20`. Confirm the locator in the page object still matches. |
| Works locally, fails on CI                           | Use `-Denv=ci` (headless, 1920x1080 window). Make sure Chrome is installed on the runner. |
| `Configuration profile not found on classpath`       | The `-Denv=<name>` value has no matching `src/main/resources/config/<name>.properties`. |
| `Missing configuration value for key: ...`           | A key was removed from `default.properties`; restore it or pass it with `-D`. |
| No report generated                                  | The suite did not finish (process killed). Re-run to completion. |
| Checkout/login behaves differently per user          | `problem_user`, `error_user`, `visual_user` are intentionally faulty SauceDemo accounts. |

### Known limitations

- Several tests only log "pass" to the Extent report and have no TestNG assertion, and `recordCheckpoint(...)` now throws an
  `AssertionError` after logging a failed checkpoint, so a real failure also shows as Failed in TestNG/IntelliJ. See `docs/AUDIT_REPORT.md` for details.
- Tests run sequentially with one browser per test. Parallel execution would need a `ThreadLocal<WebDriver>` holder.
