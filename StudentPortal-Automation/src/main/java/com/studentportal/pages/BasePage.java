package com.studentportal.pages;

import com.studentportal.config.ConfigReader;
import com.studentportal.driver.DriverFactory;
import com.studentportal.utils.ActionUtils;
import com.studentportal.utils.JavaScriptUtils;
import com.studentportal.utils.WaitUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

/**
 * Base class for all Page Objects.
 * Provides shared driver access, wait utilities, and common page actions.
 */
public abstract class BasePage {

    protected final Logger       log;
    protected final WebDriver    driver;
    protected final WaitUtils    wait;
    protected final ActionUtils  actions;
    protected final JavaScriptUtils js;

    protected BasePage() {
        this.log     = LogManager.getLogger(getClass());
        this.driver  = DriverFactory.getDriver();
        this.wait    = new WaitUtils(driver, ConfigReader.getExplicitWait());
        this.actions = new ActionUtils(driver);
        this.js      = new JavaScriptUtils(driver);
    }

    // ── Navigation ────────────────────────────────────────────────────────────

    public void navigateTo(String url) {
        log.info("Navigating to: {}", url);
        driver.get(url);
        waitForPageLoad();
    }

    public String getCurrentUrl() { return driver.getCurrentUrl(); }
    public String getPageTitle()  { return driver.getTitle(); }

    // ── Page readiness ────────────────────────────────────────────────────────

    public void waitForPageLoad() {
        wait.forDocumentReady();
    }

    // ── Element helpers ───────────────────────────────────────────────────────

    protected WebElement find(By locator) {
        return wait.forVisibility(locator);
    }

    protected boolean isPresent(By locator) {
        return !driver.findElements(locator).isEmpty();
    }

    protected boolean isDisplayed(By locator) {
        try {
            return driver.findElement(locator).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    protected void type(By locator, String text) {
        WebElement el = wait.forClickable(locator);
        el.clear();
        el.sendKeys(text);
    }

    protected void click(By locator) {
        WebElement el = wait.forClickable(locator);
        try {
            el.click();
        } catch (Exception e) {
            log.warn("Direct click failed — retrying via JS: {}", e.getMessage());
            js.click(el);
        }
    }

    protected String getText(By locator) {
        return find(locator).getText().trim();
    }
}
