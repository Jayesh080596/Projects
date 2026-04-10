package com.studentportal.hooks;

import com.studentportal.config.ConfigReader;
import com.studentportal.driver.DriverFactory;
import com.studentportal.utils.ScreenshotUtils;
import io.cucumber.java.After;
import io.cucumber.java.AfterStep;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Cucumber lifecycle hooks.
 *
 * <pre>
 * &#64;Before  — launch browser before each scenario
 * &#64;After   — screenshot on failure + quit driver
 * </pre>
 */
public class Hooks {

    private static final Logger log = LogManager.getLogger(Hooks.class);

    // ── Before scenario ───────────────────────────────────────────────────────

    @Before(order = 0)
    public void setUp(Scenario scenario) {
        log.info("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
        log.info("START scenario: {}", scenario.getName());
        log.info("Tags: {}", scenario.getSourceTagNames());
        log.info("Thread: {}", Thread.currentThread().getId());

        DriverFactory.initDriver();
        log.info("Browser ready for scenario: {}", scenario.getName());
    }

    // ── After scenario ────────────────────────────────────────────────────────

    @After(order = 0)
    public void tearDown(Scenario scenario) {
        log.info("END scenario: {} | Status: {}", scenario.getName(), scenario.getStatus());

        if (scenario.isFailed() && ConfigReader.isScreenshotOnFail()) {
            attachScreenshot(scenario);
        }

        DriverFactory.quitDriver();
        log.info("Browser closed for scenario: {}", scenario.getName());
        log.info("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
    }

    // ── Optional: step-level screenshot for debugging ─────────────────────────

    @AfterStep
    public void afterStep(Scenario scenario) {
        // Only attach step screenshots in debug mode (avoids bloating reports)
        if (System.getProperty("stepScreenshots", "false").equals("true") && scenario.isFailed()) {
            attachScreenshot(scenario);
        }
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private void attachScreenshot(Scenario scenario) {
        log.info("Attaching screenshot to scenario: {}", scenario.getName());
        byte[] img = ScreenshotUtils.captureAsBytes();
        if (img.length > 0) {
            scenario.attach(img, "image/png", "Failure Screenshot");
        }
    }
}
