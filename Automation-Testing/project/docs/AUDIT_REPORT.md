# Refactoring Audit Report

Repository: `graduation-project _Automation` (SauceDemo UI automation). Audited before any edits, then refactored.

## 1. Audit (state before refactoring)

### Detected stack

| Area            | Finding |
|-----------------|---------|
| Build tool      | Maven, `pom.xml`, Java 17; no wrapper (`.mvn/` was empty), no Surefire/compiler plugin config |
| Test runner     | TestNG 7.12.0 (no `testng.xml`, no groups) |
| UI library      | Selenium 4.26.0 + WebDriverManager 6.1.0 (Chrome only) |
| Reporting       | Extent Reports 5.1.1 (Spark); `commons-io` used only to copy screenshots |
| API / mobile    | None |
| CI              | None (no `.github/`, no pipeline) |
| Docs            | No `README.md` |

### Folder and package structure anti-patterns

1. **Tests inside `src/main/java`** (`org.example.tests`), so Surefire would not discover any test. Running `mvn test` executed zero tests.
2. **TestNG on the compile classpath** (no `<scope>test</scope>`), and `BaseTest` (a test class) lived in `src/main`.
3. **Template leftovers:** IntelliJ "Hello world" `Main.java`; placeholder package `org.example`; groupId `org.example`.
4. **Generated artifacts committed to git:** `AutomationReport.html`, `screenshots/*.png`, and `.idea/` files. `.gitignore` did not cover reports, screenshots, logs, secrets, or `.idea/workspace.xml`.
5. **Hard-coded environment values:** base URL in `BaseTest`, credentials repeated in every test, report/screenshot paths in utilities, author name in `ExtentManager`. `Config` held only a debug flag.
6. **Hard-coded waits:** 14 `Thread.sleep(2000)` calls in page objects and tests, plus a 10 s implicit wait mixed in.
7. **Selectors in tests:** `LogoutTest` used raw `By` locators and bypassed `LoginPage`; `LoginTest` also carried an unused `By` import.
8. **Duplicated test data and logic:** the same credentials and login/checkout navigation repeated across classes; five near-identical methods each for valid login and valid checkout.
9. **Exceptions as flow control:** page methods declared `throws InterruptedException` only because of the sleeps.
10. **Unused dependency:** `commons-lang3` was never imported.
11. **Shared mutable static state:** `protected static ExtentReports extent` reassigned in every `@BeforeMethod`; non-thread-safe lazy singleton in `ExtentManager`.
12. **Swallowed interrupts and `printStackTrace()`** in `SlowDown` and `BaseTest`.

No tests were coupled by execution order; each test logs in itself.

### Java naming violations

| Where | Violation | Now |
|-------|-----------|-----|
| Package | `org.example` placeholder | `com.graduation.automation` |
| artifactId | `AutomationMaven` (not lowercase-hyphen) | `saucedemo-automation` |
| `Config` | Name says "config" but holds one debug flag; Arabic comment | `TestConfig`, property-driven |
| `SlowDown` | Verb phrase as class name | `SlowMotion.pauseBetweenSteps()` |
| `BaseTest.checkpoint()` | Noun method name | `recordCheckpoint()` |
| `LoginPage` fields | `username`, `password`, `loginBtn` non-constant, abbreviation | `USERNAME_INPUT`, `PASSWORD_INPUT`, `LOGIN_BUTTON` |
| Page methods/params | `fillInfo(f, l, zip)`, `CartPage.checkout()`, `login(user, pass)`, `addAllItems()` | `fillCustomerInformation(CheckoutInformation)`, `proceedToCheckout()`, `login(username, password)`, `addAllItemsToCart()` |
| Test classes | `LoginTest`, `CheckoutTest`, ... (singular, inconsistent) | `LoginTests`, `CheckoutTests`, ... |
| Test methods | `valid1..5`, `invalid1..2`, `checkoutValid1..5`, `addToCart`, `logout` (`valid2` is a locked-out user, not "valid") | Scenario + outcome names, e.g. `loginWithBlankPasswordShowsErrorMessage` |
| Locals | `src`, `ts`, `dest`, `f`, `l`, `e` | descriptive names |
| Package-private `driver` fields in pages | no encapsulation | `protected final WebDriver driver` in `BasePage` |

### Missing README content

There was no README: no overview, structure, naming rules, prerequisites, run commands, tag/suite selection, report location or troubleshooting.

## 2. Change log

### Moved / renamed (via `git mv`, so history follows)

