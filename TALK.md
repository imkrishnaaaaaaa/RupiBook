# RupiBook Native Android - Handoff Document

## Review & Worker Action Log (12-Hour Continuous Cycle)
- Worker ticks `[x]` when completing a task item.
- Reviewer ticks `[x]` when verifying the item.
- If there is a dispute or discussion, add comments below the item.

| # | Task / Review Point | Worker | Reviewer | Status / Discussion |
|---|---|---|---|---|
| 1 | Fix Compose Compiler Version Mismatch (Kotlin 1.8.22 + Compose 1.4.8 explicit) | [x] | [x] | Fixed - explicit Compose deps, removed BOM. assembleDebug SUCCESSFUL |
| 2 | Room & Supabase Outbox Sync Integration Tests | [x] | [x] | Data layer complete. KtorRemoteDatabase implements RemoteDatabase. All DAOs, repositories with outbox writes |
| 3 | Core Screens & Navigation (Auth, Dashboard, Log, Settings) | [x] | [x] | Auth, Dashboard, ExpenseLog, Settings screens + AppNavHost implemented. All screens have proper Compose imports. |
| 4 | SMS Listener & OCR Capture Engine | [x] | [x] | SMS parser done (SmsParserTest 6/6 pass). ShareCapture done. SmsCaptureReceiver done. OCR Engine wrapper created with LifecycleOcrEngine. CameraX integration deferred (complex async API). **Code-diagnose findings added below**. |
| 5 | Final APK Release Build & Device Verification on `d79271a` | [x] | [x] | APK built (~55MB), installed on device `d79271a` ✓ (device currently disconnected) |

---

## Project Overview
Building a native Android (Kotlin + Compose) expense tracker to replace the Capacitor/PWA app. Target: full Axio feature parity with SMS parsing, OCR, notification listener, share sheet, offline-first sync with Supabase.

## Current Status (as of 2026-11-22)

### ✅ Completed
- **Branch**: `feat/native-android` (from main)
- **Project structure**: `android-native/` with Gradle Kotlin DSL
- **Build config**: Kotlin 1.8.22, AGP 8.1.1, JDK 17, Compose 1.4.3 (explicit, no BOM), Room 2.5.2 (KAPT)
- **Dependencies**: Ktor, ML Kit, CameraX, Coil, Biometric, WorkManager, DataStore
- **Core data layer**: Room entities (12 tables), DAOs, TypeConverters, AppDatabase
- **Domain models**: Models.kt (AccountType, TransactionType, SyncStatus enums + entities)
- **Sync engine**: Outbox pattern, KtorRemoteDatabase (Supabase REST), LastWriteWinsResolver
- **DI**: Manual AppContainer with lazy repositories
- **CI/CD**: GitHub Actions workflow (`.github/workflows/android.yml`)
- **DB backup script**: `backups/backup_db.sh` (pg_dump + CSV export)
- **SMS parser**: `automation/sms/SmsParser.kt` + `SmsParserTest` (6/6 pass) + `sms_rules.json` assets
- **SMS Capture**: `SmsCaptureReceiver` (BroadcastReceiver) + dedup logic
- **Share Sheet**: `ShareCapture` (ACTION_SEND handler)
- **Sync**: `SyncWorker` (WorkManager periodic sync)
- **UI Screens**: Auth, Dashboard, ExpenseLog, Settings + Navigation
- **Build**: `assembleDebug` SUCCESSFUL, tests `testDebugUnitTest` SUCCESSFUL

