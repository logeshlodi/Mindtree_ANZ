package io.github.logeshlodi.anzcalculator.runner;

import org.junit.platform.suite.api.ConfigurationParametersResource;
import org.junit.platform.suite.api.IncludeEngines;
import org.junit.platform.suite.api.SelectPackages;
import org.junit.platform.suite.api.Suite;

/**
 * Runs every feature under src/test/resources/features on the JUnit Platform.
 *
 * <p>Why a JUnit Platform suite and not {@code @RunWith(Cucumber.class)}: the JUnit 4 runner
 * (cucumber-junit) is deprecated since Cucumber 7. The platform engine is what Maven, Gradle,
 * IntelliJ, Eclipse and VS Code run natively, and it supports parallel scenarios.
 *
 * <p>Glue, report plugins and the default tags live in src/test/resources/cucumber.properties,
 * so the same settings apply from the IDE and from {@code ./mvnw test}. Any of them can be
 * overridden with a system property, for example {@code -Dcucumber.filter.tags=@smoke}.
 */
@Suite
@IncludeEngines("cucumber")
@SelectPackages("features")
@ConfigurationParametersResource("cucumber.properties")
public class CucumberRunner {
}
