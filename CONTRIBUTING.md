# Contributing to Zaynr-Client

[README](README.md) · [Contributing](CONTRIBUTING.md) · [Scope](SCOPE.md) · [History](HISTORY.md) · [Privacy](legal/PRIVACY.md) · [Security](SECURITY.md) · [Third-party notices](legal/THIRD_PARTY_NOTICES.md) · [License](LICENSE)

## Before contributing

Read [README.md](README.md), [SCOPE.md](SCOPE.md) and [LICENSE](LICENSE), then open an issue that describes the change.

## Pull requests

Keep them small and describe the problem, the solution and how it was tested. `./gradlew test` must pass. Every visible text goes in the English and Spanish language files. Every created file starts with the header in [HEADER.txt](legal/HEADER.txt).

## Communication

English, Spanish or any other language is welcome. Review translated text before sending it, so that it says exactly what is meant.

## Builds counter

Every repository keeps `build-counter.properties` in its root, tracked by git, with two counters per version:

- `compiled.<version>` grows by one with every release build, run as `.\gradlew.bat build -PreleaseBuild`. Plain builds and test runs never touch it.
- `published.<version>` grows by one every time `.\gradlew.bat recordPublish` runs, which is done right after a build is published.

A new version starts at zero because its keys do not exist yet. The numbers are written to `build-info.properties` inside the jar, to the `Build-Compiled` and `Build-Published` manifest attributes, to the boot log, and to the output of the debug command (`/zn debug`, `/zg debug`). Only Gradle writes the file; do not edit it by hand.
