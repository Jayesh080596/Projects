package com.studentportal.stepdefinitions;

import com.studentportal.config.ConfigReader;
import com.studentportal.pages.HomePage;
import com.studentportal.pages.LoginPage;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.Assert;

/**
 * Step definitions for Login feature.
 */
public class LoginSteps {

    private static final Logger log = LogManager.getLogger(LoginSteps.class);

    private final LoginPage loginPage = new LoginPage();
    private final HomePage  homePage  = new HomePage();

    // ── Given ─────────────────────────────────────────────────────────────────

    @Given("the user is on the Student Portal login page")
    public void theUserIsOnTheLoginPage() {
        loginPage.open();
        Assert.assertTrue(loginPage.isLoginPageDisplayed(),
            "Login page was not displayed after navigation");
        log.info("Login page confirmed");
    }

    // ── When ──────────────────────────────────────────────────────────────────

    @When("the user selects university {string}")
    public void theUserSelectsUniversity(String universityName) {
        loginPage.selectUniversity(universityName);
    }

    @When("the user selects the configured university")
    public void theUserSelectsTheConfiguredUniversity() {
        loginPage.selectUniversity(ConfigReader.getUniversityName());
    }

    @And("the user enters valid credentials")
    public void theUserEntersValidCredentials() {
        loginPage.enterUsername(ConfigReader.getUsername());
        loginPage.enterPassword(ConfigReader.getPassword());
    }

    @And("the user enters username {string} and password {string}")
    public void theUserEntersCredentials(String username, String password) {
        loginPage.enterUsername(username);
        loginPage.enterPassword(password);
    }

    @And("the user clicks the login button")
    public void theUserClicksLoginButton() {
        loginPage.clickLogin();
    }

    // ── Then ──────────────────────────────────────────────────────────────────

    @Then("the user should be redirected to the home dashboard")
    public void theUserShouldBeRedirectedToHomeDashboard() {
        homePage.waitForDashboardLoad();
        Assert.assertTrue(homePage.isDashboardDisplayed(),
            "Home dashboard was not displayed after login. Current URL: "
                + homePage.getCurrentUrl());
        log.info("Home dashboard confirmed");
    }

    @Then("the login page should display an error message")
    public void theLoginPageShouldDisplayAnErrorMessage() {
        Assert.assertTrue(loginPage.isErrorDisplayed(),
            "Expected an error message on the login page but none was found");
        log.info("Error message: {}", loginPage.getErrorMessage());
    }

    @Then("the university dropdown should be present")
    public void theUniversityDropdownShouldBePresent() {
        Assert.assertTrue(loginPage.isUniversityDropdownPresent(),
            "University dropdown was not found on the login page");
    }
}
