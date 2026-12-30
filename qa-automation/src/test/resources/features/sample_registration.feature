Feature: Laboratory Sample Registration
  As an administrator
  I want to register new laboratory samples with unique IDs
  So that samples can be tracked across the testing lifecycle

  @smoke @bdd
  Scenario: Register a valid laboratory sample
    Given the user is logged into LabSure as "ADMIN"
    When the administrator navigates to sample registration
    And submits a unique sample of type "Water" with priority "HIGH"
    Then the sample should be registered successfully with a generated "LS-" ID

  @bdd
  Scenario: Prevent submission when mandatory fields are missing
    Given the user is logged into LabSure as "ADMIN"
    When the administrator navigates to sample registration
    And submits the registration form with empty fields
    Then a validation error message should be displayed on registration
