# Migration notes: 2022 to December 2026

## The 2022 version

- Cucumber 3 (`cucumber.api.*` packages), JUnit 4 runner, Java 8 in the Eclipse settings.
- Drivers committed as Windows `.exe` files; the runner and steps in `src/main/java`.
- One scenario that filled the form, clicked Start over and then entered invalid data, all in a row:

```gherkin
Given User is entering data in https://www.anz.com.au/personal/home-loans/calculators-tools/much-borrow/
When Click "Single" in Application type under Your Details
...
Then Validate the borrowing estimate outcomes
When Click Start over button
Then Validate the borrowing estimate outcomes as "0"
When Enter 1 under living expenses field
And Click Work out how much I could borrow if living expenses is 1
Then Validate the borrowing estimate outcome message
```

- The `Then` steps printed values and asserted nothing. `Thread.sleep(3000)` waited for the result. The dependants dropdown always took the first option. The browser was closed in the last step only.

## December 23-24, 2026 (laptop update, PRs 1 and 2)

- Project files moved to the repository root.
- Cucumber 7+ (`io.cucumber.*`), Java 25, Selenium 4.55, Selenium Manager.
- The cookie banner is closed only when shown; the `Then` steps assert; explicit waits.
- The local practice copy, the Maven Wrapper, a CI matrix and Dependabot.

## December 24, 2026 (this modernization)

| Phase | PR | What changed |
| --- | --- | --- |
| 1 | #5 | Removed drivers, the 2022 report folder and the Java 1.8 Eclipse files. `.gitattributes`, `.java-version`, Maven naming ids. |
| 2 | #6 | `src/test/java`, JUnit Platform suite, page object, driver factory, DI, config, three independent scenarios, unit tests, Enforcer, parallel profile. |
| 3 | #7 | README, docs, interview prep, MIT licence, contributing, security, templates, validation report. |

## Breaking changes for anyone using the old layout

- Run `CucumberRunner` (in `src/test/java/io/github/logeshlodi/anzcalculator/runner`) instead of `runner/RunnerClass`.
- Reports are in `target/cucumber-reports/cucumber.*` instead of `report/WebReport.*`.
- The feature is `src/test/resources/features/borrowing-calculator.feature`; the step wording changed to business language, so old step text no longer matches.
- Maven coordinates are `io.github.logeshlodi:project-cucumber-anz-calculator` (renamed in the naming convention change below).
- The settings `-Dbrowser`, `-Dheadless`, `-Danz.live` and `-Danz.url` work as before.

## Naming convention (December 2026)

Names now follow the naming convention shared by every learning repository. Behaviour, step text, locators and the scenarios CI runs are unchanged.

| Before | Now |
| --- | --- |
| Package `io.github.logeshlodi.anz` | `io.github.logeshlodi.anzcalculator` (same sub-packages: `config`, `driver`, `hooks`, `pages`, `steps`, `unit`) |
| `RunCucumberTest` in the base package | `runner/CucumberRunner`; Surefire includes `**/*Runner.java` and `**/*Test.java` |
| Step methods in snake_case (`i_open_the_borrowing_calculator`) | camelCase (`openBorrowingCalculator`); the Gherkin step text is the same |
| Short names `e`, `d`, `close`, `env` | `exception`, `browser`, `closeButtons`, `environmentValue` |
| Maven artifact and README title named after the 2022 take-home | `project-cucumber-anz-calculator`; the README title and Maven name describe the calculator topic |
