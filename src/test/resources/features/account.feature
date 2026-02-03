Feature: Account Management
  As a bank customer
  I want to manage my account
  So that I can securely access banking services

  Background:
    Given the database is initialized

  Scenario: Successful user registration
    When I register with username "newuser" password "pass123" and name "New User"
    Then the registration should be successful
    And I should be able to sign in with username "newuser" and password "pass123"

  Scenario: Registration fails with empty username
    When I register with username "" password "pass123" and name "New User"
    Then the registration should fail

  Scenario: Registration fails with mismatched passwords
    When I register with username "newuser" password "pass123" confirm "pass456" and name "New User"
    Then the registration should fail

  Scenario: Registration fails with existing username
    Given a user exists with username "existinguser" and password "pass123"
    When I register with username "existinguser" password "newpass" and name "New User"
    Then the registration should fail

  Scenario: Successful sign in
    Given a user exists with username "testuser" and password "pass123"
    When I sign in with username "testuser" and password "pass123"
    Then the sign in should be successful

  Scenario: Sign in fails with wrong password
    Given a user exists with username "testuser" and password "pass123"
    When I sign in with username "testuser" and password "wrongpass"
    Then the sign in should fail

  Scenario: Sign in fails with non-existent user
    When I sign in with username "nonexistent" and password "pass123"
    Then the sign in should fail

  Scenario: Successful password change
    Given a user exists with username "testuser" and password "oldpass"
    When I change password for user "testuser" from "oldpass" to "newpass"
    Then the password change should be successful
    And I should be able to sign in with username "testuser" and password "newpass"
