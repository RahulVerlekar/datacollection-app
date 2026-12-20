# Data Collection

Phase 1 provides a single Compose activity with two placeholder destinations. Open **New submission** and use Back to return to the list. Data entry, persistence and sync are still pending.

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

The activity owns the shared ViewModel. The host observes StateFlow while started and consumes navigation effects once. Screen-specific state belongs in destination ViewModels when the screens are implemented.

Use viewModelScope for screen work and LaunchedEffect for composition-bound work. The injected application scope is for process-local tasks that outlive a screen. Its supervisor isolates child failures. Handle expected errors at the call site and propagate cancellation.
