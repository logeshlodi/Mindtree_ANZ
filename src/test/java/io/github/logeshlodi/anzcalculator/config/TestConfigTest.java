package io.github.logeshlodi.anzcalculator.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import io.github.logeshlodi.anzcalculator.driver.BrowserType;

/** Checks which page and browser a run uses, without starting a browser. */
class TestConfigTest {

	@Test
	void usesThePracticeCopyByDefault() {
		String url = TestConfig.startUrl("", false);
		assertTrue(url.startsWith("file:") && url.endsWith("/practice-site/much-borrow.html"), url);
	}

	@Test
	void liveSwitchOpensTheLivePage() {
		assertEquals(TestConfig.LIVE_URL, TestConfig.startUrl("", true));
	}

	@Test
	void anExplicitUrlWinsOverTheLiveSwitch() {
		assertEquals("https://example.org/calculator", TestConfig.startUrl(" https://example.org/calculator ", true));
	}

	@Test
	void browserNamesAreCaseInsensitiveAndTyposFailClearly() {
		assertEquals(BrowserType.CHROME, BrowserType.from(" Chrome "));
		IllegalArgumentException error = assertThrows(IllegalArgumentException.class, () -> BrowserType.from("safar"));
		assertTrue(error.getMessage().contains("firefox, chrome or edge"), error.getMessage());
	}
}
