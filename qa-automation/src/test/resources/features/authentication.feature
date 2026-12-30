Feature: User Authentication and Session Management
  As a LabSure user
  I want to securely log in and log out of the LIMS platform
  So that laboratory data is protected by role-based access

  @smoke @bdd
  Scenario: Administrator logs in with valid credentials
    Given the user is on the LabSure login page
    When the user logs in as role "ADMIN"
    Then the user should be redirected to the dashboard with role "ADMIN"

  @bdd
  Scenario: User cannot log in with an invalid password
    Given the user is on the LabSure login page
    When the user enters username "admin" and password "WrongPassword!"
    And submits the login form
    Then an authentication error message should be displayed

  @bdd
  Scenario: Authenticated user logs out safely
    Given the user is logged into LabSure as "REVIEWER"
    When the user signs out of LabSure
    Then the login page should be displayed
