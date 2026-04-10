package com.studentportal.utils;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.FluentWait;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.function.Function;

/**
 * Centralised explicit-wait utilities.
 * All waits use WebDriverWait (no implicit waits).
 */
public class WaitUtils {

    private static final Logger log = LogManager.getLogger(WaitUtils.class);

    private final WebDriver       driver;
    private final WebDriverWait   wait;
    private final int             timeoutSeconds;

    public WaitUtils(WebDriver driver, int timeoutSeconds) {
        this.driver         = driver;
        this.timeoutSeconds = timeoutSeconds;
        this.wait           = new WebDriverWait(driver, Duration.ofSeconds(timeoutSeconds));
    }

    // ── Element waits ──────────────────────────────────────────────────────────

    public WebElement forVisibility(By locator) {
        log.debug("Waiting for visibility: {}", locator);
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    public WebElement forPresence(By locator) {
        log.debug("Waiting for presence: {}", locator);
        return wait.until(ExpectedConditions.presenceOfElementLocated(locator));
    }

    public WebElement forClickable(By locator) {
        log.debug("Waiting for clickable: {}", locator);
        return wait.until(ExpectedConditions.elementToBeClickable(locator));
    }

    public boolean forInvisibility(By locator) {
        log.debug("Waiting for invisibility: {}", locator);
        return wait.until(ExpectedConditions.invisibilityOfElementLocated(locator));
    }

    public WebElement forVisibilityOf(WebElement element) {
        return wait.until(ExpectedConditions.visibilityOf(element));
    }

    // ── URL / page waits ───────────────────────────────────────────────────────

    public void forDocumentReady() {
        wait.until(d -> "complete".equals(
            ((org.openqa.selenium.JavascriptExecutor) d)
                .executeScript("return document.readyState")
        ));
    }

    public void forUrlContains(String fragment) {
        log.debug("Waiting for URL to contain: {}", fragment);
        wait.until(ExpectedConditions.urlContains(fragment));
    }

    public void forUrlContains(String fragment, int customTimeoutSec) {
        new WebDriverWait(driver, Duration.ofSeconds(customTimeoutSec))
            .until(ExpectedConditions.urlContains(fragment));
    }

    public void forTitleContains(String titleFragment) {
        wait.until(ExpectedConditions.titleContains(titleFragment));
    }

    // ── Tab waits ─────────────────────────────────────────────────────────────

    public void forNewTab(int customTimeoutSec) {
        new WebDriverWait(driver, Duration.ofSeconds(customTimeoutSec))
            .until(ExpectedConditions.numberOfWindowsToBe(2));
    }

    // ── Custom condition ──────────────────────────────────────────────────────

    public <T> T forCondition(Function<WebDriver, T> condition, String description) {
        log.debug("Waiting for: {}", description);
        return wait.until(condition::apply);
    }

    // ── Fluent wait (polling) ─────────────────────────────────────────────────

    public <T> T fluent(Function<WebDriver, T> condition, int timeoutSec, int pollMillis) {
        return new FluentWait<>(driver)
            .withTimeout(Duration.ofSeconds(timeoutSec))
            .pollingEvery(Duration.ofMillis(pollMillis))
            .ignoring(Exception.class)
            .until(condition::apply);
    }

    // ── Getters ───────────────────────────────────────────────────────────────

    public int getTimeoutSeconds() { return timeoutSeconds; }
}
