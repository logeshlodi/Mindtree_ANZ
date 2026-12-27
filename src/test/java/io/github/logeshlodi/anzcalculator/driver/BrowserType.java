package io.github.logeshlodi.anzcalculator.driver;

import java.util.Locale;

/** The browsers the tests can run on. Selenium Manager downloads the matching driver for each. */
public enum BrowserType {
	CHROME, EDGE, FIREFOX;

	public static BrowserType from(String name) {
		try {
			return valueOf(name.trim().toUpperCase(Locale.ROOT));
		} catch (IllegalArgumentException exception) {
			throw new IllegalArgumentException("Unknown browser '" + name + "' (use firefox, chrome or edge)", exception);
		}
	}
}
