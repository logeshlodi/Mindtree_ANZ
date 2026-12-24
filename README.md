Quick Setup Guides

	•   Java 25
	•   Cucumber 8.1.0 (io.cucumber packages)
	•   Selenium WebDriver 4.55.0 (Selenium Manager downloads the matching browser driver, so the repo no longer ships driver .exe files)
	•   Junit 4.13.2
	•   Firefox (default) or Chrome / Edge with -Dbrowser
	•   Eclipse

Overview:
       
       This test automation project is to verify and validate the borrowing calculator for ANZ. By using selenium and cucumber, test automation script is developed for below scenarios.
  
		1. Checking the borrow estimation based on given data in the form.		
	
<img height=400 src="https://user-images.githubusercontent.com/47217366/152317340-52aecb13-1280-4602-929c-bd881e27804e.png"/>

		2. Clear the entered data in the form by clicking "Start over" button.
		
<img height=400 src="https://user-images.githubusercontent.com/47217366/152317217-94d28c94-d38a-4899-b25f-569b0060441f.png"/>

		3. If the user entered invalid data / insufficient data, the form should display appropriate message.
		

<img height=400 src="https://user-images.githubusercontent.com/47217366/152317371-a5cecb0e-8f63-42e1-a81d-bb8dba58d359.png"/>		
	
Steps to Run:

1.	Import the project in Eclipse with File > Import > Maven > Existing Maven Projects (or open the folder in IntelliJ IDEA or VS Code).
2.	Run src/test/java/io/github/logeshlodi/anz/RunCucumberTest.java as a JUnit test, or right-click the feature file and run it with the Cucumber plugin.

Run from the command line (Maven wrapper, no Maven install needed, Java 25):

	./mvnw test                                        # practice copy of the calculator, Firefox
	./mvnw test -Dbrowser=chrome -Dheadless=true       # what CI runs (also -Dbrowser=edge)
	./mvnw test -Pparallel -Dbrowser=chrome            # two scenarios at a time, one browser each
	./mvnw test -Dcucumber.filter.tags=@smoke          # only the scenarios tagged @smoke
	./mvnw test -Dcucumber.execution.dry-run=true      # check every step has a definition, no browser
	./mvnw test -Danz.live=true                        # the live ANZ page
	./mvnw test -Danz.url=<any other URL>              # another copy of the page
	./mvnw test -Dselenium.remote.url=http://localhost:4444 -Danz.live=true   # a Selenium Grid

Every setting can also come from an environment variable (BROWSER, HEADLESS, ANZ_LIVE, ANZ_URL, SELENIUM_REMOTE_URL, WAIT_SECONDS).

Project layout (Dec 2026, phase 2):

	src/test/resources/features/borrowing-calculator.feature   the scenarios, in business language
	src/test/resources/practice-site/much-borrow.html          practice copy of the calculator (demo formula, not ANZ's page)
	src/test/resources/cucumber.properties                     glue, report plugins
	src/test/java/io/github/logeshlodi/anz/
	    RunCucumberTest.java     JUnit Platform suite that runs the features
	    steps/                   step definitions (thin, no locators)
	    pages/                   page object and the ApplicantDetails value object
	    driver/                  DriverFactory, BrowserType, BrowserSession (one browser per scenario)
	    hooks/                   screenshot on failure, then close the browser
	    config/                  TestConfig: system property, then environment variable, then default
	    unit/                    plain JUnit tests that need no browser

By default the feature runs against the practice copy, which has the same labels, ids and field order as the live page. The live page can change or block automated browsers, so CI does not depend on it. Any failed or undefined step fails the build.

CI (.github/workflows/ci.yml): unit tests and the feature on headless Chrome (Ubuntu and Windows) and headless Firefox (Ubuntu) on every push and pull request, plus a parallel run on Ubuntu Chrome; the live ANZ page in a separate non-blocking job, weekly and on "Run workflow".

Reports: target/cucumber-reports/cucumber.html (open in a browser), cucumber.json, cucumber.xml (JUnit format) and rerun.txt (failed scenarios). A failed scenario has a screenshot attached.

Changes (Dec 2026):
- Phase 1: removed the committed driver .exe files, the 2022 report folder and the Eclipse files set to Java 1.8.
- Phase 2: tests moved to src/test/java on the JUnit Platform (the JUnit 4 Cucumber runner is deprecated); page object, driver factory, config and dependency injection; the one long scenario split into three independent scenarios (with a data table and a scenario outline); the dependants step now selects the value it is given (it always picked the first option); the browser closes after every scenario, also a failed one.
