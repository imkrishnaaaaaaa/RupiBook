# RupiBook Native Android - Handoff Document

## Project Overview
Building a native Android (Kotlin + Compose) expense tracker to replace the Capacitor/PWA app. Target: full Axio feature parity with SMS parsing, OCR, notification listener, share sheet, offline-first sync with Supabase.

## Current Status (as of 2026-11-22 - End of Session)

### ✅ Completed (Major Milestones)

**Build & Infrastructure:**
- Branch `feat/native-android` (from main)
- Project structure: `android-native/` with Gradle Kotlin DSL
- Build config: Kotlin 1.8.22, AGP 8.1.1, JDK 17, Compose 1.4.3 explicit (no BOM), Room 2.5.2 (KAPT)
- Dependencies: Ktor, ML Kit, CameraX, Coil, Biometric, WorkManager, DataStore
- **BUILD PASSES** - `assembleDebug` SUCCESSFUL

**Core Data Layer:**
- Room entities (12 tables + outbox + capture_events), DAOs (13), TypeConverters, AppDatabase
- Sync engine: Outbox pattern, KtorRemoteDatabase (Supabase REST), LastWriteWinsResolver
- WorkManager SyncWorker with network constraint, periodic (15min) + exponential backoff retry
- All 11 Repositories with outbox writes on mutating operations

**Authentication (Replaceable Architecture):**
- `AuthProvider` interface + `SupabaseAuthProvider` (REST API: email/password + DataStore session)
- BiometricPrompt integration on app resume
- Auth UI screens: AuthScreen (login, forgot password, sign up, Google OAuth placeholder), ForgotPasswordScreen
- DataStore session persistence with biometric unlock

**Automation Pipeline (Capture Layer):**
- **SMS Parser** — Regex rules (15 bank/UPI senders), 6/6 unit tests passing
- **SMS Capture Receiver** — BroadcastReceiver with dedup logic
- **Notification Listener** — `NotificationCaptureService` + 30-package allowlist + dedup
- **Share Sheet** — `ACTION_SEND` handler
- **ML Kit OCR** — CameraX + ML Kit Text Recognition v2 + heuristic receipt parser
- **Review Queue** — CaptureReviewScreen (basic list with confidence badge)

**Core UI Screens:**
- AuthScreen (complete login flow UI)
- DashboardScreen (with balance display)
- ExpenseLogScreen (filter by type/category, edit navigation)
- IncomeScreen (dedicated income entry)
- AccountsScreen (list, add/edit/delete/archive, balance display)
- ExpenseEditScreen (numpad, category/account pickers, date/time)
- SettingsScreen (basic)
- CaptureReviewScreen (list with confidence)
- AppNavHost (all routes wired)

**Supabase & CI/CD:**
- Supabase migration: `supabase/migrations/001_native_sync.sql` created
- GitHub Actions workflow (`.github/workflows/android.yml`) - builds debug/release APK, uploads on tag
- DB backup script: `backups/backup_db.sh` (pg_dump + CSV export)

### 🔴 Blocked / Not Started

1. **DB Backup & Migration Apply** — psql not installed, Supabase SSL connection failing (IPv6 route). Need: `sudo dnf install -y postgresql` then test connection with URL-encoded password (`MKrishna%40superbase%242954`)
2. **Review Queue Actions** — Confirm/edit/duplicate actions in CaptureReviewScreen (UI exists, repository wiring needed)
3. **Google OAuth** — Supabase dashboard config + PKCE flow + deep link handler (`rupibooknative://auth-callback`)
4. **Settings Screens** — CategoriesScreen, SourcesScreen, PaymentModesScreen, Budget management screens
5. **BookSetupScreen** — First book creation with default categories
6. **Release Keystore** — Not generated (`keytool -genkeypair...`)
7. **Advanced Features** — Runway, scenarios, assets, Sankey, multi-currency
8. **Platform Features** — Widgets, tablet, export, backup, push notifications

