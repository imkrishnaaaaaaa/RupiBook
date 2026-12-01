# RupiBook Android handoff

Read this first, then `PRD_PLAN.md` (top progress table and Part 13) and `docs/android-review.md` section 16.
Last updated 2026-12-02.

## Where things stand

- Branch `feat/native-android`. Last pushed commit `5a1b911`. The next commit (written by the owner from the staged files) holds everything listed in "What landed" below.
- App: native Android in `android-native/` (Kotlin, Compose). Web PWA in `app/`. Data in Supabase, project ref `isqvbtclykhixguxtlkd`.
- Progress bar in `PRD_PLAN.md`: 47% of the planned app.
- Live database: migrations 001 to 003 are applied. Migration `supabase/migrations/004_income_moves_balances.sql` is written but NOT applied. The owner runs it. Until then income, moves and "Set balance" only work in demo mode.

## Owner rules for every agent

- Never `git commit` or `git push`. Stage only. The owner commits. No co-author or "Generated with" lines.
- Never publish or share the work: no gists, artifacts, links, PRs to other repos, posts.
- The repo is public. Never write secrets, the DB password or personal data into tracked files. `data_backup/` and `expense_backup.csv` stay ignored.
- Never edit migrations 001 to 004 once applied. New server changes go in a new numbered migration, written as a test run file and a real run file for the owner.
- Never log into the owner's Google account on the emulator.
- Anything that can lose data or is hard to undo: stop and ask.
- End every reply with "Next work items, in order", owner steps in their own group.
- Plain words, short sentences, no em dashes in chat or files.

## Versions (the build is fixed on these, do not bump casually)

| Tool | Version | Where |
|---|---|---|
| Gradle wrapper | 8.14.3 | `android-native/gradle/wrapper/gradle-wrapper.properties` |
| Android Gradle Plugin | 8.13.0 | `android-native/gradle/libs.versions.toml` |
| Kotlin | 2.3.20 | same |
| KSP | 2.3.14 | same |
| Compose BOM | 2026.01.01 | same |
| Room | 2.8.4 (KSP, exportSchema on) | same |
| Ktor client | 3.3.3 (OkHttp engine, mock engine in tests) | same |
| kotlinx serialization | 1.13.0 | same |
| kotlinx coroutines | 1.11.0 | same |
| kotlinx datetime | 0.7.1-0.6.x-compat | same |
| compileSdk / targetSdk / minSdk | 36 / 36 / 26 | `android-native/app/build.gradle.kts` |
| Java target | 17 | same |
| JDK that runs Gradle | 21 (any 17 or newer works) | `java -version` |

Upgrade order if ever needed: Kotlin and Compose first, then KSP, then AGP. Keep build and tests green after each step.

## What must be present on the machine

- Android SDK at `~/Library/Android/sdk` with platform 36, build tools, platform-tools (`adb`), emulator and an arm64 system image.
- `android-native/local.properties` with `sdk.dir` (Android Studio writes it).
- The Supabase URL and anon key are build config fields in `app/build.gradle.kts`. The anon key is public by design (row level security protects data). No other secret is needed for debug builds.
- Release signing needs 4 secrets in CI. The owner has not set them yet.

## Setting up a Linux PC (x86_64, Ubuntu or Debian)

1. JDK 21: `sudo apt install openjdk-21-jdk`, then check `java -version`.
2. Android command line tools: download "Command line tools only" for Linux from developer.android.com/studio, unzip to `~/Android/Sdk/cmdline-tools/latest/`.
3. Add to `~/.bashrc`, then open a new terminal:
   ```
   export ANDROID_HOME=$HOME/Android/Sdk
   export PATH=$PATH:$ANDROID_HOME/cmdline-tools/latest/bin:$ANDROID_HOME/platform-tools:$ANDROID_HOME/emulator
   ```
4. SDK packages. Linux PCs need the x86_64 image. The owner's Mac uses arm64, which does not run on x86_64.
   ```
   yes | sdkmanager --licenses
   sdkmanager "platform-tools" "platforms;android-36" "build-tools;35.0.0" "emulator" \
     "system-images;android-36;google_apis_playstore;x86_64"
   ```
5. The emulator needs KVM: `sudo apt install qemu-kvm`, `sudo adduser $USER kvm`, log out and in, then `ls -l /dev/kvm` must work.
6. Create the emulator:
   `avdmanager create avd -n rupi_test -k "system-images;android-36;google_apis_playstore;x86_64" -d pixel_6`
   Start it with `emulator -avd rupi_test &`. Use this name wherever this file says `avanti_test`.
7. Clone the repo, check out `feat/native-android`, create `android-native/local.properties` with one line `sdk.dir=/home/<you>/Android/Sdk`.
8. From `android-native/`: `./gradlew :app:assembleDebug`. The wrapper downloads Gradle 8.14.3 and every library version in the table above. Do not change any of them.
9. On Linux, `~/Library/Android/sdk` in this file means `$ANDROID_HOME`.

## Test login

The test account's email and password are never written in this repo, because the repo is public. Ask the owner for them privately and keep them only on your machine (for example in `android-native/.env.local`, which git ignores). Most checks need no login: demo mode covers the screens, and `SyncTest` covers sync with a fake server. A real login is only needed to check sync against the live server.

## Build and test

All from `android-native/`:

```
./gradlew :app:assembleDebug            # debug APK in app/build/outputs/apk/debug/
./gradlew :app:testDebugUnitTest        # 61 JVM tests, about 30 s
./gradlew :app:connectedDebugAndroidTest  # 13 emulator tests, needs a running emulator
```

