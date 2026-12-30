Feature: Role-Based Access Control and Sample Assignment
  As a quality manager
  I want unauthorized roles blocked from administrative workflows
  So that laboratory integrity is maintained

  @bdd
  Scenario: Viewer cannot access sample registration
    Given the user is logged into LabSure as "VIEWER"
    When the viewer attempts to open the sample registration page directly
    Then an access restricted warning should be displayed
