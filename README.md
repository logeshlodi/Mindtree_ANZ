# ANZ borrowing calculator: Cucumber BDD tests

[![CI](https://github.com/logeshlodi/project-cucumber-anz-calculator/actions/workflows/ci.yml/badge.svg)](https://github.com/logeshlodi/project-cucumber-anz-calculator/actions/workflows/ci.yml)
![Java 25](https://img.shields.io/badge/Java-25-blue)
![Selenium 4.55](https://img.shields.io/badge/Selenium-4.55-green)
![Cucumber 8.1](https://img.shields.io/badge/Cucumber-8.1-brightgreen)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

Cucumber and Selenium tests for the ANZ home loan "How much could I borrow?" calculator. It started in 2022 as an interview take-home and is kept as a learning project: one small, realistic feature that shows how a BDD UI framework is put together, from Gherkin to page objects, parallel runs and CI.

The tests run against a **local practice copy** of the calculator by default, so they pass offline and in CI. The practice copy has the live page's labels, ids and field order but a simple demo formula; it is not ANZ's page. Add `-Danz.live=true` to run the same scenarios against the live page.

## What you learn here

- Writing scenarios in business language: `Background`, data tables, `Scenario Outline`, tags.
- Thin step definitions over a fluent **Page Object**, with explicit waits instead of sleeps.
- A **Driver Factory** for Chrome, Edge, Firefox and Selenium Grid, with headless mode for CI.
- **Dependency injection** (PicoContainer): one browser per scenario, safe **parallel** runs.
- Configuration from system properties and environment variables, with no secrets in code.
- Screenshots on failure, HTML, JSON and JUnit reports, and a GitHub Actions matrix.
- Plain unit tests for the logic that needs no browser.

## The scenarios

The feature file is `src/test/resources/features/borrowing-calculator.feature`:

1. **A single applicant with full details gets an estimate**: fills every field from a data table and checks for an estimate above $0.

   <img height=300 src="https://user-images.githubusercontent.com/47217366/152317340-52aecb13-1280-4602-929c-bd881e27804e.png"/>

2. **Start over clears the estimate**: gets an estimate, clicks Start over and checks the estimate is back to $0.

   <img height=300 src="https://user-images.githubusercontent.com/47217366/152317217-94d28c94-d38a-4899-b25f-569b0060441f.png"/>

3. **Too few details show a message instead of an estimate** (scenario outline, two examples): enters only living expenses and checks for the message.

   <img height=300 src="https://user-images.githubusercontent.com/47217366/152317371-a5cecb0e-8f63-42e1-a81d-bb8dba58d359.png"/>

The screenshots are of the live page in 2022.

## Technology stack

| Tool | Version | Role |
| --- | --- | --- |
| Java | 25 | Language (see `.java-version`) |
| Maven Wrapper | Maven 3.10.3 | Build; no Maven install needed |
| Selenium WebDriver | 4.55.0 | Browser automation; Selenium Manager downloads the drivers |
| Cucumber JVM | 8.1.0 | BDD: Gherkin, step definitions, PicoContainer DI, reports |
| JUnit | 6.1.3 | Platform suite that runs Cucumber; Jupiter assertions and unit tests |
| Jackson | 3.3.1 | JSON library that Cucumber's report plugins need |
| GitHub Actions | | CI on Ubuntu and Windows, Chrome and Firefox |

## Architecture

```
feature file (business language)
        |
        v
steps/BorrowingCalculatorSteps ---- asks for ----> driver/BrowserSession (one per scenario, injected)
        |                                                  |
        v                                                  v
pages/BorrowingCalculatorPage (locators, waits)    driver/DriverFactory + BrowserType
        |                                                  |
        v                                                  v
practice copy or live page                         config/TestConfig (-D, then env, then default)

hooks/BrowserHooks: after each scenario, screenshot if it failed, then close the browser
```

## Project layout

```
src/test/resources/
  features/borrowing-calculator.feature   the scenarios
  practice-site/much-borrow.html          practice copy of the calculator
  cucumber.properties                     glue and report plugins
src/test/java/io/github/logeshlodi/anzcalculator/
  runner/CucumberRunner.java              JUnit Platform suite that runs the features
  steps/      step definitions
  pages/      BorrowingCalculatorPage, ApplicantDetails (record)
  driver/     DriverFactory, BrowserType, BrowserSession
  hooks/      BrowserHooks
  config/     TestConfig (+ TestConfigTest)
  unit/       ApplicantDetailsTest
docs/         learning roadmap, interview prep, enterprise notes, setup, migration notes, validation report
```

## Prerequisites

- JDK 25 (for example Eclipse Temurin 25). Check with `java -version`.
- Firefox, Chrome or Edge installed. Selenium Manager downloads the matching driver on the first run, so you need internet access once.
- Nothing else: the Maven Wrapper downloads Maven.

## Running the tests

```bash
./mvnw test                                        # practice copy, Firefox with a window
./mvnw test -Dbrowser=chrome -Dheadless=true       # what CI runs (also -Dbrowser=edge)
./mvnw verify -Dbrowser=chrome -Dheadless=true     # same, the full Maven lifecycle
./mvnw test -Pparallel -Dbrowser=chrome            # two scenarios at a time, one browser each
./mvnw test -Dcucumber.filter.tags=@smoke          # one tag; also "not @smoke", "@smoke or @calculator"
./mvnw test -Dcucumber.execution.dry-run=true      # every step has a definition? no browser opens
./mvnw test -Danz.live=true                        # the live ANZ page
./mvnw test -Danz.url=https://example.org/copy     # any other copy of the page
./mvnw test -Dselenium.remote.url=http://localhost:4444 -Danz.live=true   # on a Selenium Grid
```

On Windows use `mvnw.cmd`. In PowerShell, quote each `-D` argument: `.\mvnw.cmd test "-Dbrowser=chrome"`.

From the IDE: run `CucumberRunner` as a JUnit test, or run the feature file with the Cucumber plugin (IntelliJ "Cucumber for Java", Eclipse "Cucumber Eclipse", VS Code "Cucumber (Gherkin) Full Support").

## Configuration

| System property | Environment variable | Default | Meaning |
| --- | --- | --- | --- |
| `browser` | `BROWSER` | `firefox` | `firefox`, `chrome` or `edge` |
| `headless` | `HEADLESS` | `false` | Run without a window |
| `anz.live` | `ANZ_LIVE` | `false` | Open the live page instead of the practice copy |
| `anz.url` | `ANZ_URL` | | Open this URL (wins over `anz.live`) |
| `selenium.remote.url` | `SELENIUM_REMOTE_URL` | | Selenium Grid address; empty runs locally |
| `wait.seconds` | `WAIT_SECONDS` | `15` | Explicit wait timeout |

Cucumber settings (`cucumber.filter.tags`, `cucumber.execution.dry-run`, `cucumber.execution.parallel.enabled`) are standard Cucumber properties and work as `-D` too.

## Reports

Every run writes to `target/cucumber-reports/`:

- `cucumber.html`: open it in a browser. A failed scenario has a screenshot attached.
- `cucumber.json`: for CI checks and report tools.
- `cucumber.xml`: JUnit format for Jenkins, Azure DevOps and GitLab.
- `rerun.txt`: the scenarios that failed, as `feature:line` entries. Run only those (bash):
  `./mvnw test "-Dcucumber.features=$(paste -sd, target/cucumber-reports/rerun.txt)"`

CI uploads the reports as a build artifact for every run.

## CI

`.github/workflows/ci.yml` runs on every push and pull request:

- unit tests, a Cucumber dry run and the feature on headless Chrome (Ubuntu and Windows) and headless Firefox (Ubuntu), against the practice copy;
- a parallel run on Ubuntu Chrome;
- the live page in a separate, non-blocking job, weekly and on "Run workflow", because the live page can change or block automated browsers.

Dependabot (`.github/dependabot.yml`) opens grouped update pull requests every week.

## Documentation

- [Learning roadmap](docs/learning-roadmap.md): the order to read and change things in, with exercises.
- [Interview prep](docs/interview-prep/README.md): beginner, intermediate and advanced questions for each topic.
- [How to explain this repo in an interview](docs/interview-prep/00-how-to-explain-this-repo.md): a two-minute walkthrough of the framework's layers, design choices, one problem solved and follow-up questions.
- [Enterprise notes](docs/enterprise-notes.md): why each pattern is used, when not to, and the trade-offs.
- [Setup and troubleshooting](docs/setup-and-troubleshooting.md): IDE setup and common errors.
- [Migration notes](docs/migration-notes.md): what changed from the 2022 version and why.
- [Validation report](docs/validation-report.md): scores, what was checked and what was not.

## Best practices this project follows

- The feature describes behaviour; locators and waits live only in the page object.
- Every `Then` step asserts. No `Thread.sleep`: explicit waits for a visible result.
- Each scenario opens its own browser and leaves nothing behind, so order and parallelism do not matter.
- Tests never depend on the live site to pass. The live run is a separate, non-blocking check.
- No driver binaries, run output or IDE files in git.

## Future improvements

- Serve the practice page over HTTP (instead of `file:`) so a Dockerised Selenium Grid can reach it, and add a Grid job to CI.
- Add an accessibility check (for example axe-core) on the calculator page.
- Add Allure reports with history.

## License

[MIT](LICENSE). Contributions are welcome: see [CONTRIBUTING.md](CONTRIBUTING.md) and [SECURITY.md](SECURITY.md).
