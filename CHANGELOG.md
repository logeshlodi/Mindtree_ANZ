# Changelog

## Unreleased

### Interview notes (December 29, 2026)

- `docs/interview-prep/00-how-to-explain-this-repo.md`: a starting guide with a two-minute answer that walks through the config, driver, page object, step, hook, reporting and CI layers, design choices, one problem solved, follow-up questions and improvements. Linked first from `docs/interview-prep/README.md` and from the README.

- Naming convention (shared by every learning repository): package `io.github.logeshlodi.anz` is now `io.github.logeshlodi.anzcalculator`; `RunCucumberTest` is `runner/CucumberRunner`; step methods are camelCase; clearer local names (`exception`, `closeButtons`, `environmentValue`); Maven artifact `io.github.logeshlodi:project-cucumber-anz-calculator`; the README title and Maven name describe the calculator topic. Step text, behaviour and the scenarios CI runs are unchanged. See the [migration notes](docs/migration-notes.md#naming-convention-december-2026).

## 2.0.0 (December 24, 2026, unreleased)

- Live fix (December 26): the page object waits until the estimate has finished counting up (or the message is shown) before going on, so "Start over clears the estimate" passes on the live page; the practice copy now counts up and marks `aria-live` the same way; the live address is the new `/borrowing-power-calculator/` page.
- Phase 3 (#7): README rewrite, learning roadmap, interview prep, enterprise notes, setup and troubleshooting, migration notes, validation report; MIT licence, contributing guide, security policy, issue and pull request templates, CODEOWNERS.
- Phase 2 (#6): tests in `src/test/java` on the JUnit Platform; page object, driver factory, dependency injection, configuration, screenshots on failure; three independent scenarios with a data table and an outline; unit tests; Maven Enforcer; parallel profile and CI run.
- Phase 1 (#5): removed committed drivers, the 2022 report folder and Java 1.8 Eclipse files; `.gitattributes`, `.java-version`, Maven naming ids.

## December 23-24, 2026 (#1, #2)

- Project moved to the repository root; Cucumber 7+ packages, Java 25, Selenium 4.55; practice copy of the calculator, Maven Wrapper, CI matrix and Dependabot.

## 1.0.0 (2022)

- Interview take-home: Cucumber 3 and Selenium tests for the ANZ borrowing calculator.
