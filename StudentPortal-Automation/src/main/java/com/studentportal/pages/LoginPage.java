package com.studentportal.pages;

import com.studentportal.config.ConfigReader;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

/**
 * Page Object for the Student Portal login screen.
 * URL: {base.url}/Account/Login
 */
public class LoginPage extends BasePage {

    // ── Locators ──────────────────────────────────────────────────────────────
    private static final By USERNAME_FIELD  = By.id("username");
    private static final By PASSWORD_FIELD  = By.id("password");
    private static final By UNIVERSITY_DDL  = By.id("university");
    private static final By LOGIN_BUTTON    = By.cssSelector("button[type='submit'], input[type='submit']");
    private static final By ERROR_MESSAGE   = By.cssSelector(
        ".alert-danger, .alert-error, .error-message, .validation-error, " +
        ".validation-summary-errors, .field-validation-error, " +
        ".text-danger, .text-error, [class*='error'], [class*='invalid'], " +
        ".toast-error, #error-msg, .login-error, span.error"
    );

    // ── Navigation ────────────────────────────────────────────────────────────

    public void open() {
        navigateTo(ConfigReader.getBaseUrl() + "/Account/Login");
        wait.forPresence(USERNAME_FIELD);
        log.info("Login page opened: {}", getCurrentUrl());
    }

    // ── Page state checks ─────────────────────────────────────────────────────

    public boolean isLoginPageDisplayed() {
        return isPresent(USERNAME_FIELD) && isPresent(PASSWORD_FIELD);
    }

    public boolean isUniversityDropdownPresent() {
        return isPresent(UNIVERSITY_DDL);
    }

    // ── Actions ───────────────────────────────────────────────────────────────

    public void selectUniversity(String universityName) {
        log.info("Selecting university by name: {}", universityName);

        // Wait for AJAX options to populate
        wait.forCondition(d -> {
            int count = d.findElement(UNIVERSITY_DDL).findElements(By.tagName("option")).size();
            return count > 1;
        }, "University dropdown to populate");

        // Match by trimmed visible text (case-insensitive, partial match allowed)
        String selectedValue = js.executeScript(
            "var name = arguments[0].toLowerCase().trim();" +
            "var sel  = document.getElementById('university');" +
            "var opts = sel.options;" +
            "for (var i = 0; i < opts.length; i++) {" +
            "  if (opts[i].text.toLowerCase().trim().indexOf(name) !== -1) {" +
            "    sel.selectedIndex = i;" +
            "    sel.dispatchEvent(new Event('change', { bubbles: true }));" +
            "    sel.dispatchEvent(new Event('input',  { bubbles: true }));" +
            "    return opts[i].text.trim();" +
            "  }" +
            "}" +
            "return null;",
            universityName
        );

        if (selectedValue == null) {
            throw new RuntimeException("University '" + universityName + "' not found in dropdown");
        }
        log.info("University selected: {}", selectedValue);
    }

    public void enterUsername(String username) {
        log.info("Entering username: {}", username);
        WebElement el = wait.forClickable(USERNAME_FIELD);
        el.clear();
        el.sendKeys(username);
    }

    public void enterPassword(String password) {
        log.info("Entering password");
        WebElement el = driver.findElement(PASSWORD_FIELD);
        el.clear();
        el.sendKeys(password);
    }

    public void clickLogin() {
        log.info("Clicking login button");
        click(LOGIN_BUTTON);
    }

    public void submitLoginForm(String username, String password) {
        enterUsername(username);
        enterPassword(password);
        clickLogin();
    }

    // ── Error handling ────────────────────────────────────────────────────────

    public boolean isErrorDisplayed() {
        // 1. Try matching a visible error element
        if (isPresent(ERROR_MESSAGE)) return true;
        // 2. Fallback: page still shows login form + source contains error keywords
        if (isPresent(USERNAME_FIELD)) {
            String src = driver.getPageSource().toLowerCase();
            return src.contains("invalid") || src.contains("incorrect")
                || src.contains("failed")  || src.contains("wrong")
                || src.contains("error");
        }
        return false;
    }

    public String getErrorMessage() {
        if (isPresent(ERROR_MESSAGE)) return getText(ERROR_MESSAGE);
        // Surface the raw page-level error text if no element matched
        String src = driver.getPageSource().toLowerCase();
        for (String kw : new String[]{"invalid", "incorrect", "failed", "wrong"}) {
            if (src.contains(kw)) return "Login failed (keyword found in page: '" + kw + "')";
        }
        return "";
    }
}
