# Validation report

Modernization of Mindtree_ANZ, December 24, 2026: phase 1 (PR #5), phase 2 (PR #6) and phase 3 (PR #7, this documentation).

## Executive summary

| Measure | Before (main at f2339f5) | After phase 3 | Notes |
| --- | --- | --- | --- |
| Overall score | 55 / 100 | 88 / 100 | Average of the rows below |
| Learning quality | 45 | 85 | One long scenario became three independent ones with a Background, a data table and an outline; a 20-step roadmap with exercises |
| Enterprise readiness | 55 | 85 | Page object, factory, DI, config, Grid support, parallel, screenshots, CI matrix; no Allure, no Grid job in CI |
| Interview readiness | 10 | 85 | Three interview files with three levels, scenarios, mistakes and official links |
| Code quality | 60 | 90 | Locators in one class, thin steps, records, no statics; 8 unit tests |
| Maintainability | 60 | 90 | No binaries or run output in git, Enforcer, Dependabot groups, templates, contributing guide |
| Documentation quality | 40 | 90 | README, roadmap, enterprise notes, setup, migration notes, this report |

The scores are a reviewer's judgement against the goals of the modernization brief, not a tool's output. "Before" is the state after the December 23 laptop update, which had already moved the project to Java 25, Cucumber 8 and Selenium 4.55.

## How it was validated

| Check | Where | Result |
| --- | --- | --- |
| Client or employer code | Whole git history, every file | None. Only external address: the public ANZ calculator page. No credentials, internal URLs or assignment brief. |
| Compile, 8 unit tests, Cucumber dry run | Local, OpenJDK 21 with `--release 21` and Enforcer skipped | Pass. Every step has a definition. |
| Feature on headless Chrome, Ubuntu | GitHub Actions, PR #6 | 4 scenario runs passed (9.2 s), plus 8 unit tests |
| Feature in parallel (`-Pparallel`), Chrome, Ubuntu | GitHub Actions, PR #6 | 4 passed (3.5 s) |
| Feature on headless Chrome, Windows | GitHub Actions, PR #6 | 4 passed (36.8 s) |
| Feature on headless Firefox, Ubuntu | GitHub Actions, PR #6 | 4 passed (16.0 s) |
| JSON report check (no failed, undefined, pending or skipped step) | GitHub Actions, every leg | Pass |
| Phase 1 alone | GitHub Actions, PR #5 | All three legs passed |

Not validated, and why:

- **The live ANZ page:** this sandbox cannot reach anz.com.au, and pull request CI deliberately does not use it. The weekly and on-demand "live" job runs the same scenarios there. Its December 25 run failed "Start over clears the estimate" (the page counts the estimate up from $0, and the old wait ended before the count-up did); after the fix in `fix/live-sites`, the dispatched run 51961405575 passed all 4 scenarios on the live page (12 tests, 0 failures, 0 skipped).
- **Edge:** supported in `BrowserType` and `DriverFactory`, but no CI leg has Edge.
- **Selenium Grid:** the `RemoteWebDriver` path compiles and is documented; no Grid job runs in CI, because the practice copy is a `file:` URL a remote browser cannot open (see Future improvements).
- **macOS:** not in the CI matrix; nothing in the code is OS-specific.
- **A local browser run:** this sandbox has no browser and cannot download one, so browser runs were checked in CI only.

## External sites

| Site | Used by | Status | Action |
| --- | --- | --- | --- |
| www.anz.com.au borrowing calculator (now at `/borrowing-power-calculator/`; the old `/much-borrow/` address redirects) | `-Danz.live=true`, weekly CI job | Works from GitHub Actions: all 4 scenarios passed on December 26, 2026 (run 51961405575) | Kept as the optional live check; the default and pull request runs use the practice copy, which now copies the live count-up and `aria-live` markers |
| user-images.githubusercontent.com | README screenshots | Served by GitHub | Kept |

## File-by-file review

| File | Purpose | Problems found | Change and reason | Impact | Breaking |
| --- | --- | --- | --- | --- | --- |
| `driver/chromedriver.exe`, `geckodriver.exe` | Browser drivers | 15 MB, Windows only, stale | Removed; Selenium Manager downloads matching drivers | Smaller repo, works on every OS | No |
| `report/` | 2022 run output | Cucumber 3 report with jQuery 1.8.2 in git | Removed; reports go to `target/cucumber-reports` | No stale output | Report path changed |
| `.classpath`, `.project`, `.settings/` | Eclipse files | Pinned Java 1.8 | Removed and ignored; IDEs build them from `pom.xml` | Correct JDK in the IDE | Re-import in Eclipse |
| `.gitattributes`, `.java-version`, `.vscode/extensions.json` | Portability | Missing | Added (same as the other learning repos) | `mvnw` runs on every OS | No |
| `pom.xml` | Build | Main-scope test code, Surefire work-around, deprecated JUnit 4 runner, odd ids | Test scope, JUnit 6 BOM and platform engine, PicoContainer, Enforcer, lint, parallel profile, `io.github.logeshlodi:project-cucumber-anz-calculator` | Standard layout, clear errors | Coordinates changed |
| `src/main/java/runner/RunnerClass.java` | JUnit 4 runner | Deprecated runner | Replaced by `CucumberRunner` (`@Suite`) and `cucumber.properties` | Native IDE and Maven support | Run the new class |
| `src/main/java/stepDefinitions/ANZSteps.java` | Everything | Locators, waits, browser and asserts in one class; dependants always index 0; `"/80000/"` typing; browser left open on failure | Split into steps, page object, driver, hooks and config | Readable, isolated, parallel-safe | Step wording changed |
| `featureFiles/ANZ_Calculator.feature` | Scenarios | One long dependent scenario, URL in a step | `features/borrowing-calculator.feature`: Background, data table, outline, tags | Independent checks | Yes, new step text |
| `localSite/much-borrow.html` | Practice copy | None | Moved to `src/test/resources/practice-site` and loaded from the classpath | Works from any working directory | No |
| `.github/workflows/ci.yml` | CI | Old report paths | New paths, parallel run on one leg | Parallel safety checked on every PR | No |
| `.github/dependabot.yml` | Updates | `junit:*` group no longer matched | Group `org.junit*` | Grouped JUnit updates | No |
| `.gitignore` | Ignores | Partial IDE coverage | IDE files, OS files, old `/report/` | Cleaner status | No |
| `README.md` | Entry point | Setup list only | Full rewrite: stack, architecture, layout, commands, config, reports, CI, docs | Easier start | No |
| `LICENSE`, `CONTRIBUTING.md`, `SECURITY.md`, `CHANGELOG.md`, `.github/*` templates, `CODEOWNERS` | Repository health | Missing | Added; MIT on the owner's word that this was an interview take-home | Clear reuse terms | No |
| `docs/*` | Learning and interview material | Missing | Roadmap, interview prep, enterprise notes, setup, migration notes, this report | Learning path | No |

## Dependency report

| Dependency | Before | After | Note |
| --- | --- | --- | --- |
| selenium-java | 4.55.0 | 4.55.0 | Latest |
| cucumber-bom | 8.1.0 | 8.1.0 | Latest |
| cucumber-junit (JUnit 4 runner) | 8.1.0 | removed | Deprecated |
| cucumber-junit-platform-engine | | 8.1.0 | Replacement |
| cucumber-picocontainer | | 8.1.0 | Dependency injection |
| junit (4) | 4.13.2 | removed | Replaced by JUnit 6 |
| junit-bom, junit-platform-suite, junit-jupiter | | 6.1.3 | Suite, assertions, unit tests |
| jackson-databind (tools.jackson) | 3.3.1 runtime | 3.3.1 test | Needed by the report plugins |
| maven-compiler-plugin | 3.16.0 | 3.16.0 | |
| maven-surefire-plugin | 3.7.0 | 3.7.0 | Latest |
| maven-enforcer-plugin | | 3.7.0 | Java 25 and Maven 3.9 check |
| Maven (wrapper) | 3.10.3 | 3.10.3 | |
| GitHub Actions | checkout v7, setup-java v6, upload-artifact v7 | same | |

## Code quality report

- **Duplicate code:** the two "work out" step methods and three copies of the same wait are now one page method.
- **Complexity:** every method is a few lines; the longest is the table conversion.
- **Naming:** packages and classes say what they hold; steps use the feature's words.
- **Test quality:** every `Then` asserts with a message that shows what the page displayed; the outline checks both the message and the absence of an estimate.
- **Coverage observations:** the feature covers the happy path, reset and one negative path. Joint applications, dependants above 0 and investment properties are not covered (see the roadmap exercises).

## Compatibility report

| Item | Supported |
| --- | --- |
| Java | 25 (Enforcer stops older JDKs) |
| Maven | 3.9 or newer; the wrapper uses 3.10.3 |
| Gradle | Not used |
| Browsers | Chrome and Firefox (checked in CI), Edge (supported, not checked) |
| OS | Linux and Windows (checked in CI), macOS (expected to work, not checked) |

## Risk report

- **High:** none.
- **Medium:** the live page may have changed since December 23; the first live job after merge will show it. The practice copy can drift from the live page.
- **Low:** step wording changed, so any personal notes or scripts that used the old steps or report paths need updating.

## Future improvements

- **High:** serve the practice page over HTTP so a Dockerised Selenium Grid can open it, then add a Grid job to CI.
- **Medium:** scenarios for joint applications, dependants and investment properties; an accessibility check with axe-core.
- **Nice to have:** Allure reports with history; an Edge leg in CI.
