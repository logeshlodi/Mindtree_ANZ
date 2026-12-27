package io.github.logeshlodi.anzcalculator.driver;

import org.openqa.selenium.Capabilities;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.remote.RemoteWebDriver;

import io.github.logeshlodi.anzcalculator.config.TestConfig;

/**
 * Factory pattern: the only place that knows how to build a browser. Steps ask for "a driver"
 * and never mention Chrome or Firefox, so switching browser or moving to a Selenium Grid is a
 * setting, not a code change.
 */
public final class DriverFactory {

	private DriverFactory() {
	}

	public static WebDriver create(TestConfig config) {
		Capabilities options = options(config.browser(), config.headless());
		if (config.remoteUrl().isPresent()) {
			// Selenium Grid (for example docker run -p 4444:4444 selenium/standalone-chrome).
			return new RemoteWebDriver(config.remoteUrl().get(), options);
		}
		WebDriver driver = switch (config.browser()) {
			case CHROME -> new ChromeDriver((ChromeOptions) options);
			case EDGE -> new EdgeDriver((EdgeOptions) options);
			case FIREFOX -> new FirefoxDriver((FirefoxOptions) options);
		};
		if (!config.headless()) {
			driver.manage().window().maximize();
		}
		return driver;
	}

	static Capabilities options(BrowserType browser, boolean headless) {
		return switch (browser) {
			case CHROME -> {
				ChromeOptions options = new ChromeOptions();
				if (headless) {
					options.addArguments("--headless=new", "--window-size=1920,1080");
				}
				yield options;
			}
			case EDGE -> {
				EdgeOptions options = new EdgeOptions();
				if (headless) {
					options.addArguments("--headless=new", "--window-size=1920,1080");
				}
				yield options;
			}
			case FIREFOX -> {
				FirefoxOptions options = new FirefoxOptions();
				if (headless) {
					options.addArguments("-headless", "-width=1920", "-height=1080");
				}
				yield options;
			}
		};
	}
}
