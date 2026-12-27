package io.github.logeshlodi.anzcalculator.config;

import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.time.Duration;
import java.util.Optional;

import io.github.logeshlodi.anzcalculator.driver.BrowserType;

/**
 * Reads the run settings in one place, so step definitions and page objects never call
 * {@code System.getProperty} themselves.
 *
 * <p>Each setting is looked up as a system property first ({@code -Dbrowser=chrome}), then as an
 * environment variable ({@code BROWSER=chrome}, handy in CI and Docker), then the default.
 * Nothing secret is configured here: the calculator needs no login.
 *
 * @param browser       which browser to start ({@code browser}, default firefox)
 * @param headless      run without a window ({@code headless}, default false)
 * @param startUrl      the calculator page to open (see {@link #startUrl(String, boolean)})
 * @param timeout       how long explicit waits wait ({@code wait.seconds}, default 15)
 * @param remoteUrl     a Selenium Grid address ({@code selenium.remote.url}); empty runs locally
 */
public record TestConfig(BrowserType browser, boolean headless, String startUrl, Duration timeout,
		Optional<URL> remoteUrl) {

	/**
	 * The live calculator page. It can change or block automated browsers, so CI does not depend on it.
	 * December 2026: the old address (.../calculators-tools/much-borrow/) now redirects here.
	 */
	public static final String LIVE_URL = "https://www.anz.com.au/personal/home-loans/calculators-tools/borrowing-power-calculator/";

	/** The bundled practice copy (src/test/resources/practice-site), used by default and in CI. */
	static final String PRACTICE_PAGE = "/practice-site/much-borrow.html";

	public static TestConfig fromEnvironment() {
		return new TestConfig(
				BrowserType.from(setting("browser", "firefox")),
				Boolean.parseBoolean(setting("headless", "false")),
				startUrl(setting("anz.url", ""), Boolean.parseBoolean(setting("anz.live", "false"))),
				Duration.ofSeconds(Long.parseLong(setting("wait.seconds", "15"))),
				remoteUrl(setting("selenium.remote.url", "")));
	}

	/**
	 * The page to open: {@code -Danz.url=...} wins, {@code -Danz.live=true} is the short form for
	 * the live page, otherwise the practice copy from the test classpath.
	 */
	static String startUrl(String explicitUrl, boolean live) {
		if (!explicitUrl.isBlank()) {
			return explicitUrl.trim();
		}
		if (live) {
			return LIVE_URL;
		}
		URL practicePage = TestConfig.class.getResource(PRACTICE_PAGE);
		if (practicePage == null) {
			throw new IllegalStateException("Missing " + PRACTICE_PAGE + " on the test classpath");
		}
		return practicePage.toExternalForm();
	}

	private static Optional<URL> remoteUrl(String value) {
		if (value.isBlank()) {
			return Optional.empty();
		}
		try {
			return Optional.of(new URI(value.trim()).toURL());
		} catch (URISyntaxException | IllegalArgumentException | java.net.MalformedURLException exception) {
			throw new IllegalArgumentException("selenium.remote.url is not a valid URL: " + value, exception);
		}
	}

	/** System property, then environment variable (dots become underscores, upper case), then default. */
	static String setting(String key, String defaultValue) {
		String property = System.getProperty(key);
		if (property != null && !property.isBlank()) {
			return property.trim();
		}
		String environmentValue = System.getenv(key.replace('.', '_').toUpperCase());
		if (environmentValue != null && !environmentValue.isBlank()) {
			return environmentValue.trim();
		}
		return defaultValue;
	}
}
