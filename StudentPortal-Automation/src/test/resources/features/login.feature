@regression @login
Feature: Student Portal Login
  As a registered student
  I want to log in to the Student Portal
  So that I can access my academic dashboard

  Background:
    Given the user is on the Student Portal login page

  @smoke
  Scenario: Successful login with valid credentials
    When  the user selects the configured university
    And   the user enters valid credentials
    And   the user clicks the login button
    Then  the user should be redirected to the home dashboard

  @smoke
  Scenario: Login page renders required elements
    Then  the university dropdown should be present

  @negative
  Scenario: Login with invalid credentials shows error
    When  the user selects the configured university
    And   the user enters username "invalid_user@test.com" and password "WrongPassword123"
    And   the user clicks the login button
    Then  the login page should display an error message

  @datadriven
  Scenario Outline: Login with multiple university IDs
    When  the user selects university "<universityId>"
    And   the user enters valid credentials
    And   the user clicks the login button
    Then  the user should be redirected to the home dashboard

    Examples:
      | universityId          |
      | UATU - UAT University |
