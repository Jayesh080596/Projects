package com.studentportal.runners;

import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.CucumberOptions;
import org.testng.annotations.DataProvider;

/**
 * TestNG + Cucumber runner.
 *
 * Run all tests:          mvn test
 * Run a specific tag:     mvn test -Dcucumber.filter.tags="@smoke"
 * Headless Chrome:        mvn test -Dheadless=true
 * Different browser:      mvn test -Dbrowser=firefox
 */
@CucumberOptions(
    features  = "src/test/resources/features",
    glue      = {
        "com.studentportal.hooks",
        "com.studentportal.stepdefinitions"
    },
    tags      = "not @ignore",
    plugin    = {
        "pretty",
        "html:test-output/cucumber-reports/cucumber.html",
        "json:test-output/cucumber-reports/cucumber.json",
        "com.aventstack.extentreports.cucumber.adapter.ExtentCucumberAdapter:"
    },
    monochrome = true,
    publish    = false
)
public class TestRunner extends AbstractTestNGCucumberTests {

    /**
     * Setting parallel=true enables Cucumber scenario-level parallelism via TestNG DataProvider.
     * Controlled by testng.xml thread-count or -Ddataproviderthreadcount=N
     */
    @Override
    @DataProvider(parallel = true)
    public Object[][] scenarios() {
        return super.scenarios();
    }
}
