# Security policy

This is a learning project with no production deployment, but security issues still matter, because people copy its patterns.

## Supported versions

Only the `main` branch is maintained.

## Reporting a vulnerability

Please do not open a public issue for a security problem. Use GitHub's private reporting instead: on the repository page open **Security**, then **Report a vulnerability**. Include what you found, where, and how to reproduce it.

Examples of what to report:

- A secret, token or personal data committed anywhere, including history.
- A dependency with a known vulnerability that Dependabot has not flagged.
- An example that teaches an unsafe pattern.

## What the project already does

- The calculator needs no login, so the project holds no credentials of any kind.
- Dependabot checks Maven and GitHub Actions dependencies weekly.
- Workflows run with read-only repository permissions, and `SE_AVOID_STATS` stops Selenium Manager from sending usage statistics from CI.
- Browser drivers are not committed: Selenium Manager downloads them from the official sources.
- The default run uses a local practice page, so CI sends no automated traffic to the bank's site. The live job runs once a week and on demand only.
