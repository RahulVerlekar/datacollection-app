# Data Collection

Phase 2 shows today’s submissions. Choose **New submission**, enter a shop name, select an outcome, optionally add a note and a shop-front photo, then save. You can retake or remove the photo before saving.

This is a UI preview. Submissions live in memory and photos use the app cache. Use test data only. Room persistence and sync will follow in later phases.

## Run locally

Use JDK 17, Android SDK 35, and a connected device or running emulator on API 23 or higher. Set ANDROID_HOME or configure the SDK in local.properties.

```sh
./gradlew :app:installDebug && adb shell am start -n com.rahulverlekar.datacollection/.MainActivity
```

Run the JVM tests with `./gradlew :app:testDebugUnitTest`.

## Modules

- `:app` hosts Compose, Navigation, Hilt and the activity-scoped SharedViewModel. It depends on both other modules.
- `:domain` is pure Kotlin/JVM.
- `:data` is an Android library depending on `:domain`.

The activity owns the shared ViewModel. The host observes StateFlow while started and consumes navigation effects once. Each destination has its own ViewModel.

Use viewModelScope for screen work and LaunchedEffect for composition-bound work. The injected application scope is for process-local tasks that outlive a screen. Its supervisor isolates child failures. Handle expected errors at the call site and propagate cancellation.

## Review the UI

In Android Studio, open the Compose previews under `presentation/components`, `presentation/form` and `presentation/submissions`. Routes collect lifecycle-aware state and effects. Screens accept state and callbacks so previews need no Hilt graph.

Tap Save with an empty form to check validation. A successful save returns to the list and shows a snackbar. The in-memory store completes immediately, so use the saving and loading previews for those states. `SubmissionFeedbackTest` uses a failing store to verify retry and draft retention.
