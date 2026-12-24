## What this changes

<!-- Which scenario, page object method or document, and what a learner will see differently. -->

## Why

<!-- The concept it teaches, the bug it fixes, or the outdated practice it replaces. -->

## Checks

- [ ] `./mvnw verify -Dbrowser=chrome -Dheadless=true` passes
- [ ] `./mvnw test -Pparallel -Dbrowser=chrome -Dheadless=true` passes
- [ ] Every new `Then` step asserts something
- [ ] Locators stay in the page object, not in step definitions
- [ ] The default run still uses the practice copy, not the live page
- [ ] README, learning roadmap and interview prep updated if needed
- [ ] No secrets, personal data or real customer data
