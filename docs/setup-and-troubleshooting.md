# Setup and troubleshooting

## Setup

1. Install JDK 25 (Eclipse Temurin is a good default) and check `java -version`.
2. Install Firefox, Chrome or Edge.
3. Clone the repository and run `./mvnw test` (Windows: `.\mvnw.cmd test`). The first run downloads Maven, the libraries and the browser driver.

### IntelliJ IDEA

Open the folder; IntelliJ imports `pom.xml`. Install the "Cucumber for Java" and "Gherkin" plugins. Set the project SDK to 25. Run `RunCucumberTest`, or right-click a scenario in the feature file.

### Eclipse

File > Import > Maven > Existing Maven Projects, then choose the folder. Install "Cucumber Eclipse" from the Marketplace for feature file support. Make sure a Java 25 JRE is set under Window > Preferences > Java > Installed JREs. Run `RunCucumberTest` as a JUnit test.

### VS Code

Install the extensions that `.vscode/extensions.json` recommends (Extension Pack for Java, Cucumber autocomplete). Use the Testing view to run `RunCucumberTest`.

## Troubleshooting

| Problem | Cause | Fix |
| --- | --- | --- |
| `This project needs Java 25 or newer` | Maven Enforcer found an older JDK | Install JDK 25 and point `JAVA_HOME` at it |
| `Unable to obtain: chromedriver` / `NoSuchDriverException` | Selenium Manager could not download the driver (no internet, proxy) or the browser is not installed | Install the browser; allow the driver download sites through your proxy, or download the driver yourself and pass `-Dwebdriver.chrome.driver=/path/to/chromedriver` (or `webdriver.gecko.driver`) |
| A driver version mismatch error | An old driver earlier on the PATH | The build sets `SE_SKIP_DRIVER_IN_PATH=true`; when running from the IDE, remove old drivers from the PATH |
| `Unknown browser 'x'` | Typo in `-Dbrowser` | Use `firefox`, `chrome` or `edge` |
| Undefined step in the report | The feature text does not match any step definition | Run `-Dcucumber.execution.dry-run=true`; Cucumber prints a snippet to copy |
| Timeout waiting for the estimate | The page did not answer within `wait.seconds` | Look at the screenshot in the HTML report; on the live page try `-Dwait.seconds=30` |
| Live run fails at the cookie banner or a locator | The live page changed or blocks automated browsers | Compare the live page with the practice copy; update the page object and the copy together |
| PowerShell ignores `-Dbrowser=chrome` | PowerShell splits the argument at the dot | Quote it: `"-Dbrowser=chrome"` |
| `./mvnw: Permission denied` | The executable bit was lost | `chmod +x mvnw` |
