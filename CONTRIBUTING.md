# Contributing to Melony

Thank you for contributing to Melony. Follow these guidelines to ensure an efficient development and review process.

## Workflow
- Keep pull requests focused on a single fix or feature.
- Test Android changes locally before submitting.
- Avoid introducing unnecessary third-party dependencies.

## Development Setup
- **JDK**: Java Development Kit 17
- **Android SDK**: `compileSdk = 37`, `targetSdk = 36`, `minSdk = 26`
- **C/C++ NDK & CMake**: Android NDK & CMake (for native components under `app/src/main/cpp`)
- **Firebase Config**: Place your Firebase project's `google-services.json` under `app/`

## Build & Test Commands

```bash
./gradlew :app:assembleProdBenchmark
./gradlew :app:assembleProdDebug
./gradlew :app:testProdDebugUnitTest
```

## License Compliance
Melony is licensed under the **GNU General Public License v3.0 (GPLv3)**. All contributions must be compatible with GPLv3.