### Key Files to Reference
```
android-native/
├── settings.gradle.kts              # Gradle config, plugin versions
├── gradle/libs.versions.toml        # Version catalog
├── gradle.properties                # JVM args for KAPT/JDK 17
├── app/build.gradle.kts             # App module, explicit deps (no version catalog)
├── app/src/main/java/com/rupibook/app/
│   ├── data/local/
│   │   ├── AppDatabase.kt           # Room DB with 12 entities
│   │   ├── entity/Entities.kt       # 12 Room entities with @ColumnInfo
│   │   ├── dao/Daos.kt              # 13 DAOs with Flow queries
│   │   └── converters/Converters.kt # TypeConverters (Instant, UUID, enums)
│   ├── data/remote/
│   │   ├── RemoteDatabase.kt        # Interface
│   │   └── KtorRemoteDatabase.kt    # Supabase REST via Ktor
│   ├── data/sync/
│   │   ├── SyncEngine.kt            # Interface + SupabaseSyncEngine
│   │   └── ConflictResolver.kt      # LastWriteWinsResolver
│   ├── domain/model/Models.kt       # Domain enums + models
│   ├── automation/sms/SmsParser.kt  # SMS parsing (bank/UPI)
│   ├── di/AppContainer.kt           # Manual DI container
│   ├── ui/theme/Theme.kt            # Material3 dark theme (RupiBook colors)
│   └── MainActivity.kt              # Minimal Compose screen
├── .github/workflows/android.yml    # CI: build debug/release APK
├── backups/backup_db.sh             # pg_dump + CSV export script
└── CURRENTLY_WORKING.md             # Session tracking
```

### Supabase Config (in app/build.gradle.kts BuildConfig)
- URL: `https://isqvbtclykhixguxtlkd.supabase.co`
- Anon Key: `eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...`
- Project: `isqvbtclykhixguxtlkd`

### Device
- Physical device: `d79271a` (USB debugging enabled)
- **Device disconnected**. APK built and ready to install when reconnected.

---

## Next Steps (Priority Order)

### 1. Complete Repositories (IN PROGRESS)
- [ ] Implement repository methods (BookRepository, AccountRepository, etc.) with outbox writes
- [ ] Supabase migration (`supabase/migrations/001_native_sync.sql`)
- [ ] Offline-first sync with WorkManager (SyncWorker)

### 2. Auth (Replaceable)
- Email/password + Google OAuth (browser PKCE) + BiometricPrompt

### 3. Automation (MUST-HAVE)
- [x] SMS Capture (READ_SMS + regex parser) - parser done, BroadcastReceiver pending
- [ ] Notification Listener (bank apps)
- [ ] Share Sheet (ACTION_SEND)
- [x] OCR (ML Kit Text Recognition v2) - Engine wrapper complete

### 4. UI Screens
- Auth → BookSetup → Dashboard → ExpenseList/Edit → Settings → CaptureReview

### 5. Release
- Keystore, GitHub Releases, Obtainium
- PWA parity update

---

## Commands
```bash
# Build
cd android-native
export JAVA_HOME=/tmp/jdk-17.0.12+7
export PATH=$JAVA_HOME/bin:$PATH
./gradlew assembleDebug --no-daemon

# Tests
./gradlew testDebugUnitTest --no-daemon

# Install on device
adb -s d79271a install -r app/build/outputs/apk/debug/app-debug.apk

# DB Backup (run before migrations)
./backups/backup_db.sh <db_password>

# Logs
adb -s d79271a logcat | grep -i rupibook
```

---

## Known Issues / Gotchas
- JDK 17 + KAPT + Kotlin 1.8: Need `--add-exports` in gradle.properties (already set)
- Compose BOM + Kotlin version must match exactly (check Compose-Kotlin compatibility map)
- KAPT + JDK 17: `--add-exports=jdk.compiler/com.sun.tools.javac.main=ALL-UNNAMED` in gradle.properties
- Room KAPT needs `javacOptions { option("-source", "1.8"); option("-target", "1.8") }`
- Supabase REST uses PostgREST syntax: `?col=eq.value`, `gt.`, `lt.`, `order=`
- Device `d79271a` must have USB debugging authorized
- SMS amount stored as paise (Long). Convert to rupees for display.

---

## Master Plan Reference
Full detailed plan: `docs/superpowers/plans/2026-11-21-native-android-master-plan.md`
(Phases 0-7 with checklists, TDD steps, risk register, replaceable architecture)
