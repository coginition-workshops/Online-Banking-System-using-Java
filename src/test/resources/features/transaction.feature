Feature: Transaction Management
  As a bank customer
  I want to record and search transactions
  So that I can track my financial activities

  Background:
    Given the database is initialized

  Scenario: Record a deposit transaction
    When I record a deposit transaction of 500.0 to "Checking" account for customer "user1"
    Then the transaction should be recorded successfully
    And a transaction number should be generated

  Scenario: Record a transfer transaction
    When I record a transfer of 300.0 from "Checking" to "Saving" for customer "user1"
    Then the transaction should be recorded successfully
    And a transaction number should be generated

  Scenario: Search transactions by date range
    Given a transaction exists with number "TXN001" type "Deposit" amount 500.0 on date "2024-06-15"
    And a transaction exists with number "TXN002" type "Withdrawal" amount 200.0 on date "2024-06-16"
    When I search transactions from "2024-06-01" to "2024-06-30"
    Then I should find 2 transactions

  Scenario: Search transactions with no results
    When I search transactions from "2024-01-01" to "2024-01-31"
    Then I should find 0 transactions
