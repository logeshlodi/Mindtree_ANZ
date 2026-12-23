package stepDefinitions;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.nio.file.Path;
import java.time.Duration;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import io.cucumber.java.After;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.When;

public class ANZSteps {

	/** The live calculator page that the feature file names. */
	public static final String LIVE_URL = "https://www.anz.com.au/personal/home-loans/calculators-tools/much-borrow/";

	/** The local practice copy (same labels, ids and field order), used by default and in CI. */
	public static final Path LOCAL_PAGE = Path.of("localSite", "much-borrow.html");

	WebDriver driver;

	/**
	 * The page to open: -Danz.url=... wins (for example the live page,
	 * -Danz.url=https://www.anz.com.au/personal/home-loans/calculators-tools/much-borrow/),
	 * -Danz.live=true is a short form for the live page, otherwise the local practice copy.
	 */
	static String startUrl() {
		String url = System.getProperty("anz.url", "").trim();
		if (!url.isEmpty()) {
			return url;
		}
		if (Boolean.getBoolean("anz.live")) {
			return LIVE_URL;
		}
		return LOCAL_PAGE.toAbsolutePath().toUri().toString();
	}

	/** -Dbrowser=firefox (default, as on the laptop), chrome or edge; -Dheadless=true for CI. */
	static WebDriver newDriver() {
		String browser = System.getProperty("browser", "firefox").trim().toLowerCase();
		boolean headless = Boolean.getBoolean("headless");
		switch (browser) {
		case "chrome": {
			ChromeOptions options = new ChromeOptions();
			if (headless) {
				options.addArguments("--headless=new", "--window-size=1920,1080");
			}
			return new ChromeDriver(options);
		}
		case "edge": {
			EdgeOptions options = new EdgeOptions();
			if (headless) {
				options.addArguments("--headless=new", "--window-size=1920,1080");
			}
			return new EdgeDriver(options);
		}
		case "firefox": {
			FirefoxOptions options = new FirefoxOptions();
			if (headless) {
				options.addArguments("-headless", "-width=1920", "-height=1080");
			}
			return new FirefoxDriver(options);
		}
		default:
			throw new IllegalArgumentException("Unknown -Dbrowser=" + browser + " (use firefox, chrome or edge)");
		}
	}

	private WebDriverWait waitUpTo(int seconds) {
		return new WebDriverWait(driver, Duration.ofSeconds(seconds));
	}

	/** Reads the text even while the element is hidden (getText() would return ""). */
	private static String textOf(WebElement element) {
		String text = element.getDomProperty("textContent");
		return text == null ? "" : text.trim();
	}

	@Given("^User is entering data in https:\\/\\/www.anz.com.au\\/personal\\/home-loans\\/calculators-tools\\/much-borrow\\/$")
	public void user_is_entering_data_in_https_www_anz_com_au_personal_home_loans_calculators_tools_much_borrow() {
		String url = startUrl();
		System.out.println("Opening the borrowing calculator: " + url);
		driver= newDriver();
		driver.manage().window().maximize();
		driver.get(url);
	}

	@After
	public void closeBrowser() {
		// Closes the browser also when a step failed before the last step's driver.quit().
		if (driver != null) {
			driver.quit();
			driver = null;
		}
	}

	@When("Click {string} in Application type under Your Details")
	public void click_in_Application_type_under_Your_Details(String string) {
		// The cookie banner is not always shown (the Dec 2026 laptop run failed here with
		// NoSuchElementException), so close it only when it is on the page.
		List<WebElement> cookieBanner = driver.findElements(By.xpath("//button[contains(@class,'cookiebanner__button--close icon icon_cross')]"));
		if (!cookieBanner.isEmpty()) {
			cookieBanner.get(0).click();
		}
	    WebElement applicationType = driver.findElement(By.xpath("//label[contains(.,\""+string+"\")]"));
	    applicationType.click();
	}

	@When("Select Number of dependants as {string}")
	public void select_Number_of_dependants_as(String string) {
		Select dependants = new Select(driver.findElement(By.xpath("//select[@title='Number of dependants']")));
		dependants.selectByIndex(0);
		assertEquals("Number of dependants", string, dependants.getFirstSelectedOption().getText().trim());
	}

	@When("Click {string} in Property you would like to buy")
	public void click_in_Property_you_would_like_to_buy(String string) {
		WebElement propertyBuy = driver.findElement(By.xpath("//label[contains(.,\""+string+"\")]"));
		propertyBuy.click();
	}

	@When("Enter {int} under annual income")
	public void enter_under_annual_income(Integer int1) {
		WebElement annualIncome = driver.findElement(By.xpath("//label[contains(.,'Your annual income (before tax)')]/following::input[1]"));
		annualIncome.sendKeys("/"+int1+"/");
	}

	@When("Enter {int} under annual other income")
	public void enter_under_annual_other_income(Integer int1) {
		WebElement otherIncome = driver.findElement(By.xpath("//label[contains(.,'Your annual income (before tax)')]/following::input[2]"));
		otherIncome.sendKeys("/"+int1+"/");	   
	}

