# Interview prep: how to explain this repo in an interview

Read this first. Use it when the interviewer says "walk me through a framework you built", and open the files as you talk.

## Two-minute answer

"This is a small Cucumber and Selenium framework for one feature: a home loan borrowing calculator. It began in 2022 as a calculator BDD exercise on Cucumber 3, and I modernized it in December 2026. It is a learning project, not a company project. The stack is Java 25, Maven 3.10.3 through the wrapper, Selenium 4.55.0, Cucumber JVM 8.1.0 with PicoContainer, and JUnit 6.1.3 as the platform that runs Cucumber. `config/TestConfig` is a record that reads a `-D` property, then an environment variable, then a default. The driver layer is `DriverFactory` and `BrowserType` for Chrome, Edge, Firefox or a Grid, and `BrowserSession` holds one browser per scenario. `BorrowingCalculatorPage` is a fluent page object with the locators and explicit waits. The steps in `BorrowingCalculatorSteps` stay thin, and `BrowserHooks` attaches a screenshot on failure and closes the browser. Reports are Cucumber HTML, JSON, JUnit XML and a rerun list, set in `cucumber.properties`. By default the tests run on a local practice copy of the page, so they pass offline. CI runs unit tests, a dry run and the feature on Chrome and Firefox, Ubuntu and Windows, plus a parallel run and a non-blocking live-page job. It shows I can turn a one-class script into clean layers without over-building it."

## Design choices and why

- **Split the old single step class.** Locators, waits, the browser and the asserts used to sit in one class. Now they live in the page object, `driver/`, `hooks/` and `config/`. More files, each with one job.
- **`BrowserSession` injected by PicoContainer.** Every step and hook class in a scenario gets the same browser, and no two scenarios share one. That is what makes `-Pparallel` (two at a time) safe.
- **A local practice copy by default** (`practice-site/much-borrow.html`). It has the live page's labels, ids and field order but a simple demo formula. The build never depends on the live site; the trade-off is that the numbers are not the real ones.
- **`ApplicantDetails` is a record built from a data table**, checked by `unit/ApplicantDetailsTest` with no browser.
- **CI fails if any step did not pass.** After the run it reads `cucumber.json` and stops on a failed, undefined, pending, skipped or ambiguous step, so a silent skip is never green.

## One problem I solved

- **Situation:** on the live page, "Start over clears the estimate" failed: the estimate showed "$29,979" after Start over.
- **Task:** fix the wait without adding a sleep.
- **Action:** the live page shows "$0" while it counts the estimate up, so the old wait for a non-empty estimate ended at once. I changed `workOutHowMuchICouldBorrow()` to wait for the finished state (`aria-live="assertive"` on the result or the message), and made the practice copy count up the same way.
- **Result:** the scenario passes on the live page and the practice copy now behaves like it (CHANGELOG 2.0.0, "Live fix").

## Follow-up questions to expect

**How do you check every step has a definition without a browser?**
Run `./mvnw test -Dcucumber.execution.dry-run=true`. CI does this before the real run.

**How do you rerun only the failures?**
The `rerun` plugin writes `target/cucumber-reports/rerun.txt` as `feature:line` entries; pass them back with `-Dcucumber.features`.

**How would you run this on Selenium Grid?**
Set `selenium.remote.url`; `DriverFactory` then starts a remote browser. Today that works with the live page only, because the practice copy is opened from a `file:` address.

## If they ask what you would improve

- Serve the practice page over HTTP so a Dockerised Grid can reach it, and add a Grid job to CI.
- Add an accessibility check, for example axe-core, on the calculator page.
- Add Allure reports with history (README "Future improvements").
