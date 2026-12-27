package io.github.logeshlodi.anzcalculator.unit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.LinkedHashMap;
import java.util.Map;

import org.junit.jupiter.api.Test;

import io.github.logeshlodi.anzcalculator.pages.ApplicantDetails;

/**
 * Plain JUnit tests for the table conversion, with no browser. Logic that can be tested without
 * a browser should be, because these run in milliseconds and never flake.
 */
class ApplicantDetailsTest {

	private static Map<String, String> fullTable() {
		Map<String, String> rows = new LinkedHashMap<>();
		String[] values = { "Single", "0", "Home to live in", "80,000", "$10000", "500", "0", "100", "0", "10000" };
		for (int i = 0; i < ApplicantDetails.LABELS.length; i++) {
			rows.put(ApplicantDetails.LABELS[i], values[i]);
		}
		return rows;
	}

	@Test
	void readsEveryRowAndAcceptsCommasAndDollarSigns() {
		ApplicantDetails details = ApplicantDetails.fromTable(fullTable());
		assertEquals("Single", details.applicationType());
		assertEquals(80_000, details.annualIncome());
		assertEquals(10_000, details.otherAnnualIncome());
		assertEquals(100, details.otherLoanRepayments());
	}

	@Test
	void namesTheMissingRow() {
		Map<String, String> rows = fullTable();
		rows.remove("Other commitments");
		IllegalArgumentException error = assertThrows(IllegalArgumentException.class, () -> ApplicantDetails.fromTable(rows));
		assertTrue(error.getMessage().contains("Other commitments"), error.getMessage());
	}

	@Test
	void rejectsRowsTheCalculatorDoesNotHave() {
		Map<String, String> rows = fullTable();
		rows.put("Pet's name", "Rex");
		assertThrows(IllegalArgumentException.class, () -> ApplicantDetails.fromTable(rows));
	}

	@Test
	void rejectsAmountsThatAreNotWholeDollars() {
		Map<String, String> rows = fullTable();
		rows.put("Annual income", "eighty thousand");
		IllegalArgumentException error = assertThrows(IllegalArgumentException.class, () -> ApplicantDetails.fromTable(rows));
		assertTrue(error.getMessage().contains("Annual income"), error.getMessage());
	}
}
