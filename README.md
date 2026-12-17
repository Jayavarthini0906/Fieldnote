# Fieldnote

Fieldnote is a two-screen Android shop visit log. Save a shop name and outcome on the phone, optionally add a note and shop-front photo, then follow each upload from today's list. The demo endpoint runs locally. It sends no shop data over the internet.

## Screen recording

[Watch the Fieldnote demo (46 seconds, MP4)](docs/fieldnote-demo.mp4)

The recording uses sample visits on an Android phone. Banyan Stores syncs on the first attempt. For Lily Corner, I simulate a server failure, find the saved visit under **To sync**, then retry and confirm that both visits are synced.

## Run

Use JDK 17 or 18, Android SDK Platform 35, Build Tools 34.0.0 and an API 26+ emulator or USB-debugging device. Set ANDROID_HOME or configure sdk.dir in local.properties. The first build needs internet access to fetch Gradle and dependencies.

```sh
./gradlew installDebug
```

In Windows PowerShell use `.\gradlew.bat installDebug` instead. Open **Fieldnote** from the app drawer after installation.

## Appearance

Open the settings gear and pick Indigo, Clay or Pine. The choice is saved on the device. Fraunces and DM Sans are bundled with their [SIL Open Font Licenses](app/src/main/assets/licenses), so typography works offline.

The list can show **All**, **To sync** or **Synced** visits. To sync includes pending, uploading and failed visits. At larger text sizes, the tabs become a menu and outcome choices stack vertically. The form asks before discarding a draft. Dates and times follow the device locale and clock preference. The interface is in English.

## Try the failure cases

1. Enable airplane mode and turn off Wi-Fi. Log two visits. Both should appear as Pending. Close and reopen Fieldnote. The visits should still be there.
2. Restore connectivity. Android schedules the uploads. Each visit should eventually show Synced. Job timing depends on Android.
3. Open the settings gear and enable **Simulate server failure**. Dismiss the sheet. Save another visit while online. After the simulated request it should show Failed. The switch stays enabled across restarts.
4. Turn the switch off and tap **Retry now**. Alternatively, wait for WorkManager to retry. Initial backoff is 30 seconds and grows exponentially.
5. To explore interruption, stop the app during Syncing and reopen it. Force-stopping prevents background execution until relaunch. A previously acknowledged UUID can be replayed safely.

## Shop-front photo

Choose **Add shop photo** in the form to launch the system camera. ShopPhoto.kt grants access to a single file through FileProvider. The image stays in private storage, and Room stores its filename. Coil loads a preview. The v1 to v2 migration adds a nullable photo column. Photos are local only. Retaking or discarding a draft can leave unreferenced files. A production version should prune them after checking for saved references.

## Tests

```sh
./gradlew testDebugUnitTest
./gradlew connectedDebugAndroidTest
```

The six JVM tests cover success, failure followed by retry, interrupted Syncing recovery, cancellation after acceptance, skipping synced visits and a second upload while the first is suspended. They exercise the engine with in-memory fakes, not Android scheduling.

Use a clean, unlocked, online test device for the Compose tests. LargeTextTest checks filters and outcome selection at 320 dp and 160% text scaling inside the test. VisitFlowTest checks inline validation and draft protection. Its retry scenario changes the demo setting, creates a Demo Market visit, recreates the activity, verifies failure, then retries through WorkManager. Use a disposable emulator for connected tests because test tooling can uninstall the app.

## How a visit travels through the code

All Kotlin files live in [com.fieldnote](app/src/main/java/com/fieldnote). One activity and one shared screen ViewModel keep the single-module example small.

1. **MainActivity.kt** chooses the list or form and hosts sync settings. **LogVisitScreen.kt** collects input. **VisitsViewModel.kt** keeps the draft UUID, fields and selected outcome in SavedStateHandle. It validates before saving.
2. **Visit.kt** defines the visit and receipt rows. **VisitRepository.kt** writes a Pending row first. **AppDatabase.kt** contains the Room queries. A failed scheduling attempt leaves the row intact.
3. **SyncScheduler.kt** enqueues connected, unique work named for that UUID. Saving B while A uploads creates separate work for B. Normal scheduling keeps existing work. Manual retry replaces failed jobs to bypass their backoff.
4. **SyncWorker.kt** serializes attempts for the same UUID and maps the engine result to WorkManager success or retry. **SyncEngine.kt** knows only its storage and upload interfaces.
5. **RoomSyncStore.kt** claims a row in a transaction. It skips synced rows and allows an interrupted Syncing row to be reclaimed. **FakeVisitApi.kt** waits 1.2 seconds and checks **SyncPreferences.kt**. A simulated failure throws an IOException. Success inserts one receipt per UUID, ignoring conflicts.
6. The engine records Synced after acknowledgement or Failed on an upload error. **VisitsScreen.kt** renders Room updates through Flow. Today's range uses local midnight through the next midnight. Older visits remain eligible for sync.
7. **FieldnoteApplication.kt** wires dependencies manually and re-enqueues outstanding visits at process startup. This repairs a stop between the Room commit and WorkManager enqueue.

## Trade-offs and next steps

- A unique receipt prevents duplicate effects. Upload attempts can repeat. The stub records a receipt only and shares the local database, so it provides no remote backup. Clearing app data removes everything.
- The connectivity label uses Android network validation. WorkManager uses its own connected constraint. Neither guarantees a real server is reachable.
- The list shows today only. Jobs are per visit, which is simple for field use. Large backlogs would benefit from batching.
- Local storage and job scheduling are separate commits. An interrupted enqueue may need a relaunch or manual retry. Locks assume a single app process.
- My first production change would be an authenticated HTTPS endpoint that stores the payload and UUID atomically and distinguishes retryable failures from invalid requests.

## Development

Built with Codex for scaffolding, implementation, review and testing. The design prioritizes storing each visit before scheduling work and making failures reproducible.
