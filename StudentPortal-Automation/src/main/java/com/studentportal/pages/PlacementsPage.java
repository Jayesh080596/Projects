package com.studentportal.pages;

import com.studentportal.config.ConfigReader;
import org.openqa.selenium.By;

import java.util.Set;

/**
 * Page Object for the Candidate Portal placements redirect.
 * Verifies SSO redirect from Student Portal → Candidate Portal.
 */
public class PlacementsPage extends BasePage {

    // ── Locators (Candidate Portal) ───────────────────────────────────────────
    private static final By PORTAL_CONTAINER = By.cssSelector(
        ".candidate-portal, .cp-dashboard, #root, #app-container"
    );

    // ── Redirect verification ─────────────────────────────────────────────────

    /**
     * Waits for SSO redirect to the Candidate Portal.
     * Handles same-tab redirect and new-tab scenarios.
     */
    public void waitForRedirect() {
        String expectedHost = ConfigReader.getExpectedRedirect();
        int    timeoutSec   = ConfigReader.getRedirectWait();
        log.info("Waiting up to {}s for redirect to '{}'", timeoutSec, expectedHost);

        // Handle new-tab scenario
        try {
            wait.forNewTab(timeoutSec);
            Set<String> handles = driver.getWindowHandles();
            String newTab = handles.stream()
                .filter(h -> !h.equals(driver.getWindowHandle()))
                .findFirst()
                .orElse(null);
            if (newTab != null) {
                driver.switchTo().window(newTab);
                log.info("Switched to new tab");
            }
        } catch (Exception ignored) {
            // same-tab redirect — continue
        }

        wait.forUrlContains(expectedHost, timeoutSec);
        log.info("Redirect confirmed: {}", getCurrentUrl());
    }

    public boolean isRedirectedToExpectedHost() {
        return getCurrentUrl().toLowerCase().contains(
            ConfigReader.getExpectedRedirect().toLowerCase()
        );
    }

    public boolean hasSsoAuthToken() {
        return getCurrentUrl().contains("auth=");
    }

    public String getSsoToken() {
        String url = getCurrentUrl();
        if (!url.contains("auth=")) return "";
        return url.substring(url.indexOf("auth=") + 5).split("&")[0];
    }

    public String getFinalUrl() {
        return getCurrentUrl();
    }
}