- `connectedDebugAndroidTest` uninstalls the app when it finishes. Install again before manual checks.
- Count results from the XML files, not the console: `app/build/test-results/testDebugUnitTest/*.xml` and `app/build/outputs/androidTest-results/connected/debug/`.
- Emulator tests: `MigrationTest` (Room 2 to 5 keep rows), `PruneTest`, `SyncTest` (real sync code against an in-memory fake Supabase built on the Ktor mock engine), `BackupTest`.
- `SyncTest` passes a cancelled scope to the repository, so background syncs never race the test. Keep that when adding tests.

## Room database rules

- Current version 5. AutoMigrations 2 to 3, 3 to 4, 4 to 5. Schemas in `android-native/app/schemas/com.rupibook.app.data.local.AppDatabase/`.
- When you change an entity, bump the version and add the AutoMigration in the same change, before any build. A build in between rewrites the old schema JSON and makes the migration test pass falsely. Check `git diff` on the old schema file after building, it must be empty.
- Add a `migrateNToN+1KeepsRows` test each time.

## Emulator

- AVD `avanti_test` works (arm64, host GPU, 60 Hz only). `Pixel_9` fails with "unknown skin".
- Start: `~/Library/Android/sdk/emulator/emulator -avd avanti_test &`, then `adb devices` until it shows `device`.
- Install and open: `adb install -r app/build/outputs/apk/debug/app-debug.apk` then `adb shell am start -n com.rupibook.native/com.rupibook.app.MainActivity`.
- Cold start takes about 25 s before taps work.
- Demo mode (debug builds only): on the login screen tap the "RupiBook" title. Demo never talks to the server, so it can not prove sync. Use `SyncTest` for that.
- Reset app data: `adb shell pm clear com.rupibook.native`.
- Screen 1080x2400. Bottom tabs at about y=2265: Home x=200, Add x=540, Money x=880. Bell (894,206), avatar for Settings (995,212).
- Quirks: fast `input swipe` (300 ms) is often dropped, use 1200 ms. Taps can fall through dialogs. uiautomator does not list placeholder text inside input boxes. A toast closes in a few seconds, so tap Undo right after the action. Extra Back presses leave the app.
- Large text check: `adb shell settings put system font_scale 2.0`, and set it back to `1.0` after.
- The emulator is slow on its own (Android Settings also drops frames). Judge smoothness on a real phone only.

## What landed in this commit (2026-12-01 and 2026-12-02)

- Categories, subcategories and payment methods screens (PRD 13.22).
- Income: Add has Expense, Income and Move. Home shows money in and out.
- Accounts as the way you pay, Cash in hand, Count my cash, Set balance, moves between own accounts (PRD 13.24). Method row removed.
- Tabs: Home, Add (centre), Money (PRD 13.25). Khata and Ask AI join when built.
- Sync fixes R1 to R10 from `docs/android-review.md` section 16. R1 was critical: every phone upload sent "₹123" and the server refused it.
- Sync tests against a fake server, migration tests, cleanup test, backup test.
- Weekly backup: JSON of every phone table in `Downloads/RupiBook`, newest 4 kept, "Back up now" in Settings. No restore screen.
- UX: swipe left to delete with Undo, "Discard changes?" on the edit sheets, layouts checked at 2x text, "Set balance" or "Set amount owed" on accounts never set.
- Investments first version: Money tab card plus an add and edit sheet for FD, RD, bond and SIP with payout schedule, on the live `holdings` table from migration 003 (Room version 5).
- Smoothness: highest refresh rate requested, baseline profile installer.

## Not verified yet (check these first)

1. Investments screens on the emulator: add an FD (1,00,000 at 7.5%, quarterly payout), edit, delete with Undo, Discard prompt. The code builds and the math and sync tests pass, but no one has opened the screen.
2. Sync fixes against the real server, after the owner applies 004.
3. Undo after a swipe delete, tapped on a device. The same restore function works from the edit sheet.
4. Fast swipe on a real phone. The pager (tab swipe) and row swipe share the left swipe. Material guidance says bottom tabs should not swipe. Ask the owner whether to turn tab swiping off.
5. Backup on Android 8 and 9 (writes to the app's own folder there, which uninstall deletes).
6. 120 Hz and animation feel on the owner's phone.

## Known small gaps (deferred)

- "Discard changes?" forgets that a field changed after a screen rotation.
- Home's budget ring text spills a little at 2x text.
- Tags picked before switching to Move come back in Expense. Income starts on the last spending account.
- Deleting an account leaves its moves showing "Account to Cash in hand".
- Review items R11 to R18 in `docs/android-review.md` (minor).
- Holdings: no `holding_transactions`, NAV fetch, XIRR on screen, SMS rules or "Mark as received". `account_id` is not sent yet.
- `docs/android-review.md` was being edited by another session. It does not yet mark R1 to R10 as fixed.

## Next work items, in order

1. Check the "Not verified" list above on the emulator.
2. Investments, part 2: "Mark as received" (`holding_transactions`), XIRR, fund NAV from AMFI.
3. Premium animations design pass with the owner, judged on the owner's phone.
4. SMS capture helper app (M5, needs the owner's phone).
5. Cards and benefits (in Money), Khata, QR pay, Ask AI, loans, insurance, goals (PRD 13.23).

Owner steps (they may skip for now): run the categories cleanup SQL, run migration 004 (test run, then real run, regenerate both files from `supabase/migrations/004_income_moves_balances.sql` if the scratch copies are gone), commit and push, Play Protect message, 4 signing secrets, logo.