	@When("Enter {int} under living expenses")
	public void enter_under_living_expenses(Integer int1) {
		WebElement livingExpenses = driver.findElement(By.xpath("//label[contains(.,'Monthly living expenses')]/following::input[1]"));
		livingExpenses.sendKeys("/"+int1+"/");	   	   
	}

	@When("Enter {int} under current home loan repayments")
	public void enter_under_current_home_loan_repayments(Integer int1) {
		WebElement loanRepayment = driver.findElement(By.xpath("//label[contains(.,'Monthly living expenses')]/following::input[2]"));
		loanRepayment.sendKeys("/"+int1+"/");	   	   	    
	}

	@When("Enter {int} under other loan repayments")
	public void enter_under_other_loan_repayments(Integer int1) {
		WebElement otherRepayment = driver.findElement(By.xpath("//label[contains(.,'Monthly living expenses')]/following::input[3]"));
		otherRepayment.sendKeys("/"+int1+"/");	   
	}

	@When("Enter {int} under other commitments")
	public void enter_under_other_commitments(Integer int1) {
		WebElement otherCommitments = driver.findElement(By.xpath("//label[contains(.,'Monthly living expenses')]/following::input[4]"));
		otherCommitments.sendKeys("/"+int1+"/");	   
	}

	@When("Enter {int} under total credit card limits")
	public void enter_under_total_credit_card_limits(Integer int1) {
		WebElement creditLimits = driver.findElement(By.xpath("//label[contains(.,'Monthly living expenses')]/following::input[5]"));
		creditLimits.sendKeys("/"+int1+"/");	
	}

	@When("Click Work out how much I could borrow")
	public void click_Work_out_how_much_I_could_borrow() {
		WebElement creditLimits = driver.findElement(By.id("btnBorrowCalculater"));
		creditLimits.click();
		// Waits for the estimate or the message instead of a fixed 3 second sleep.
		waitUpTo(15).until(d -> !textOf(d.findElement(By.id("borrowResultTextAmount"))).isEmpty()
				|| !textOf(d.findElement(By.xpath("//div[contains(@aria-live,'assertive')]"))).isEmpty());
	}

	@Then("Validate the borrowing estimate outcomes")
	public void validate_the_borrowing_estimate_outcomes() {
		WebElement borrowResultTextAmount = driver.findElement(By.id("borrowResultTextAmount"));
		String result= textOf(borrowResultTextAmount);
		System.out.println("We estimate you could borrow : "+result);
		assertTrue("Expected a dollar estimate above $0 but got '" + result + "'",
				result.matches("\\$\\s*[1-9][0-9,]*(\\.[0-9]+)?"));
	}

	@When("Click Start over button")
	public void click_Start_over_button() {
		WebElement clickStartOver = driver.findElement(By.xpath("(//button[contains(.,'Start over')])[1]"));
		clickStartOver.click();
	}

	@Then("Validate the borrowing estimate outcomes as {string}")
	public void validate_the_borrowing_estimate_outcomes_as(String string) {
		WebElement borrowResultTextAmount = driver.findElement(By.id("borrowResultTextAmount"));
		String result= textOf(borrowResultTextAmount);
		System.out.println("We estimate you could borrow : "+result);
		assertEquals("Estimate after Start over ('" + result + "')", string, result.replaceAll("[^0-9]", ""));
	}
	
	@When("Enter {int} under living expenses field")
	public void enter_under_living_expenses_field(Integer int1) {
		WebElement livingExpenses = driver.findElement(By.xpath("//label[contains(.,'Monthly living expenses')]/following::input[1]"));
		livingExpenses.sendKeys("/"+int1+"/");	   
	}
	
	@When("Click Work out how much I could borrow if living expenses is {int}")
	public void click_Work_out_how_much_I_could_borrow_if_living_expenses_is(Integer int1) {
		WebElement creditLimits = driver.findElement(By.id("btnBorrowCalculater"));
		creditLimits.click();
		// Waits for the estimate or the message instead of a fixed 3 second sleep.
		waitUpTo(15).until(d -> !textOf(d.findElement(By.id("borrowResultTextAmount"))).isEmpty()
				|| !textOf(d.findElement(By.xpath("//div[contains(@aria-live,'assertive')]"))).isEmpty());
	}

	@Then("Validate the borrowing estimate outcome message")
	public void validate_the_borrowing_estimate_outcome_message() {
		WebElement borrowResultAssertion = waitUpTo(15).until(ExpectedConditions.visibilityOfElementLocated(
				By.xpath("//div[contains(@aria-live,'assertive')]")));
		String result= textOf(borrowResultAssertion);
		System.out.println("Displaying Message is : "+result);
		assertFalse("Expected a message for insufficient details, but the message area is empty", result.isEmpty());
		driver.quit();
		driver = null;
	}


}
