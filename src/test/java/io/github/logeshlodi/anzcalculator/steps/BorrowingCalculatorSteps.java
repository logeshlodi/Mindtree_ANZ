package io.github.logeshlodi.anzcalculator.steps;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Map;

import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.github.logeshlodi.anzcalculator.driver.BrowserSession;
import io.github.logeshlodi.anzcalculator.pages.ApplicantDetails;
import io.github.logeshlodi.anzcalculator.pages.BorrowingCalculatorPage;

/**
 * Step definitions: thin glue between the feature file and the page object. They hold no
 * locators and no waits; they say what to do and what to check.
 */
public class BorrowingCalculatorSteps {

	private final BrowserSession session;
	private BorrowingCalculatorPage calculator;

	/** PicoContainer passes in the scenario's BrowserSession (dependency injection). */
	public BorrowingCalculatorSteps(BrowserSession session) {
		this.session = session;
	}

	@Given("I open the borrowing calculator")
	public void openBorrowingCalculator() {
		calculator = new BorrowingCalculatorPage(session.driver(), session.config().timeout())
				.open(session.config().startUrl());
	}

	@When("I enter these details:")
	public void enterTheseDetails(DataTable details) {
		Map<String, String> rows = details.asMap(String.class, String.class);
		calculator.enter(ApplicantDetails.fromTable(rows));
	}

	@Given("I have an estimate for a single applicant earning {int} a year")
	public void haveEstimateForSingleApplicantEarning(int annualIncome) {
		calculator.enter(ApplicantDetails.singleEarning(annualIncome)).workOutHowMuchICouldBorrow();
		seeEstimateAboveZero();
	}

	@When("I enter {int} as monthly living expenses only")
	public void enterMonthlyLivingExpensesOnly(int dollars) {
		calculator.enterMonthlyLivingExpenses(dollars);
	}

	@When("I work out how much I could borrow")
	public void workOutHowMuchICouldBorrow() {
		calculator.workOutHowMuchICouldBorrow();
	}

	@When("I click Start over")
	public void clickStartOver() {
		calculator.startOver();
	}

	@Then("I see an estimate above $0")
	public void seeEstimateAboveZero() {
		String estimate = calculator.estimate();
		assertTrue(estimate.matches("\\$\\s*[1-9][0-9,]*(\\.[0-9]+)?"),
				() -> "Expected a dollar estimate above $0 but the page shows '" + estimate + "'");
	}

	@Then("the estimate shows {int}")
	public void estimateShows(int dollars) {
		String estimate = calculator.estimate();
		assertEquals(String.valueOf(dollars), estimate.replaceAll("[^0-9]", ""),
				() -> "Estimate on the page: '" + estimate + "'");
	}

	@Then("I see a message that the details are not enough")
	public void seeMessageThatDetailsAreNotEnough() {
		assertFalse(calculator.message().isEmpty(), "Expected a message for insufficient details, but it is empty");
		String estimate = calculator.estimate().replaceAll("[^0-9]", "");
		assertTrue(estimate.isEmpty() || estimate.equals("0"),
				() -> "No estimate should be shown with the message, but the page shows '" + calculator.estimate() + "'");
	}
}
