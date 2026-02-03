Feature: Saving Account Operations
  As a bank customer
  I want to manage my saving account
  So that I can save money and earn interest

  Background:
    Given the database is initialized

  Scenario: Open a new saving account
    When I open a saving account "SAV001" for customer "John Doe" with ID "user1" and initial deposit "1000.0"
    Then the saving account should be created successfully
    And the saving account "SAV001" should have balance 1000.0

  Scenario: Opening account fails with existing account number
    Given a saving account "SAV001" exists with balance 500.0 for customer "user1"
    When I open a saving account "SAV001" for customer "Jane Doe" with ID "user2" and initial deposit "1000.0"
    Then the saving account creation should fail

  Scenario: Deposit money into saving account
    Given a saving account "SAV001" exists with balance 1000.0 for customer "user1"
    When I deposit 500.0 into saving account "SAV001" for customer "user1"
    Then the saving deposit should be successful
    And the saving account "SAV001" should have balance 1500.0

  Scenario: Withdraw money from saving account
    Given a saving account "SAV001" exists with balance 1000.0 for customer "user1"
    When I withdraw 300.0 from saving account "SAV001" for customer "user1"
    Then the saving withdrawal should be successful
    And the saving account "SAV001" should have balance 700.0

  Scenario: Get saving account number by customer ID
    Given a saving account "SAV001" exists with balance 1000.0 for customer "user1"
    When I look up the saving account for customer "user1"
    Then I should get saving account number "SAV001"

  Scenario: Get saving account balance
    Given a saving account "SAV001" exists with balance 1500.0 for customer "user1"
    When I check the balance of saving account "SAV001"
    Then the saving balance should be 1500.0
