package io.github.logeshlodi.anz.hooks;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriverException;

import io.cucumber.java.After;
import io.cucumber.java.Scenario;
import io.github.logeshlodi.anz.driver.BrowserSession;

/**
 * Runs after every scenario, passed or failed: attaches a screenshot to the report when the
 * scenario failed, then closes the browser. The old code quit the browser inside the last step,
 * so a failure earlier in the scenario left the browser open.
 */
public class BrowserHooks {

	private final BrowserSession session;

	public BrowserHooks(BrowserSession session) {
		this.session = session;
	}

	@After
	public void screenshotOnFailureAndQuit(Scenario scenario) {
		if (!session.isStarted()) {
			return;
		}
		try {
			if (scenario.isFailed() && session.driver() instanceof TakesScreenshot camera) {
				scenario.attach(camera.getScreenshotAs(OutputType.BYTES), "image/png", "page when the scenario failed");
			}
		} catch (WebDriverException e) {
			scenario.log("Could not take a screenshot: " + e.getMessage());
		} finally {
			session.quit();
		}
	}
}
