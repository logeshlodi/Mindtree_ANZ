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

1.	Import the project to Eclipse with File > Import > Maven > Existing Maven Projects (or open the folder in IntelliJ IDEA or VS Code). The IDE makes its own project files from pom.xml; the old Eclipse files set to Java 1.8 were removed in Dec 2026.
2.	Build the Maven using POM.xml
3.	Execute the runner/RunnerClass.java using run as Junit option. If everything is ok, browser will be opened and ANZ borrowing calculator will be displayed, so you can play with the calculator.

Run from the command line (Maven wrapper, no Maven install needed):

	./mvnw test                                   # local practice copy of the calculator, Firefox (as on the laptop)
	./mvnw test -Dbrowser=chrome -Dheadless=true  # what CI runs (also -Dbrowser=edge)
	./mvnw test -Danz.live=true                   # the live ANZ page
	./mvnw test -Danz.url=<any other URL>         # another copy of the page

By default the feature runs against localSite/much-borrow.html, a small local copy of the calculator with the same labels, ids and field order the steps use (it is not ANZ's page and uses a demo formula). The live page can change or block automated browsers, so CI does not depend on it. `mvn test` runs runner/RunnerClass, and any failed or undefined step fails the build. The Then steps now check the result: an estimate above $0, "0" after Start over, and a message when the details are not enough.

CI (.github/workflows/ci.yml): the feature on headless Chrome (Ubuntu and Windows) and headless Firefox (Ubuntu) against the local page on every push and pull request; the live ANZ page in a separate non-blocking job, weekly and on "Run workflow".

Reports: each run writes report/WebReport.html, report/WebReport.json and report/WebReport.xml (git ignores them). The old 2022 report folder (Cucumber 3 output with jQuery 1.8.2) was removed in Dec 2026, because run output does not belong in git.

Changes (Dec 2026): brought in the laptop update from the laptop-files branch, which moved the project from Cucumber 3 (cucumber.api packages) to Cucumber 7+ (io.cucumber packages) and Java 25. The cookie banner step now closes the banner only when it is shown.


  
