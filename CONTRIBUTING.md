# Contributing

This is a learning repository, so every change should make a concept easier to learn or keep the examples runnable.

## Add or change a scenario

1. Write it in business language in `src/test/resources/features/borrowing-calculator.feature`: what the person does and sees, with no locators, URLs or waits.
2. Put the glue in `src/test/java/io/github/logeshlodi/anzcalculator/steps/`. Keep step definitions thin: they call the page object and assert.
3. Put every locator and wait in `pages/BorrowingCalculatorPage.java`. If the live page and the practice copy differ, change the practice copy (`src/test/resources/practice-site/much-borrow.html`) to match the live page's labels, ids and field order.
4. Every `Then` step must assert something. A scenario that can never fail teaches nothing.
5. Scenarios must not depend on each other, so they can run in parallel.
6. Logic that needs no browser (parsing, configuration) gets a plain JUnit test in `unit/` or next to the class.
7. If the change introduces an interview topic, add or update a question in `docs/interview-prep/`.

## Before you open a pull request

```bash
./mvnw verify -Dbrowser=chrome -Dheadless=true
./mvnw test -Pparallel -Dbrowser=chrome -Dheadless=true
./mvnw test -Dcucumber.execution.dry-run=true
```

On Windows use `mvnw.cmd` and put each `-D` argument in quotes in PowerShell, for example `"-Dbrowser=chrome"`.

## Style

- Java 25, records for value objects, constructor injection, no static mutable state.
- Explain the "why" in a short Javadoc comment.
- No secrets, personal data or real customer data anywhere in the repository.
- Commit messages say what changed and why.
