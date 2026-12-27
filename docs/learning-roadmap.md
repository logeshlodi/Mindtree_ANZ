# Learning roadmap

This project is one feature, so the roadmap goes deep rather than wide: read each piece in order, then change it. Every exercise ends with `./mvnw test -Dbrowser=chrome -Dheadless=true` passing (on Windows `.\mvnw.cmd test "-Dbrowser=chrome" "-Dheadless=true"`).

If you break something on purpose, read Cucumber's output before you read the code. Learning to read the failure is half the skill.

## Stage 1: Run it and read it (beginner)

| Step | Topic | Read | Exercise |
| --- | --- | --- | --- |
| 1 | Install and run | `README.md`, `.java-version`, `pom.xml` | Run the tests with a window (`./mvnw test`) and watch the browser. Then open `target/cucumber-reports/cucumber.html`. |
| 2 | Project setup | `runner/CucumberRunner.java`, `cucumber.properties` | Change the `pretty` plugin to `summary` and compare the console. Change it back. |
| 3 | Gherkin basics | `features/borrowing-calculator.feature` | Find the `Feature`, `Background`, `Scenario`, `Scenario Outline` and tags. Say what each scenario checks in one sentence. |
| 4 | Step definitions | `steps/BorrowingCalculatorSteps.java` | Match every step in the feature to its method. Run `-Dcucumber.execution.dry-run=true`, add a step with a typo and read the "undefined step" message. |
| 5 | Data tables | the first scenario, `pages/ApplicantDetails.java` | Change "Annual income" to 20000. Predict whether the practice page still gives an estimate, then run it. |
| 6 | Scenario outlines | the third scenario | Add an Examples row with 0 living expenses. What happens, and why? |

## Stage 2: Selenium inside the framework (intermediate)

| Step | Topic | Read | Exercise |
| --- | --- | --- | --- |
| 7 | Locators | `pages/BorrowingCalculatorPage.java`, `practice-site/much-borrow.html` | Open the practice page in your browser's dev tools. Which locators use ids, which use labels, which use position? Rewrite one position locator with an id from the practice page and explain why it would break on the live page. |
| 8 | Waits | `workOutHowMuchICouldBorrow()` | Replace the explicit wait with `Thread.sleep(100)`. Run it a few times. Why does it now fail, given the page answers after 300 ms? Put the wait back. |
| 9 | Dropdowns and radio labels | `selectDependants`, `chooseOption` | Add a scenario for a joint application with 2 dependants. |
| 10 | Assertions | the `Then` methods | Make one assertion fail on purpose and read the message. Is it clear enough for someone who has not seen the code? |
| 11 | Hooks and evidence | `hooks/BrowserHooks.java` | With the assertion still failing, find the screenshot in the HTML report. Then fix the assertion. |
| 12 | Cross-browser and headless | `driver/DriverFactory.java`, `driver/BrowserType.java` | Run with `-Dbrowser=firefox`, then `-Dbrowser=chrome -Dheadless=true`. What changes in the options? |

## Stage 3: Framework design (advanced)

| Step | Topic | Read | Exercise |
| --- | --- | --- | --- |
| 13 | Dependency injection | `driver/BrowserSession.java`, the step and hook constructors | Add a second step class (for example `ResultSteps`) that takes `BrowserSession` in its constructor. Check that both classes see the same browser. |
| 14 | Configuration | `config/TestConfig.java`, `config/TestConfigTest.java` | Add a `language` setting read the same way, and a unit test for it. |
| 15 | Parallel execution | the `parallel` profile in `pom.xml` | Run `-Pparallel` and compare the time. Then add a `static` field to the steps that one scenario writes and another reads, and watch it break. Remove it. |
| 16 | Real site vs practice copy | `-Danz.live=true` | Run against the live page. If a step fails, decide: is the page different, or is the test wrong? Update the practice copy to match the live page, never the other way round. |
| 17 | Selenium Grid | `-Dselenium.remote.url` | Start `docker run --rm -p 4444:4444 --shm-size=2g selenium/standalone-chrome` and run with `-Danz.live=true -Dselenium.remote.url=http://localhost:4444`. Why does the practice copy not work on the Grid? (Hint: `file:` URLs.) |
| 18 | CI/CD | `.github/workflows/ci.yml` | Read why the live job is non-blocking. Add a step that prints the Java and browser versions. |
| 19 | Reports and reruns | `target/cucumber-reports/` | Break a scenario, then rerun only the failed one with `rerun.txt` (see the README). |
| 20 | Interview practice | `docs/interview-prep/` | Answer the questions out loud, then check the answers. |
