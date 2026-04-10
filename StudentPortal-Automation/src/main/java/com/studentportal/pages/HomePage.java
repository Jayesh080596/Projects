package com.studentportal.pages;

import org.openqa.selenium.By;

/**
 * Page Object for the Student Portal home/dashboard screen (post-login).
 */
public class HomePage extends BasePage {

    // ── Locators ──────────────────────────────────────────────────────────────
    private static final By PLACEMENTS_LINK = By.xpath(
        "//a[contains(@href,'featureCode=placements')] | " +
        "//a[contains(@href,'placements')]             | " +
        "//span[contains(translate(text(),'PLACEMENTS','placements'),'placement')]/ancestor::a"
    );

    private static final By DASHBOARD_CONTAINER = By.cssSelector(
        ".dashboard, .home-container, .student-portal-home, #main-content"
    );

    private static final By USER_AVATAR = By.cssSelector(
        ".user-avatar, .profile-icon, .user-menu, [data-testid='user-menu']"
    );

    // ── Page state checks ─────────────────────────────────────────────────────

    public boolean isDashboardDisplayed() {
        String url = getCurrentUrl().toLowerCase();
        boolean notLoginPage = !url.contains("login") && !url.contains("account");
        boolean hasContent   = isPresent(PLACEMENTS_LINK) || isPresent(DASHBOARD_CONTAINER);
        return notLoginPage && hasContent;
    }

    public boolean isPlacementsLinkVisible() {
        return isPresent(PLACEMENTS_LINK);
    }

    // ── Wait helpers ──────────────────────────────────────────────────────────

    public void waitForDashboardLoad() {
        log.info("Waiting for dashboard to load");
        wait.forCondition(d ->
            !d.getCurrentUrl().toLowerCase().contains("login") &&
            !d.getCurrentUrl().toLowerCase().contains("account"),
            "navigation away from login page"
        );
        wait.forPresence(PLACEMENTS_LINK);
        log.info("Dashboard loaded: {}", getCurrentUrl());
    }

    // ── Actions ───────────────────────────────────────────────────────────────

    public PlacementsPage clickPlacements() {
        log.info("Clicking Placements link");
        wait.forClickable(PLACEMENTS_LINK);
        js.scrollIntoView(driver.findElement(PLACEMENTS_LINK));
        click(PLACEMENTS_LINK);
        return new PlacementsPage();
    }

    public String getPlacementsLinkHref() {
        try {
            return driver.findElement(PLACEMENTS_LINK).getAttribute("href");
        } catch (Exception e) {
            return "";
        }
    }
}
