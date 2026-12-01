# Build Verification

## Core verification

The architecture core was compiled with Java 11-compatible `javac`:

- `LayoutModel.java`
- `ArchitecturalRules.java`
- `LayoutGenerator.java`

Representative generation tests completed successfully:

| Plot | Floors | Bedrooms | Bathrooms | Layout variants |
|---|---:|---:|---:|---:|
| 40×60 ft | 1 | 4 | 3 | 5 |
| 40×60 ft | 2 | 4 | 3 | 5 |
| 50×80 ft | 3 | 8 | 5 | 5 |
| 60×100 ft | 5 | 10 | 6 | 5 |

Generated rooms were checked for positive-area overlap on each floor, excluding intentional site elements such as parking and sitout.

The upgraded `walkthrough.html` JavaScript was syntax-checked with Node.js after replacing Android placeholders with test values.

## Android build

A complete Android Gradle build could not be executed in the packaging environment because Gradle 9.6.0 was not installed and the environment could not download it from `services.gradle.org`.

Open the `DesignHomeAI` directory in Android Studio and allow the project to perform its normal Gradle sync. Then run the `app` configuration on an Android device/emulator.

## Walkthrough runtime dependency

Three.js 0.160.0 is loaded by the WebView from the existing `unpkg.com` module URL, so internet access is required for that module to load.
