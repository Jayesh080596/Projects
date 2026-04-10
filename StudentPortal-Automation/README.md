# Student Portal — Selenium + Cucumber + Java Automation Framework

Production-ready BDD automation framework for the Student Portal web application.

---

## Tech Stack

| Layer | Technology |
|---|---|
| Language | Java 11 |
| Browser automation | Selenium WebDriver 4.x |
| Driver management | WebDriverManager 5.x |
| BDD framework | Cucumber 7.x |
| Test runner | TestNG 7.x (parallel execution) |
| Reporting | ExtentReports 5 + Cucumber7 Adapter |
| Logging | Log4j2 |
| Build tool | Maven 3.x |

---

## Project Structure

```
studentportal-automation/
├── pom.xml
├── testng.xml
├── src/
│   ├── main/java/com/studentportal/
│   │   ├── config/
│   │   │   └── ConfigReader.java          # Reads config.properties + system props
│   │   ├── driver/
│   │   │   └── DriverFactory.java         # ThreadLocal WebDriver (Chrome/Firefox/Edge)
│   │   ├── listeners/
│   │   │   └── TestNGListener.java        # Suite/test logging
│   │   ├── pages/
│   │   │   ├── BasePage.java              # Shared driver/wait/action helpers
│   │   │   ├── LoginPage.java             # Login screen POM
│   │   │   ├── HomePage.java              # Dashboard POM
│   │   │   └── PlacementsPage.java        # Candidate Portal redirect POM
│   │   └── utils/
│   │       ├── WaitUtils.java             # Explicit waits + fluent waits
│   │       ├── ActionUtils.java           # Hover, drag-drop, keyboard
│   │       ├── JavaScriptUtils.java       # JS executor wrappers
│   │       ├── DropdownUtils.java         # Native <select> + custom dropdowns
│   │       └── ScreenshotUtils.java       # Capture + embed in report
│   └── test/
│       ├── java/com/studentportal/
│       │   ├── hooks/
│       │   │   └── Hooks.java             # Before/After: driver init, screenshot on fail
│       │   ├── runners/
│       │   │   └── TestRunner.java        # CucumberOptions + TestNG DataProvider
│       │   └── stepdefinitions/
│       │       ├── LoginSteps.java
│       │       └── PlacementsSteps.java
│       └── resources/
│           ├── features/
│           │   ├── login.feature
│           │   └── placements.feature
│           ├── config.properties          # Base config
│           ├── log4j2.xml                 # Logging config
│           └── extent.properties          # ExtentReports config
```

---

## Prerequisites

- Java 11+
- Maven 3.8+
- Google Chrome (for default Chrome runs)
- Internet access on first run (WebDriverManager downloads chromedriver)

---

## Configuration

Edit `src/test/resources/config.properties`:

```properties
base.url=https://uatportal.digivarsity.com
username=your_username
password=your_password
university.id=45
expected.redirect=devcandidate.tledtech.com
browser=chrome
headless=false
explicit.wait=20
page.load.timeout=30
redirect.wait=30
```

All keys can be overridden at runtime with `-D` flags (JVM system properties take highest priority).

---

## Running Tests

### Run all tests
```bash
mvn clean test
```

### Run a specific tag
```bash
mvn clean test -Dcucumber.filter.tags="@smoke"
mvn clean test -Dcucumber.filter.tags="@sso"
mvn clean test -Dcucumber.filter.tags="@login and not @negative"
```

### Headless mode
```bash
mvn clean test -Dheadless=true
```

### Different browser
```bash
mvn clean test -Dbrowser=firefox
mvn clean test -Dbrowser=edge
```

### Combine options
```bash
mvn clean test -Dbrowser=chrome -Dheadless=true -Dcucumber.filter.tags="@smoke"
```

### Parallel execution
Parallel mode is enabled by default via `testng.xml` (`thread-count="2"`).
Increase threads:
```bash
mvn clean test -Ddataproviderthreadcount=4
```

---

## Test Reports

After a run, reports are generated in `test-output/`:

| Report | Path |
|---|---|
| ExtentReports HTML | `test-output/extent-reports/SparkReport.html` |
| Cucumber HTML | `test-output/cucumber-reports/cucumber.html` |
| Cucumber JSON | `test-output/cucumber-reports/cucumber.json` |
| Screenshots | `test-output/screenshots/` |
| Logs | `logs/automation.log` |

Open `test-output/extent-reports/SparkReport.html` in a browser for the rich interactive report.

---

## Adding New Tests

1. **Create a feature file** in `src/test/resources/features/`
2. **Add a Page Object** extending `BasePage` in `src/main/java/com/studentportal/pages/`
3. **Add step definitions** in `src/test/java/com/studentportal/stepdefinitions/`
4. No changes needed to the runner — new feature files are picked up automatically

---

## Tag Strategy

| Tag | Purpose |
|---|---|
| `@smoke` | Critical path — run on every build |
| `@regression` | Full regression suite |
| `@login` | Login scenarios only |
| `@placements` | Placements / SSO scenarios |
| `@sso` | SSO token validation |
| `@negative` | Negative / error path tests |
| `@ignore` | Temporarily disabled |

---

## Troubleshooting

**ChromeDriver version mismatch**
WebDriverManager auto-resolves the correct driver. If you are offline, manually place a matching `chromedriver.exe` next to `pom.xml` and set:
```properties
# Not configured by default — set a path here if needed manually
```

**VPN / network errors on step 2**
The portal URL is only reachable on the internal network. Ensure VPN is connected before running.

**University ID not found in dropdown**
Confirm the `university.id` value in `config.properties` matches a numeric ID present in the dropdown (e.g. `45` for NDU).
