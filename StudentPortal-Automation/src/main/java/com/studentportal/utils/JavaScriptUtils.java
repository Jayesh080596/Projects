package com.studentportal.utils;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

/**
 * Utility for JavaScript execution via Selenium.
 */
public class JavaScriptUtils {

    private static final Logger             log = LogManager.getLogger(JavaScriptUtils.class);
    private final        JavascriptExecutor js;

    public JavaScriptUtils(WebDriver driver) {
        this.js = (JavascriptExecutor) driver;
    }

    // ── Core executor ─────────────────────────────────────────────────────────

    @SuppressWarnings("unchecked")
    public <T> T executeScript(String script, Object... args) {
        return (T) js.executeScript(script, args);
    }

    // ── Element interactions ──────────────────────────────────────────────────

    public void click(WebElement element) {
        log.debug("JS click on element");
        js.executeScript("arguments[0].click();", element);
    }

    public void scrollIntoView(WebElement element) {
        js.executeScript("arguments[0].scrollIntoView({block:'center', inline:'nearest'});", element);
    }

    public void scrollToTop() {
        js.executeScript("window.scrollTo(0, 0);");
    }

    public void scrollToBottom() {
        js.executeScript("window.scrollTo(0, document.body.scrollHeight);");
    }

    public void scrollBy(int x, int y) {
        js.executeScript("window.scrollBy(arguments[0], arguments[1]);", x, y);
    }

    public void highlight(WebElement element) {
        String original = element.getAttribute("style");
        js.executeScript(
            "arguments[0].setAttribute('style', 'border: 3px solid red; background: yellow;');",
            element
        );
        try { Thread.sleep(300); } catch (InterruptedException ignored) {}
        js.executeScript("arguments[0].setAttribute('style', arguments[1]);", element, original);
    }

    public void setAttribute(WebElement element, String attribute, String value) {
        js.executeScript("arguments[0].setAttribute(arguments[1], arguments[2]);",
            element, attribute, value);
    }

    public String getAttribute(WebElement element, String attribute) {
        return (String) js.executeScript(
            "return arguments[0].getAttribute(arguments[1]);", element, attribute);
    }

    public void setValue(WebElement element, String value) {
        js.executeScript("arguments[0].value = arguments[1];", element, value);
        js.executeScript(
            "arguments[0].dispatchEvent(new Event('change', {bubbles:true}));", element);
    }

    // ── Page info ─────────────────────────────────────────────────────────────

    public boolean isPageReady() {
        return "complete".equals(js.executeScript("return document.readyState"));
    }

    public long getPageHeight() {
        return (Long) js.executeScript("return document.body.scrollHeight;");
    }

    public Object runAsync(String script, Object... args) {
        return js.executeAsyncScript(script, args);
    }
}
