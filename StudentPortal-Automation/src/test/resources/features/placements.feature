@regression @placements
Feature: Placements SSO Redirect
  As a logged-in student with placements access
  I want to click the Placements link in the sidebar
  So that I am securely redirected to the Candidate Portal via SSO

  Background:
    Given the user is on the Student Portal login page
    When  the user selects the configured university
    And   the user enters valid credentials
    And   the user clicks the login button
    Then  the user should be redirected to the home dashboard

  @smoke
  Scenario: Placements link is visible on dashboard
    Then  the Placements button should be visible in the sidebar

  @smoke @sso
  Scenario: Clicking Placements redirects to Candidate Portal
    When  the user clicks on the Placements link in the sidebar
    Then  the user should be redirected to the Candidate Portal

  @sso
  Scenario: Candidate Portal URL contains SSO auth token
    When  the user clicks on the Placements link in the sidebar
    Then  the user should be redirected to the Candidate Portal
    And   the SSO auth token should be present in the URL

  @sso
  Scenario: Redirect URL matches expected Candidate Portal domain
    When  the user clicks on the Placements link in the sidebar
    Then  the final URL should contain "devcandidate.tledtech.com"
