package io.github.logeshlodi.anzcalculator.pages;

import java.time.Duration;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

/**
 * Page Object for the "How much could I borrow?" calculator.
 *
 * <p>All locators live here, so when the page changes only this class changes, and the step
 * definitions read like the feature file. The locators work on both the live page and the
 * practice copy, because the practice copy keeps the live page's labels, ids and field order.
 *
 * <p>Locator choice, from most to least stable: ids ({@code btnBorrowCalculater}, the page's own
 * spelling), visible label text, and as a last resort position ({@code following::input[2]}),
 * which the live page forces on us because its inputs have generated ids.
 */
public class BorrowingCalculatorPage {

	private static final By COOKIE_BANNER_CLOSE = By.xpath("//button[contains(@class,'cookiebanner__button--close')]");
	private static final By DEPENDANTS = By.xpath("//select[@title='Number of dependants']");
	private static final String EARNINGS_LABEL = "//label[contains(.,'Your annual income (before tax)')]";
	private static final String EXPENSES_LABEL = "//label[contains(.,'Monthly living expenses')]";
	private static final By ANNUAL_INCOME = By.xpath(EARNINGS_LABEL + "/following::input[1]");
	private static final By OTHER_INCOME = By.xpath(EARNINGS_LABEL + "/following::input[2]");
	private static final By LIVING_EXPENSES = By.xpath(EXPENSES_LABEL + "/following::input[1]");
	private static final By HOME_LOAN_REPAYMENTS = By.xpath(EXPENSES_LABEL + "/following::input[2]");
	private static final By OTHER_LOAN_REPAYMENTS = By.xpath(EXPENSES_LABEL + "/following::input[3]");
	private static final By OTHER_COMMITMENTS = By.xpath(EXPENSES_LABEL + "/following::input[4]");
	private static final By CREDIT_CARD_LIMITS = By.xpath(EXPENSES_LABEL + "/following::input[5]");
	private static final By WORK_OUT_BUTTON = By.id("btnBorrowCalculater");
	private static final By ESTIMATE = By.id("borrowResultTextAmount");
	private static final By START_OVER = By.xpath("(//button[contains(.,'Start over')])[1]");
	// The live page counts the estimate up from $0 for about a second, then marks the result
	// aria-live="assertive"; for too few details it marks the error text the same way instead.
	// Those two attributes say the page has finished, so the waits below look for them.
	private static final By ESTIMATE_DONE = By.cssSelector(".borrow__result__text[aria-live='assertive']");
	private static final By MESSAGE = By.cssSelector(".borrow__error__text[aria-live='assertive']");

	private final WebDriver driver;
	private final WebDriverWait wait;

	public BorrowingCalculatorPage(WebDriver driver, Duration timeout) {
		this.driver = driver;
		this.wait = new WebDriverWait(driver, timeout);
	}

	public BorrowingCalculatorPage open(String url) {
		driver.get(url);
		wait.until(ExpectedConditions.elementToBeClickable(WORK_OUT_BUTTON));
		closeCookieBannerIfShown();
		return this;
	}

	/** The live page shows a cookie banner only on some visits, so a missing banner is fine. */
	public BorrowingCalculatorPage closeCookieBannerIfShown() {
		List<WebElement> closeButtons = driver.findElements(COOKIE_BANNER_CLOSE);
		if (!closeButtons.isEmpty() && closeButtons.get(0).isDisplayed()) {
			closeButtons.get(0).click();
		}
		return this;
	}

	/** Fluent: every action returns the page, so a test can chain them. */
	public BorrowingCalculatorPage enter(ApplicantDetails details) {
		chooseOption(details.applicationType());
		selectDependants(details.dependants());
		chooseOption(details.propertyType());
		type(ANNUAL_INCOME, details.annualIncome());
		type(OTHER_INCOME, details.otherAnnualIncome());
		type(LIVING_EXPENSES, details.monthlyLivingExpenses());
		type(HOME_LOAN_REPAYMENTS, details.homeLoanRepayments());
		type(OTHER_LOAN_REPAYMENTS, details.otherLoanRepayments());
		type(OTHER_COMMITMENTS, details.otherCommitments());
		type(CREDIT_CARD_LIMITS, details.creditCardLimits());
		return this;
	}

	public BorrowingCalculatorPage enterMonthlyLivingExpenses(int dollars) {
		type(LIVING_EXPENSES, dollars);
		return this;
	}

	/**
	 * Clicks the button and waits until the page has finished: the estimate has stopped counting
	 * up, or the message is shown. No fixed sleep.
	 *
	 * <p>Changed December 2026: this used to wait only for a non-empty estimate. The live page
	 * shows "$0" before and during the count-up, so the wait ended at once, and Start over was
	 * clicked mid-animation; the animation then wrote the estimate back ("$29,979" in the failed
	 * live run). Waiting for the finished state fixes that.
	 */
	public BorrowingCalculatorPage workOutHowMuchICouldBorrow() {
		driver.findElement(WORK_OUT_BUTTON).click();
		wait.until(browser -> !browser.findElements(ESTIMATE_DONE).isEmpty() || !browser.findElements(MESSAGE).isEmpty());
		return this;
	}

	public BorrowingCalculatorPage startOver() {
		driver.findElement(START_OVER).click();
		return this;
	}

	/** The estimate as the page shows it, for example "$480,000". */
	public String estimate() {
		return textOf(driver.findElement(ESTIMATE));
	}

	/** The message shown when the details are not enough for an estimate (empty when there is none). */
	public String message() {
		return textOf(wait.until(ExpectedConditions.visibilityOfElementLocated(MESSAGE)));
	}

	private void chooseOption(String visibleLabel) {
		driver.findElement(By.xpath("//label[contains(.," + xpathLiteral(visibleLabel) + ")]")).click();
	}

	/** Selects by the text the person sees; the 2022 version always picked the first option. */
	private void selectDependants(String dependants) {
		new Select(driver.findElement(DEPENDANTS)).selectByVisibleText(dependants);
	}

	/**
	 * Clears the field and types the amount. The 2022 version typed "/80000/"; the page drops
	 * the slashes, but clear() plus the plain number says what is meant.
	 */
	private void type(By field, int dollars) {
		WebElement input = driver.findElement(field);
		input.clear();
		input.sendKeys(String.valueOf(dollars));
	}

	/** Reads text even while the element is hidden, where getText() would return "". */
	private static String textOf(WebElement element) {
		String text = element.getDomProperty("textContent");
		return text == null ? "" : text.trim();
	}

	/** Quotes a value for XPath, so a label with an apostrophe does not break the locator. */
	static String xpathLiteral(String value) {
		if (!value.contains("'")) {
			return "'" + value + "'";
		}
		if (!value.contains("\"")) {
			return "\"" + value + "\"";
		}
		return "concat('" + value.replace("'", "',\"'\",'") + "')";
	}
}
