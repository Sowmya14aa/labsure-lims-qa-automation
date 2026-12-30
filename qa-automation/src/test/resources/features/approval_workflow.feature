Feature: Laboratory Result Submission and Approval Workflow
  As a laboratory reviewer
  I want to enforce mandatory rejection reasons and segregation of duties
  So that unverified test results cannot be released

  @bdd
  Scenario: Technician cannot see administrative user management controls
    Given the user is logged into LabSure as "TECHNICIAN"
    Then the user should be redirected to the dashboard with role "TECHNICIAN"
    And the administrative user management link should not be visible
