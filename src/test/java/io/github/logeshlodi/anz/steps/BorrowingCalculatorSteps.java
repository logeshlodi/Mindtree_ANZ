package io.github.logeshlodi.anz.steps;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Map;

import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.github.logeshlodi.anz.driver.BrowserSession;
import io.github.logeshlodi.anz.pages.ApplicantDetails;
import io.github.logeshlodi.anz.pages.BorrowingCalculatorPage;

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
	public void i_open_the_borrowing_calculator() {
		calculator = new BorrowingCalculatorPage(session.driver(), session.config().timeout())
				.open(session.config().startUrl());
	}

	@When("I enter these details:")
	public void i_enter_these_details(DataTable details) {
		Map<String, String> rows = details.asMap(String.class, String.class);
		calculator.enter(ApplicantDetails.fromTable(rows));
	}

	@Given("I have an estimate for a single applicant earning {int} a year")
	public void i_have_an_estimate_for_a_single_applicant_earning(int annualIncome) {
		calculator.enter(ApplicantDetails.singleEarning(annualIncome)).workOutHowMuchICouldBorrow();
		i_see_an_estimate_above_zero();
	}

	@When("I enter {int} as monthly living expenses only")
	public void i_enter_monthly_living_expenses_only(int dollars) {
		calculator.enterMonthlyLivingExpenses(dollars);
	}

	@When("I work out how much I could borrow")
	public void i_work_out_how_much_i_could_borrow() {
		calculator.workOutHowMuchICouldBorrow();
	}

	@When("I click Start over")
	public void i_click_start_over() {
		calculator.startOver();
	}

	@Then("I see an estimate above $0")
	public void i_see_an_estimate_above_zero() {
		String estimate = calculator.estimate();
		assertTrue(estimate.matches("\\$\\s*[1-9][0-9,]*(\\.[0-9]+)?"),
				() -> "Expected a dollar estimate above $0 but the page shows '" + estimate + "'");
	}

	@Then("the estimate shows {int}")
	public void the_estimate_shows(int dollars) {
		String estimate = calculator.estimate();
		assertEquals(String.valueOf(dollars), estimate.replaceAll("[^0-9]", ""),
				() -> "Estimate on the page: '" + estimate + "'");
	}

	@Then("I see a message that the details are not enough")
	public void i_see_a_message_that_the_details_are_not_enough() {
		assertFalse(calculator.message().isEmpty(), "Expected a message for insufficient details, but it is empty");
		String estimate = calculator.estimate().replaceAll("[^0-9]", "");
		assertTrue(estimate.isEmpty() || estimate.equals("0"),
				() -> "No estimate should be shown with the message, but the page shows '" + calculator.estimate() + "'");
	}
}
