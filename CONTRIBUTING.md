# Contributing to Tick

Thanks for your interest in Tick. The project is a to-do app built around goals and
infinitely nested tasks, with a separate native implementation per platform, so most
contributions touch exactly one directory.

## Repository layout

| Directory | Platform | Stack |
| --- | --- | --- |
| `ios/` | iOS | Swift / SwiftUI |
| `macos/` | macOS | Swift / SwiftUI |
| `android/` | Android (8 skins) | Kotlin / Jetpack Compose |
| `windows/` | Windows | C# / WinUI 3 |
| `harmonyos/` | HarmonyOS | ArkTS / ArkUI |
| `linux/` | Linux | C++ / Qt 6 |

## Before you start

- Open an issue first for anything larger than a bug fix, so the design can be discussed
  before code is written.
- Read [CODE_OF_CONDUCT.md](CODE_OF_CONDUCT.md). It applies to issues, pull requests and
  every other project space.
- Do not introduce paid services, licence-gated SDKs, telemetry or subscription flows.
  Tick is free software and stays that way.

## Workflow

1. Fork the repository and branch from `main`, using `feat/your-topic` or `fix/your-topic`.
2. Keep each pull request to one platform where possible.
3. Build and test the platform you touched; each platform directory has its own README.
4. Open the pull request against `main` and describe what changed and how you verified it.

## Commit messages

Use `type(scope): summary`, for example:

- `feat(android): add skin preview screen`
- `fix(ios): keep progress values after reordering tasks`
- `ci(windows): pin .NET SDK version`
- `chore: bump version to 1.0.0`

Allowed types: `feat`, `fix`, `chore`, `ci`, `docs`, `refactor`, `test`.
Scope is the platform directory name, or omitted for repository-wide changes.

## Platform notes

- **Windows**: builds and tests run on GitHub Actions (`windows-latest`), so no local
  Visual Studio or WinUI toolchain is required.
- **HarmonyOS**: the build depends on Huawei's closed-source DevEco Studio and SDK and
  cannot compile on public runners. State the DevEco Studio version you used.
- **iOS / macOS**: unsigned builds only. Never commit signing certificates, provisioning
  profiles or API keys.

## Reporting bugs and requesting features

Use the issue templates. A useful bug report names the platform, the version or commit,
the expected result and the steps to reproduce it.
