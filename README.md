# Data Collection

Phase 4 shows today’s submissions. Choose **New submission**, enter a shop name, select an outcome, optionally add a note and a shop-front photo, then save. You can retake or remove the photo before saving.

Submissions persist in Room. The list shows the current local day, newest first. Older records remain stored. A red badge counts pending submissions across all days. Tap it to review the count. A validated connection returning after an outage opens the inline confirmation on the list. Starting online does not prompt. **Later** hides the confirmation until another reconnect or a tap on the badge.

**Sync now** currently displays an availability message and leaves submissions pending. Uploads and live progress are scheduled for Phase 5. Preview single and batch progress in `SyncProgress.kt`.

Each submission has a stable UUID. Only the device creation path assigns a second UUID, `localId`. Records originating elsewhere keep a null local ID. Room stores the attempt count, latest error, last attempt time and successful sync time.

The camera writes to temporary cache. Saving converts the capture to an app-private JPEG at quality 80, with a maximum long edge of 1280 pixels. Room stores the relative file path.

## Run locally

Use JDK 17, Android SDK 35, and a connected device or running emulator on API 23 or higher. Set ANDROID_HOME or configure the SDK in local.properties.

```sh
./gradlew :app:installDebug && adb shell am start -n com.rahulverlekar.datacollection/.MainActivity
```

Run the JVM tests with `./gradlew :app:testDebugUnitTest`. With a device attached, run `./gradlew :data:connectedDebugAndroidTest` for Room and photo tests. To check persistence manually, save a submission with a photo, force-stop the app and reopen it on the same day.

## Modules

- `:app` hosts Compose, Navigation, Hilt and the activity-scoped SharedViewModel. It depends on both other modules.
- `:domain` is pure Kotlin/JVM.
- `:data` is an Android library depending on `:domain`.

The activity owns the shared ViewModel. The host observes StateFlow while started and consumes navigation effects once. Each destination has its own ViewModel. The form calls SaveSubmissionUseCase. The list observes SubmissionRepository and maps domain submissions to display rows.

Use viewModelScope for screen work and LaunchedEffect for composition-bound work. The injected application scope is for process-local tasks that outlive a screen. Its supervisor isolates child failures. Handle expected errors at the call site and propagate cancellation.

## Review the UI

In Android Studio, open the Compose previews under `presentation/components`, `presentation/form` and `presentation/submissions`. Routes collect lifecycle-aware state and effects. Screens accept state and callbacks so previews need no Hilt graph.

Tap Save with an empty form to check validation. A successful save returns to the list and shows a snackbar. Use the saving and loading previews to inspect short-lived states. `SubmissionFeedbackTest` uses a failing repository to verify retry and draft retention.
