package com.studentportal.driver;

import com.studentportal.config.ConfigReader;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;

import java.time.Duration;

/**
 * Thread-safe WebDriver factory using ThreadLocal.
 * Supports Chrome, Firefox, and Edge with optional headless mode.
 */
public final class DriverFactory {

    private static final Logger log = LogManager.getLogger(DriverFactory.class);

    /** One WebDriver instance per thread — safe for parallel execution. */
    private static final ThreadLocal<WebDriver> driverHolder = new ThreadLocal<>();

    private DriverFactory() {}

    // ── Public API ────────────────────────────────────────────────────────────

    public static WebDriver getDriver() {
        WebDriver driver = driverHolder.get();
        if (driver == null) {
            throw new IllegalStateException("WebDriver not initialised — call initDriver() first");
        }
        return driver;
    }

    public static WebDriver initDriver() {
        String browser  = ConfigReader.getBrowser().toLowerCase();
        boolean headless = ConfigReader.isHeadless();

        log.info("Initialising '{}' driver | headless={} | thread={}", browser, headless,
                Thread.currentThread().getId());

        WebDriver driver = switch (browser) {
            case "firefox" -> createFirefox(headless);
            case "edge"    -> createEdge(headless);
            default        -> createChrome(headless);
        };

        driver.manage().timeouts()
              .pageLoadTimeout(Duration.ofSeconds(ConfigReader.getPageLoadTimeout()))
              .implicitlyWait(Duration.ofSeconds(0)); // explicit waits only
        driver.manage().window().maximize();

        driverHolder.set(driver);
        log.info("WebDriver ready for thread {}", Thread.currentThread().getId());
        return driver;
    }

    public static void quitDriver() {
        WebDriver driver = driverHolder.get();
        if (driver != null) {
            log.info("Quitting driver for thread {}", Thread.currentThread().getId());
            try { driver.quit(); } catch (Exception ignored) {}
            driverHolder.remove();
        }
    }

    public static boolean isDriverAlive() {
        try {
            WebDriver d = driverHolder.get();
            return d != null && d.getWindowHandles() != null;
        } catch (Exception e) {
            return false;
        }
    }

    // ── Browser creators ──────────────────────────────────────────────────────

    private static WebDriver createChrome(boolean headless) {
        WebDriverManager.chromedriver().setup();
        ChromeOptions opts = new ChromeOptions();
        opts.addArguments(
            "--start-maximized",
            "--disable-notifications",
            "--disable-popup-blocking",
            "--no-sandbox",
            "--disable-dev-shm-usage",
            "--disable-gpu",
            "--remote-debugging-port=0",
            "--log-level=3"
        );
        opts.setExperimentalOption("excludeSwitches",
                new String[]{"enable-logging", "enable-automation"});
        opts.setExperimentalOption("useAutomationExtension", false);
        if (headless) opts.addArguments("--headless=new", "--window-size=1920,1080");
        return new ChromeDriver(opts);
    }

    private static WebDriver createFirefox(boolean headless) {
        WebDriverManager.firefoxdriver().setup();
        FirefoxOptions opts = new FirefoxOptions();
        opts.addPreference("dom.webnotifications.enabled", false);
        if (headless) opts.addArguments("--headless");
        return new FirefoxDriver(opts);
    }

    private static WebDriver createEdge(boolean headless) {
        WebDriverManager.edgedriver().setup();
        EdgeOptions opts = new EdgeOptions();
        opts.addArguments("--start-maximized", "--disable-notifications");
        if (headless) opts.addArguments("--headless=new", "--window-size=1920,1080");
        return new EdgeDriver(opts);
    }
}
