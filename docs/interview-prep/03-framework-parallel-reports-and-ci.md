# Interview prep: framework design, parallel runs, reports and CI

Covers `pom.xml`, `config/TestConfig.java`, `driver/BrowserSession.java` and `.github/workflows/ci.yml`.

## Beginner

**Why use the Maven Wrapper?**
`./mvnw` downloads the Maven version the project expects, so everyone and CI build the same way without installing Maven.

**What is a BOM?**
A Bill of Materials (`cucumber-bom`, `junit-bom`) pins the versions of a family of modules, so they always match. You then omit the version on each module.

**Where do reports go and which formats matter?**
`target/cucumber-reports`: HTML for people, JSON for tools and CI checks, JUnit XML for Jenkins and Azure DevOps.

## Intermediate

**How do you configure tests for different environments?**
Read every setting in one place (`TestConfig`), from a system property first, then an environment variable, then a default. Never hard-code URLs in steps, and never put secrets in code or properties files; take them from the CI secret store as environment variables.

**How do you run scenarios in parallel safely?**
One browser per scenario (injected `BrowserSession`, no static driver), independent data, and Cucumber's parallel settings (`-Pparallel` sets `cucumber.execution.parallel.enabled=true` with two threads). In CI here the parallel run took about 3.5 s against 9 s sequential.

**Why is the live-page job non-blocking?**
The live page is outside the team's control: it can change, show a banner or block automated traffic. A red build should mean "our code is broken", not "someone else's site changed". So pull requests test the practice copy, and the live check runs weekly, reports, and does not fail the build.

**How do you rerun only failed scenarios?**
The `rerun` plugin writes `feature:line` entries for failures to `rerun.txt`; pass them to `cucumber.features`. Use reruns to gather evidence, not to hide flaky tests.

## Advanced

**What do you put in a CI pipeline for UI tests?**
A fast dry run, unit tests, the UI suite on the browsers and OSs you support (here a matrix of Chrome on Ubuntu and Windows and Firefox on Ubuntu), artifacts with reports and screenshots, read-only permissions, concurrency cancellation for superseded runs, and scheduled checks against real environments.

**Which design patterns does this framework use, and which does it avoid?**
Page Object, Factory (`DriverFactory`), Strategy-like enum (`BrowserType`), value object (`ApplicantDetails` record), dependency injection. It avoids a Singleton driver, because a global browser breaks parallel runs and leaks state.

**How would you scale this to a hundred features?**
Group features by capability, one page object per page or component, shared step classes by domain, tags for suites (smoke, regression), a Grid or cloud provider for browsers, parallel by scenario, and a report with history (Allure or the CI's test view).

## Real-world scenarios

- *The suite takes an hour.* Measure first. Run in parallel, move checks that need no browser to unit or API tests, and keep the UI layer for user journeys.
- *A flaky test blocks releases.* Quarantine it with a tag, fix the cause (usually a wait or shared state), and bring it back. Do not retry it until it passes.
- *A teammate commits a driver binary or a report.* `.gitignore`, a review checklist, and Selenium Manager make it unnecessary.

## Common mistakes

- A static `WebDriver` shared by all tests.
- Hard-coded URLs and credentials.
- Making the build depend on a third-party site.
- Committing build output, drivers or IDE files.

## Official documentation

- Maven Wrapper: https://maven.apache.org/tools/wrapper/
- Cucumber parallel execution: https://cucumber.io/docs/guides/parallel-execution/
- GitHub Actions workflow syntax: https://docs.github.com/actions/using-workflows/workflow-syntax-for-github-actions
- Selenium Grid: https://www.selenium.dev/documentation/grid/
