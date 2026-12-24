# Interview prep: Selenium locators, waits and page objects

Covers `pages/BorrowingCalculatorPage.java`, `driver/` and `hooks/BrowserHooks.java`.

## Beginner

**How does Selenium 4 find the browser driver?**
Selenium Manager, built in since 4.6, detects the installed browser and downloads the matching driver. That is why this project no longer ships `chromedriver.exe` and `geckodriver.exe`: committed drivers break on the next browser update and only work on one OS.

**What locator strategies are there, and which do you prefer?**
id, name, CSS selector, XPath, link text, class name, tag name. Prefer a dedicated test attribute or a stable id, then a label or accessible name, then CSS. Use XPath for things CSS cannot express, such as "the input after this label". Avoid position (`[3]`) unless the page gives you nothing else, as here, where the live page's inputs have generated ids.

**Implicit or explicit waits?**
An explicit wait (`WebDriverWait` with a condition) waits for one specific thing. An implicit wait applies to every `findElement`. Use explicit waits and do not mix the two. Never use `Thread.sleep` for synchronisation: the 2022 version slept 3 seconds; now it waits until the estimate or the message appears.

**How do you work with a dropdown?**
`new Select(element)` then `selectByVisibleText`, `selectByValue` or `selectByIndex`. The 2022 version always called `selectByIndex(0)`, so the feature's value was ignored. It now selects by the text the user sees.

## Intermediate

**What is the Page Object Model and why use it?**
One class per page that owns its locators and offers methods named after what the user does (`enter`, `workOutHowMuchICouldBorrow`, `startOver`). When the page changes, one class changes. Step definitions stay readable.

**What is a fluent page object?**
Methods return the page (or the next page), so calls chain: `calculator.enter(details).workOutHowMuchICouldBorrow()`.

**`getText()` returns an empty string. Why?**
`getText()` returns only visible text. If the element is hidden, or the text is in a collapsed region, read the `textContent` DOM property instead, as `textOf` does here.

**How do you deal with an optional pop-up such as a cookie banner?**
Look for it with `findElements` (which returns an empty list rather than throwing), and close it only if it is there. The 2022 version used `findElement` and failed whenever the banner was not shown.

**How do you capture evidence on failure?**
An `@After` hook checks `scenario.isFailed()`, takes a screenshot with `TakesScreenshot` and attaches it with `scenario.attach`. The hook also always quits the browser, in a `finally` block.

## Advanced

**How do you support several browsers and a Grid?**
A `BrowserType` enum and a `DriverFactory` that builds the right options. With `selenium.remote.url` set, the factory returns a `RemoteWebDriver` instead, so the same tests run on a Grid or a cloud provider without code changes.

**How do you make UI tests reliable in CI?**
Test a page you control (here, the practice copy), use explicit waits for real conditions, give each test its own browser, run headless with a fixed window size, keep evidence on failure, and run checks against the real site separately and non-blocking.

**`file:` URL works locally but not on a Grid. Why?**
The browser runs on another machine (or container) and opens `file:` on its own disk. Serve the page over HTTP from somewhere the Grid can reach, or point the tests at a hosted URL.

## Real-world scenarios

- *The live site changed and tests broke.* Check the live page with dev tools, update the locators in the page object, update the practice copy to match, and rerun both.
- *Tests pass locally and fail in CI.* Usually timing (headless is faster or slower), window size, a missing font, or a pop-up only CI sees. The screenshot on failure tells you which.
- *The site blocks automated browsers.* Do not try to get around it. Test a copy you control, and agree a test environment with the site owner.

## Common mistakes

- `Thread.sleep` instead of a wait for a condition.
- Typing without clearing the field first.
- Quitting the browser in the last step, so a failure earlier leaves it running.
- Absolute XPath copied from dev tools (`/html/body/div[3]/...`).

## Official documentation

- Selenium documentation: https://www.selenium.dev/documentation/
- Selenium Manager: https://www.selenium.dev/documentation/selenium_manager/
- Waits: https://www.selenium.dev/documentation/webdriver/waits/
- Page object models: https://www.selenium.dev/documentation/test_practices/encouraged/page_object_models/
