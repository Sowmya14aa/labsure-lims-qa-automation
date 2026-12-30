Feature: Laboratory Reports Access
  As a client viewer
  I want to view approved laboratory reports without modification controls
  So that I can download final certificates safely

  @bdd
  Scenario: Viewer can view reports page without generate button
    Given the user is logged into LabSure as "VIEWER"
    When the user opens the laboratory reports page
    Then the generate report action should not be available
