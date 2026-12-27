package io.github.logeshlodi.anzcalculator.driver;

import org.openqa.selenium.WebDriver;

import io.github.logeshlodi.anzcalculator.config.TestConfig;

/**
 * One browser per scenario, shared by every step class of that scenario.
 *
 * <p>Cucumber's PicoContainer creates a new BrowserSession for each scenario and passes it to
 * the constructors of the step and hook classes (dependency injection). That replaces the old
 * {@code WebDriver driver} field in the step class and keeps scenarios isolated, which is what
 * makes parallel runs safe. The browser starts on first use and is closed by
 * {@link io.github.logeshlodi.anzcalculator.hooks.BrowserHooks}.
 */
public class BrowserSession {

	private final TestConfig config = TestConfig.fromEnvironment();
	private WebDriver driver;

	public TestConfig config() {
		return config;
	}

	public WebDriver driver() {
		if (driver == null) {
			driver = DriverFactory.create(config);
		}
		return driver;
	}

	public boolean isStarted() {
		return driver != null;
	}

	public void quit() {
		if (driver != null) {
			try {
				driver.quit();
			} finally {
				driver = null;
			}
		}
	}
}
