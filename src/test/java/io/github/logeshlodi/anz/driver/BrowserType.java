package io.github.logeshlodi.anz.driver;

import java.util.Locale;

/** The browsers the tests can run on. Selenium Manager downloads the matching driver for each. */
public enum BrowserType {
	CHROME, EDGE, FIREFOX;

	public static BrowserType from(String name) {
		try {
			return valueOf(name.trim().toUpperCase(Locale.ROOT));
		} catch (IllegalArgumentException e) {
			throw new IllegalArgumentException("Unknown browser '" + name + "' (use firefox, chrome or edge)", e);
		}
	}
}
