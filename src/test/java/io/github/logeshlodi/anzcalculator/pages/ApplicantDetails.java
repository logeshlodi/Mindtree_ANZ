package io.github.logeshlodi.anzcalculator.pages;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * What a person types into the calculator, as one value object (a Java record).
 *
 * <p>Keeping the data separate from the page object means a scenario can describe an applicant
 * in a Gherkin table, a test can build one in code, and the page object only knows how to type
 * it in. Amounts are whole dollars, as the calculator fields take them.
 */
public record ApplicantDetails(String applicationType, String dependants, String propertyType, int annualIncome,
		int otherAnnualIncome, int monthlyLivingExpenses, int homeLoanRepayments, int otherLoanRepayments,
		int otherCommitments, int creditCardLimits) {

	/** The row labels a Gherkin table can use, in the order the calculator shows the fields. */
	public static final String[] LABELS = { "Application type", "Number of dependants",
			"Property you would like to buy", "Annual income", "Annual other income", "Monthly living expenses",
			"Current home loan repayments", "Other loan repayments", "Other commitments", "Total credit card limits" };

	/** A typical single applicant with no debts, used where a scenario only needs "an estimate". */
	public static ApplicantDetails singleEarning(int annualIncome) {
		return new ApplicantDetails("Single", "0", "Home to live in", annualIncome, 0, 500, 0, 0, 0, 0);
	}

	/**
	 * Builds the details from a two-column Gherkin table (label | value). Every label must be one
	 * of {@link #LABELS}; a missing label is a mistake in the feature file, so it fails loudly.
	 */
	public static ApplicantDetails fromTable(Map<String, String> rows) {
		Map<String, String> values = new LinkedHashMap<>();
		rows.forEach((label, value) -> values.put(label.trim(), value == null ? "" : value.trim()));
		for (String label : LABELS) {
			if (!values.containsKey(label)) {
				throw new IllegalArgumentException("The details table has no row '" + label + "'");
			}
		}
		if (values.size() != LABELS.length) {
			throw new IllegalArgumentException("The details table has rows the calculator does not have: " + values.keySet());
		}
		return new ApplicantDetails(values.get(LABELS[0]), values.get(LABELS[1]), values.get(LABELS[2]),
				dollars(values, LABELS[3]), dollars(values, LABELS[4]), dollars(values, LABELS[5]),
				dollars(values, LABELS[6]), dollars(values, LABELS[7]), dollars(values, LABELS[8]),
				dollars(values, LABELS[9]));
	}

	private static int dollars(Map<String, String> values, String label) {
		String value = values.get(label).replace(",", "").replace("$", "");
		try {
			return Integer.parseInt(value);
		} catch (NumberFormatException exception) {
			throw new IllegalArgumentException("'" + label + "' must be a whole dollar amount, not '" + values.get(label) + "'", exception);
		}
	}
}
