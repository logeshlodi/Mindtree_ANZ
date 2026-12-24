@calculator
Feature: Home loan borrowing calculator
  As someone thinking about buying a home
  I want an estimate of how much I could borrow
  So that I know my budget before I talk to a lender

  By default these scenarios run against the practice copy of the calculator
  (src/test/resources/practice-site/much-borrow.html), so they pass offline and in CI.
  Run them against the live page with -Danz.live=true.

  Background:
    Given I open the borrowing calculator

  @smoke
  Scenario: A single applicant with full details gets an estimate
    When I enter these details:
      | Application type               | Single          |
      | Number of dependants           | 0               |
      | Property you would like to buy | Home to live in |
      | Annual income                  | 80000           |
      | Annual other income            | 10000           |
      | Monthly living expenses        | 500             |
      | Current home loan repayments   | 0               |
      | Other loan repayments          | 100             |
      | Other commitments              | 0               |
      | Total credit card limits       | 10000           |
    And I work out how much I could borrow
    Then I see an estimate above $0

  Scenario: Start over clears the estimate
    Given I have an estimate for a single applicant earning 80000 a year
    When I click Start over
    Then the estimate shows 0

  Scenario Outline: Too few details show a message instead of an estimate
    When I enter <living expenses> as monthly living expenses only
    And I work out how much I could borrow
    Then I see a message that the details are not enough

    Examples:
      | living expenses |
      | 1               |
      | 2500            |
