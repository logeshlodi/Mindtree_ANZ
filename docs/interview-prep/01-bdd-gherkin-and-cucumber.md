# Interview prep: BDD, Gherkin and Cucumber

Covers `features/borrowing-calculator.feature`, `steps/`, `runner/CucumberRunner.java` and `cucumber.properties`.

## Beginner

**What is BDD, and is Cucumber the same thing?**
Behaviour-Driven Development is a way of agreeing on behaviour with examples before building it, in words the business, developers and testers share. Cucumber is a tool that runs those examples as tests. You can use Cucumber without doing BDD (many teams do), and you can do BDD without Cucumber.

**What are Feature, Scenario, Background and Scenario Outline?**
A Feature groups scenarios about one capability. A Scenario is one example with Given (context), When (action) and Then (outcome). A Background holds Given steps shared by every scenario in the file; here it opens the calculator. A Scenario Outline runs the same steps once per row of its Examples table.

**What is a step definition?**
A Java method annotated with `@Given`, `@When` or `@Then` whose expression matches a step's text. `@When("I enter {int} as monthly living expenses only")` matches "I enter 2500 as monthly living expenses only" and passes 2500 as an `int`.

**What does a dry run do?**
`-Dcucumber.execution.dry-run=true` matches every step to a definition without running them. It finds undefined or ambiguous steps in seconds, with no browser. CI runs it first.

## Intermediate

**Cucumber Expressions or regular expressions?**
Cucumber Expressions (`{int}`, `{string}`, optional text) are easier to read and convert types for you. Regular expressions are still supported for unusual patterns. The 2022 version of this project matched a whole URL with an escaped regex; the new step "I open the borrowing calculator" keeps the URL out of the feature entirely.

**When do you use a data table, and when a Scenario Outline?**
A data table passes structured data to one step (here, all ten form fields). An outline runs the whole scenario several times with different values (here, two living expense amounts). Use an outline when the examples are the point; use a table when one example needs a lot of data.

**How do you share state between step classes?**
Dependency injection. Cucumber's PicoContainer creates one instance of each constructor-injected object per scenario, so `BorrowingCalculatorSteps` and `BrowserHooks` share the same `BrowserSession`. Static fields would leak between scenarios and break parallel runs.

**What are tags for?**
Selecting and grouping scenarios: `-Dcucumber.filter.tags="@smoke and not @wip"`. Hooks can also be limited to tags (`@After("@ui")`).

## Advanced

**Why move from `@RunWith(Cucumber.class)` to the JUnit Platform?**
`cucumber-junit` (the JUnit 4 runner) is deprecated. `cucumber-junit-platform-engine` with a `@Suite` class runs natively in Maven, Gradle and IDEs, supports parallel execution and reads settings from `cucumber.properties` or `-D`.

**How do you keep feature files maintainable at scale?**
Write in business language (no locators, URLs or waits); keep one level of abstraction per scenario; reuse steps through clear, parameterised wording; review features with the business; and delete scenarios that no longer describe real behaviour.

**What makes a scenario independent?**
It sets up its own data and browser and assumes nothing about what ran before. The 2022 version had one scenario that relied on the state from its own earlier steps; it is now three scenarios that can run in any order or at the same time.

## Real-world scenarios

- *The business wants to review tests.* Publish the HTML report, and keep features readable enough that a product owner can read them without code.
- *A step is reused with slightly different wording.* Prefer one well-worded step with a parameter over three near-duplicates.
- *A scenario fails only when the whole suite runs.* Look for shared state: statics, a shared browser, test data used by two scenarios.

## Common mistakes

- UI details in features ("click the button with id btnBorrowCalculater").
- `Then` steps that print instead of asserting. The 2022 version printed the estimate and never checked it.
- Huge scenarios that test everything at once.
- One giant step class.

## Official documentation

- Gherkin reference: https://cucumber.io/docs/gherkin/reference/
- Cucumber Expressions: https://github.com/cucumber/cucumber-expressions
- JUnit Platform engine: https://github.com/cucumber/cucumber-jvm/tree/main/cucumber-junit-platform-engine
- PicoContainer DI: https://github.com/cucumber/cucumber-jvm/tree/main/cucumber-picocontainer
