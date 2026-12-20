# Data Collection

Log shop visits offline and review today’s submissions. Choose **New submission**, enter a shop name, select an outcome, optionally add a note and a shop-front photo, then save. You can retake or remove the photo before saving.

Submissions persist in Room. The list shows the current local day, newest first. Older records remain stored. A red badge counts pending submissions across all days. Tap it to review the count. A validated connection returning after an outage opens the inline confirmation on the list. Starting online does not prompt. **Later** hides the confirmation until another reconnect or a tap on the badge.

When online, saving queues only the new submission. **Sync now** queues the pending IDs captured at confirmation. A single WorkManager chain serializes both paths. The app shows an indeterminate progress bar for one upload and a completed count for a batch.

A timeout or HTTP 5xx gets one immediate retry. HTTP 4xx responses, other connection errors and exhausted retries leave the submission pending. Tap a failed submission to inspect the last error, attempt count and time, then retry it individually. When connectivity drops, the batch stops. Remaining submissions wait for confirmation.

Each submission has a stable UUID. Only the device creation path assigns a second UUID, `localId`. Records originating elsewhere keep a null local ID. Room stores the attempt count, latest error, last attempt time and successful sync time.

The camera writes to temporary cache. Saving converts the capture to an app-private JPEG at quality 80, with a maximum long edge of 1280 pixels. Room stores the relative file path.

## Run the demo

Use JDK 17, Android SDK 35, and a connected device or running emulator on API 23 or higher. Set ANDROID_HOME or configure the SDK in local.properties.

```sh
./gradlew :app:installDebug && adb shell am start -n com.rahulverlekar.datacollection.demo/com.rahulverlekar.datacollection.MainActivity
```

Without a webhook URL, **Data Collection Demo** uses a local stub. Offline submissions still wait for confirmation after reconnection. Successful demo uploads show **Synced · Local demo**. No data leaves the device. The demo uses its own app ID and database so it cannot mark real submissions as synced.

### Optional webhook

To test HTTP delivery, add `WEBHOOK_URL=https://webhook.site/<your-unique-id>` to the untracked `local.properties` file and rebuild. Use synthetic data only. Webhook.site captures requests and the endpoint can be extracted from a configured APK. Keep that APK private. A configured endpoint that fails follows the normal retry policy. It never falls back to simulated success.

```sh
./gradlew :app:installDebug && adb shell am start -n com.rahulverlekar.datacollection/.MainActivity
```

The Retrofit client posts a JSON part named `submission` and an optional JPEG named `photo`. The submission UUID is also sent as `Idempotency-Key`. Local IDs, filesystem paths and sync metadata stay on the device. A 2xx response maps to the original ID. Webhook.site has no deduplication guarantee, so a lost response can produce duplicate captures.

### Verify

Run the JVM tests with `./gradlew :app:testDebugUnitTest :data:testDebugUnitTest`. With a device attached, run `./gradlew :data:connectedDebugAndroidTest` for Room and photo tests. To check persistence manually, save a submission with a photo, force-stop the app and reopen it on the same day.

## Modules

- `:app` hosts Compose, Navigation, Hilt and the activity-scoped SharedViewModel. It depends on both other modules.
- `:domain` is pure Kotlin/JVM.
- `:data` is an Android library depending on `:domain`.

The activity owns the shared ViewModel. The host observes StateFlow while started and consumes navigation effects once. Each destination has its own ViewModel. The form calls SaveSubmissionUseCase. The list observes SubmissionRepository and maps domain submissions to display rows.

Use viewModelScope for screen work and LaunchedEffect for composition-bound work. The injected application scope is for process-local tasks that outlive a screen. Its supervisor isolates child failures. Handle expected errors at the call site and propagate cancellation.

## Review the UI

In Android Studio, open the Compose previews under `presentation/components`, `presentation/form` and `presentation/submissions`. Routes collect lifecycle-aware state and effects. Screens accept state and callbacks so previews need no Hilt graph.

Tap Save with an empty form to check validation. A successful save returns to the list and shows a snackbar. Use the saving and loading previews to inspect short-lived states. `SubmissionFeedbackTest` uses a failing repository to verify retry and draft retention.

## What I would change next

Replace the capture endpoint with an authenticated API that enforces idempotency and returns the stored ID. Move the confirmed batch membership into Room so queue creation and submission state changes can share a transaction. Add cleanup for abandoned photo drafts.
