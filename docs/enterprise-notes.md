# Enterprise notes

Why each part of this project is built the way it is, when you would not do it, and what it costs.

## BDD with Cucumber

- **Why enterprises use it:** a shared language between business, development and testing; executable acceptance criteria; living documentation in the HTML report.
- **When not to use it:** when nobody outside the test team reads the features. Then Gherkin is an extra layer over plain JUnit tests, and plain tests are cheaper.
- **Advantages:** readable, reusable steps; tags for suites; good reporting.
- **Disadvantages:** another layer to maintain; step wording drifts into duplicates without review.
- **Scalability:** group features by capability and steps by domain; review step vocabulary like an API.
- **Maintainability:** keep UI details out of features, so a page change never touches them.
- **Performance:** Cucumber's own overhead is small; the browser is the cost.
- **Security:** never put real customer data or credentials in features; this project needs none.

## Page Object Model

- **Why:** one place per page for locators and waits; steps read like the feature.
- **When not to:** throwaway scripts, or a page used by a single test.
- **Trade-offs:** a little more code up front; much less to fix when the page changes. Keep assertions in steps (or in small assertion helpers), not inside page objects, so one page object serves many checks.

## Driver Factory and BrowserType

- **Why:** cross-browser and Grid runs become configuration. CI can choose the browser per matrix leg.
- **When not to:** a tool that only ever targets one browser can construct it directly.
- **Scalability:** the same factory returns `RemoteWebDriver` for Selenium Grid or a cloud provider.

## Dependency injection (PicoContainer) and one browser per scenario

- **Why:** isolation. Each scenario gets fresh objects, so scenarios can run in any order and in parallel.
- **Instead of:** a static or Singleton driver, which leaks state and breaks parallel runs.
- **Cost:** a browser start per scenario (about a second headless). For a large suite that is the right trade for reliability; reuse browsers only with a proven reset between tests.

## Configuration through system properties and environment variables

- **Why:** the same build runs locally, in CI and in containers. Environment variables are how CI systems and Docker pass settings and secrets.
- **Security:** this project has no secrets. In a project that does, read them from environment variables filled by the CI secret store, never from files in git.

## Practice copy vs live site

- **Why:** a build that fails because someone else's site changed teaches the team to ignore red builds. The practice copy makes pull request checks deterministic; the weekly live job still tells you when the real page moves.
- **Trade-off:** the copy can drift from the live page. The rule is to update the copy to match the live page whenever the live job fails for a page change.
- **Ethics and load:** automated traffic against a bank's production site should be rare and light. The live job runs a handful of scenarios once a week.

## CI matrix and reports

- **Why:** proves the tests on the browsers and OSs you claim to support; reports and screenshots as artifacts make failures debuggable without rerunning.
- **Cost:** CI minutes. Three legs of about a minute each is cheap; grow the matrix only for browsers your users have.