| From (`src/main/java/org/example/...`) | To |
|---|---|
| `pages/LoginPage.java` | `src/main/java/com/graduation/automation/pages/LoginPage.java` |
| `pages/InventoryPage.java` | `.../pages/InventoryPage.java` |
| `pages/CartPage.java` | `.../pages/CartPage.java` |
| `pages/CheckoutPage.java` | `.../pages/CheckoutPage.java` |
| `utils/ExtentManager.java` | `.../reporting/ExtentManager.java` |
| `utils/ScreenshotUtil.java` | `.../utils/ScreenshotUtil.java` |
| `utils/SlowDown.java` | `.../utils/SlowMotion.java` |
| `utils/Config.java` | `.../config/TestConfig.java` |
| `base/BaseTest.java` | `src/test/java/com/graduation/automation/tests/BaseTest.java` |
| `tests/LoginTest.java` | `src/test/java/.../tests/auth/LoginTests.java` |
| `tests/LogoutTest.java` | `src/test/java/.../tests/auth/LogoutTests.java` |
| `tests/AddToCartTest.java` | `src/test/java/.../tests/cart/AddToCartTests.java` |
| `tests/CheckoutTest.java` | `src/test/java/.../tests/checkout/CheckoutTests.java` |

### Created

`pages/BasePage`, `pages/components/SideMenu`, `drivers/DriverFactory`, `models/CheckoutInformation`,
`src/main/resources/config/{default,ci}.properties`, test `data/{SauceUser,LoginData,CheckoutData}`, `tests/TestGroups`,
`src/test/resources/suites/{smoke,regression}.xml`, `.gitattributes` (LF endings), `README.md`, this report.

### Removed

`Main.java` (template), `AutomationReport.html`, `screenshots/` and `.idea/` (untracked from git and deleted from the
working copy; they are now git-ignored and regenerated under `target/`), empty `.mvn/`, `target/`. Dependencies
`commons-lang3` (unused) and `commons-io` (replaced by `java.nio.file`).

### Behavior changes (intentional, small)

1. `Thread.sleep(2000)` calls replaced by explicit waits (`elementToBeClickable` / `visibilityOfElementLocated`) in `BasePage`. The implicit wait was removed so the two do not mix. Old demo pacing is available as `-Dslowmotion.enabled=true`.
2. Error checks that read `driver.getPageSource().contains(...)` now wait for the `[data-test="error"]` element to contain the text, which removes a race with page rendering. Checkpoint names are unchanged.
3. Reports and screenshots are written under `target/` (`report.path`, `screenshot.directory`) instead of the repo root.
4. Extent report nodes are named `Class.method[params]` instead of just the class name, so parameterized rows are distinguishable.
5. Valid-login and valid-checkout methods became data-driven (`@DataProvider`) with the same data rows. Invocation count is unchanged (16 before, 16 after).
6. Added `smoke` / `regression` TestNG groups, `-Denv` profiles and a headless option.
7. `BaseTest` is `abstract` and uses `alwaysRun = true` on cleanup so drivers are closed even after configuration failures.

Assertions were **not** added or changed (see findings below).

## 3. Findings you should know about

1. **Failed checkpoints do not fail the build.** `recordCheckpoint(...)` writes a red entry to the Extent report but the TestNG test still passes. Many other tests only call `test.pass("...")` with no assertion. Behavior was preserved per the brief; converting these to real assertions (`Assert.assertTrue(...)` or TestNG `SoftAssert`) is the most valuable next step.
2. **The "invalid checkout" tests are not negative tests as written.** The committed screenshot `checkout_empty_lastname_*.png` shows the order completing ("Thank you for your order!") when the last name is three spaces. SauceDemo accepts whitespace-only values, so the "Error" checkpoint is recorded as failed. To test validation, use empty strings (`""`) and stop after `continueToOverview()`. The original flow (fill, continue, finish) was kept so behavior is unchanged.
3. **Locked-out and faulty users.** `locked_out_user` cannot log in; the test "passes" because nothing is asserted.
4. **Not parallel-safe.** `BaseTest` stores the driver in an instance field and `ExtentManager` is a shared singleton. For parallel runs introduce a `ThreadLocal<WebDriver>` holder and per-thread `ExtentTest`.
5. **No CI pipeline exists.** The `ci` profile (headless) is ready for one, e.g. `mvn -B clean test -Denv=ci`.

## 4. Verification

| Check | Result |
|-------|--------|
| `mvn test-compile` | **Not run.** Maven is not installed in the audit sandbox and Maven Central is unreachable. Please run `mvn clean test-compile` locally. |
| Compilation of all main and test sources with `javac -Xlint:all` (source/target 17) against the real Selenium 4.26.0 classes, with minimal stubs for TestNG, Extent Reports and WebDriverManager | Passed, no errors or warnings. This validates package structure, imports, access rules and every Selenium call. TestNG/Extent/WDM signatures are checked against stubs only. |
| `TestConfig` run-time behavior (defaults, `-Denv=ci`, `-D` override, env-var override, missing profile) | Passed |
| `src/main` contains no TestNG references; no `org.example` references; no `Thread.sleep` outside `SlowMotion` | Passed |
| Browser tests against saucedemo.com | **Not run** (no Chrome or access to the site in the sandbox) |

One bug was caught and fixed by this compile check during the work: a quoting error had stripped the character literals
in `TestConfig.toEnvironmentVariableName`.
