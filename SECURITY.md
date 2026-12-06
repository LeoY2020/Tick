# Security Policy

## Supported versions

Tick is pre-release software. Security fixes are applied to the `main` branch only;
older builds and forks are not maintained by the project.

| Version | Supported |
| --- | --- |
| `main` branch | Yes |
| Older tags and forks | No |

## Reporting a vulnerability

Please do not open a public issue for a security problem.

Use GitHub's private reporting instead:

1. Open the **Security** tab of this repository.
2. Choose **Report a vulnerability** (GitHub Security Advisories).

If private reporting is unavailable, contact the maintainer through the contact options
listed on their GitHub profile and state that the report is security-related.

## What to include

- Affected platform (iOS, macOS, Android, Windows, HarmonyOS, Linux) and version or commit.
- A description of the issue and its impact.
- Steps to reproduce, ideally a minimal proof of concept.
- Any suggested fix, if you have one.

## What to expect

- An acknowledgement of the report is the goal within seven days.
- The maintainer will confirm whether the issue is in scope and share a rough timeline.
- Credit is given in the advisory once a fix is released, unless you ask to stay anonymous.

## Scope

In scope:

- The applications in this repository and the code they ship.
- Handling of user data stored locally by the apps.
- AI request handling that could leak API keys or user content.

Out of scope:

- Vulnerabilities in third-party SDKs and operating systems; report those upstream.
- Issues that require a jailbroken, rooted or otherwise compromised device.
- Missing hardening headers on development tooling that is never deployed.
