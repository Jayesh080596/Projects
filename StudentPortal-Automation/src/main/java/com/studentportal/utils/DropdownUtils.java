package com.studentportal.utils;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.Select;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Utility for interacting with both native {@code <select>} and custom dropdowns.
 */
public class DropdownUtils {

    private static final Logger log = LogManager.getLogger(DropdownUtils.class);

    private final WebDriver        driver;
    private final WaitUtils        wait;
    private final JavaScriptUtils  js;

    public DropdownUtils(WebDriver driver, WaitUtils wait, JavaScriptUtils js) {
        this.driver = driver;
        this.wait   = wait;
        this.js     = js;
    }

    // ── Native <select> ───────────────────────────────────────────────────────

    public void selectByVisibleText(By locator, String text) {
        log.info("Selecting '{}' by visible text from: {}", text, locator);
        new Select(wait.forPresence(locator)).selectByVisibleText(text);
    }

    public void selectByValue(By locator, String value) {
        log.info("Selecting value='{}' from: {}", value, locator);
        new Select(wait.forPresence(locator)).selectByValue(value);
    }

    public void selectByIndex(By locator, int index) {
        log.info("Selecting index={} from: {}", index, locator);
        new Select(wait.forPresence(locator)).selectByIndex(index);
    }

    public String getSelectedText(By locator) {
        return new Select(wait.forPresence(locator)).getFirstSelectedOption().getText().trim();
    }

    public List<String> getAllOptions(By locator) {
        return new Select(wait.forPresence(locator)).getOptions()
               .stream()
               .map(o -> o.getText().trim())
               .collect(Collectors.toList());
    }

    public int getOptionCount(By locator) {
        return new Select(wait.forPresence(locator)).getOptions().size();
    }

    public boolean isOptionPresent(By locator, String optionText) {
        return getAllOptions(locator).stream()
               .anyMatch(o -> o.equalsIgnoreCase(optionText));
    }

    // ── Custom dropdown (ul/li style) ─────────────────────────────────────────

    public void selectFromCustomDropdown(By trigger, By optionsList, String optionText) {
        log.info("Selecting '{}' from custom dropdown", optionText);
        wait.forClickable(trigger).click();
        wait.forVisibility(optionsList);

        driver.findElements(optionsList).stream()
              .filter(el -> el.getText().trim().equalsIgnoreCase(optionText))
              .findFirst()
              .orElseThrow(() -> new RuntimeException("Option not found: " + optionText))
              .click();
    }

    // ── JS-backed select (for AJAX-loaded options) ────────────────────────────

    public String selectByValueViaJs(WebElement selectEl, String value) {
        return js.executeScript(
            "var sel = arguments[0]; var v = arguments[1];" +
            "var opt = sel.querySelector('option[value^=\"'+v+',\"], option[value=\"'+v+'\"]');" +
            "if (!opt) return null;" +
            "sel.value = opt.value;" +
            "sel.dispatchEvent(new Event('change',{bubbles:true}));" +
            "return opt.text.trim();",
            selectEl, value
        );
    }
}