### Key Files to Reference
```
android-native/
├── settings.gradle.kts              # Gradle config, plugin versions
├── gradle/libs.versions.toml        # Version catalog
├── gradle.properties                # JVM args for KAPT/JDK 17
├── app/build.gradle.kts             # App module, explicit deps (no version catalog)
├── app/src/main/java/com/rupibook/app/
│   ├── data/local/
│   │   ├── AppDatabase.kt           # Room DB with 12 entities + outbox + capture
│   │   ├── entity/Entities.kt       # 12 Room entities with @ColumnInfo
│   │   ├── dao/Daos.kt              # 13 DAOs with Flow queries
│   │   └── converters/Converters.kt # TypeConverters (Instant, UUID, enums)
│   ├── data/remote/
│   │   ├── RemoteDatabase.kt        # Interface
│   │   └── KtorRemoteDatabase.kt    # Supabase REST via Ktor
│   ├── data/sync/
│   │   ├── SyncEngine.kt            # Interface + SupabaseSyncEngine
│   │   └── ConflictResolver.kt      # LastWriteWinsResolver
│   ├── data/repository/             # 11 Repositories with outbox writes
│   ├── auth/
│   │   ├── AuthProvider.kt          # Interface
│   │   ├── SupabaseAuthProvider.kt  # REST API implementation
│   │   ├── AuthScreen.kt            # Login + Google OAuth + Sign up + Forgot password
│   │   └── ForgotPasswordScreen.kt  # Password reset UI
│   ├── automation/
│   │   ├── sms/                     # SmsParser, SmsCaptureReceiver
│   │   ├── notification/            # NotificationCaptureService
│   │   ├── share/                   # ShareCapture
│   │   └── ocr/                     # OcrEngine, OcrCaptureSource, OcrParser
│   ├── ui/screens/
│   │   ├── auth/                    # AuthScreen, ForgotPasswordScreen
│   │   ├── dashboard/               # DashboardScreen
│   │   ├── expense/                 # ExpenseLogScreen, ExpenseEditScreen
│   │   ├── income/                  # IncomeScreen
│   │   ├── accounts/                # AccountsScreen
│   │   ├── settings/                # SettingsScreen
│   │   ├── capturereview/           # CaptureReviewScreen
│   │   └── navigation/              # AppNavHost
│   ├── di/AppContainer.kt           # Manual DI container
│   ├── ui/theme/Theme.kt            # Material3 dark theme (RupiBook colors)
│   └── MainActivity.kt              # Entry point
├── .github/workflows/android.yml    # CI: build debug/release APK
├── backups/backup_db.sh             # pg_dump + CSV export script
└── supabase/migrations/001_native_sync.sql  # Schema migration
```

### Supabase Config (in app/build.gradle.kts BuildConfig)
- URL: `https://isqvbtclykhixguxtlkd.supabase.co`
- Anon Key: `eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...`
- Project: `isqvbtclykhixguxtlkd`

### Device
- Physical device: `d79271a` (USB debugging enabled) — **currently disconnected**
- APK installs & launches successfully when connected

### Commands
```bash
# Build
cd android-native
export JAVA_HOME=/tmp/jdk-17.0.12+7
export PATH=$JAVA_HOME/bin:$PATH
./gradlew assembleDebug --no-daemon

# Install on device (when connected)
adb -s d79271a install -r app/build/outputs/apk/debug/app-debug.apk

# DB Backup (run before migrations - needs psql installed)
./backups/backup_db.sh 'MKrishna@superbase$2954'

# Test Supabase connection (URL-encode special chars: @ → %40, $ → %24)
psql "postgresql://postgres:MKrishna%40superbase%242954@db.isqvbtclykhixguxtlkd.supabase.co:5432/postgres?sslmode=require" -c "SELECT 1"

# Logs
adb -s d79271a logcat | grep -i rupibook
```

---

## Next Steps (Priority Order)

### 1. 🔴 BLOCKING: Database Backup & Migration
- Install psql: `sudo dnf install -y postgresql`
- Test Supabase SSL connection with URL-encoded password
- Run backup: `./backups/backup_db.sh 'MKrishna@superbase$2954'`
- Apply migration: `supabase/migrations/001_native_sync.sql` to live Supabase
- Test on second free Supabase project

### 2. 🟡 IN PROGRESS: Review Queue Actions (Phase 4.6)
- Wire `onConvert`/`onDismiss` in CaptureReviewScreen to repositories
- Duplicate detection via dedup_hash
- Auto-confirm threshold setting
- Enabled sources toggle

### 3. 🟡 IN PROGRESS: Google OAuth (Phase 2)
- Configure Supabase dashboard OAuth (redirect: `rupibooknative://auth-callback`)
- Implement PKCE flow in SupabaseAuthProvider
- Add deep link handler in MainActivity

### 4. 🔴 CRITICAL: Remaining Settings Screens (Phase 3)
- **BookSetupScreen** — First book creation, default categories
- **CategoriesScreen** — List, add/edit, icons
- **SourcesScreen** — List, add/edit
- **PaymentModesScreen** — List, add/edit
- **Budget management screens**

### 5. 🔴 CRITICAL: Release Preparation
- Generate release keystore (`keytool -genkeypair...`)
- Configure `signingConfigs` in `app/build.gradle.kts`
- Test GitHub Release + Obtainium install

---

## Known Issues / Gotchas
- JDK 17 + KAPT + Kotlin 1.8: Need `--add-exports` in gradle.properties (already set)
- Compose explicit versions (no BOM) — Kotlin 1.8.22 compatible
- KAPT + JDK 17: `--add-exports=jdk.compiler/com.sun.tools.javac.main=ALL-UNNAMED` in gradle.properties
- Room KAPT needs `javacOptions { option("-source", "1.8"); option("-target", "1.8") }`
- Supabase REST uses PostgREST syntax: `?col=eq.value`, `gt.`, `lt.`, `order=`
- Device `d79271a` must have USB debugging authorized
- **DB backup connection failing** — IPv6 routing issue, need correct SSL connection string

---

## Master Plan Reference
Full detailed plan: `docs/superpowers/plans/2026-11-21-native-android-master-plan.md`
(Phases 0-7 with checklists, TDD steps, risk register, replaceable architecture)

Current single-source-of-truth: `PR-PLAN.md` (updated with ~76% completion)