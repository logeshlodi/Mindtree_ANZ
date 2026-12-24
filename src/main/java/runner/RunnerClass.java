package runner;

import org.junit.runner.RunWith;

import io.cucumber.junit.Cucumber;
import io.cucumber.junit.CucumberOptions;

@RunWith(Cucumber.class)

@CucumberOptions(features= "featureFiles/ANZ_Calculator.feature", 
glue="stepDefinitions",
dryRun=false,
monochrome=true,
plugin={"pretty",
		"html:report/WebReport.html",
		"json:report/WebReport.json",
		"junit:report/WebReport.xml"},
tags ="@test")

public class RunnerClass {
 
}