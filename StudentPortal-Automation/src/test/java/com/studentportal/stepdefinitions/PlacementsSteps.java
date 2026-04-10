package com.studentportal.stepdefinitions;

import com.studentportal.config.ConfigReader;
import com.studentportal.pages.HomePage;
import com.studentportal.pages.PlacementsPage;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.Assert;

/**
 * Step definitions for Placements SSO redirect feature.
 */
public class PlacementsSteps {

    private static final Logger log = LogManager.getLogger(PlacementsSteps.class);

    private final HomePage      homePage      = new HomePage();
    private       PlacementsPage placementsPage;

    // ── When ──────────────────────────────────────────────────────────────────

    @When("the user clicks on the Placements link in the sidebar")
    public void theUserClicksOnThePlacementsLink() {
        Assert.assertTrue(homePage.isPlacementsLinkVisible(),
            "Placements link was not visible in the sidebar.\n" +
            "Check: PlacementInterest=1 for this student | gen_menu active placements entry");

        log.info("Placements link href: {}", homePage.getPlacementsLinkHref());
        placementsPage = homePage.clickPlacements();
    }

    @And("the Placements button should be visible in the sidebar")
    public void thePlacementsButtonShouldBeVisibleInTheSidebar() {
        Assert.assertTrue(homePage.isPlacementsLinkVisible(),
            "Placements link was not found in the sidebar");
        log.info("Placements link is visible");
    }

    // ── Then ──────────────────────────────────────────────────────────────────

    @Then("the user should be redirected to the Candidate Portal")
    public void theUserShouldBeRedirectedToCandidatePortal() {
        if (placementsPage == null) placementsPage = new PlacementsPage();
        placementsPage.waitForRedirect();

        Assert.assertTrue(placementsPage.isRedirectedToExpectedHost(),
            "Expected redirect to '" + ConfigReader.getExpectedRedirect() +
            "' but final URL was: " + placementsPage.getFinalUrl());

        log.info("Candidate Portal redirect confirmed: {}", placementsPage.getFinalUrl());
    }

    @Then("the SSO auth token should be present in the URL")
    public void theSsoAuthTokenShouldBePresentInTheUrl() {
        if (placementsPage == null) placementsPage = new PlacementsPage();

        Assert.assertTrue(placementsPage.hasSsoAuthToken(),
            "SSO auth token ('auth=') not found in URL: " + placementsPage.getFinalUrl());

        String token = placementsPage.getSsoToken();
        log.info("SSO token (first 40 chars): {}…", token.substring(0, Math.min(40, token.length())));
    }

    @Then("the final URL should contain {string}")
    public void theFinalUrlShouldContain(String expectedFragment) {
        if (placementsPage == null) placementsPage = new PlacementsPage();

        Assert.assertTrue(
            placementsPage.getFinalUrl().toLowerCase().contains(expectedFragment.toLowerCase()),
            "Expected URL to contain '" + expectedFragment +
            "' but was: " + placementsPage.getFinalUrl()
        );
    }
}
