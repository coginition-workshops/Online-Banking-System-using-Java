Feature: Checking Account Operations
  As a bank customer
  I want to manage my checking account
  So that I can deposit and withdraw money

  Background:
    Given the database is initialized

  Scenario: Open a new checking account
    When I open a checking account "CHK001" for customer "John Doe" with ID "user1" and initial deposit "1000.0"
    Then the checking account should be created successfully
    And the checking account "CHK001" should have balance 1000.0

  Scenario: Opening account fails with existing account number
    Given a checking account "CHK001" exists with balance 500.0 for customer "user1"
    When I open a checking account "CHK001" for customer "Jane Doe" with ID "user2" and initial deposit "1000.0"
    Then the checking account creation should fail

  Scenario: Deposit money into checking account
    Given a checking account "CHK001" exists with balance 1000.0 for customer "user1"
    When I deposit 500.0 into checking account "CHK001" for customer "user1"
    Then the deposit should be successful
    And the checking account "CHK001" should have balance 1500.0

  Scenario: Withdraw money from checking account
    Given a checking account "CHK001" exists with balance 1000.0 for customer "user1"
    When I withdraw 300.0 from checking account "CHK001" for customer "user1"
    Then the withdrawal should be successful
    And the checking account "CHK001" should have balance 700.0

  Scenario: Get checking account number by customer ID
    Given a checking account "CHK001" exists with balance 1000.0 for customer "user1"
    When I look up the checking account for customer "user1"
    Then I should get account number "CHK001"

  Scenario: Get checking account balance
    Given a checking account "CHK001" exists with balance 1500.0 for customer "user1"
    When I check the balance of checking account "CHK001"
    Then the balance should be 1500.0
