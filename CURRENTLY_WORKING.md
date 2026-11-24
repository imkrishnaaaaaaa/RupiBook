# Currently Working - RupiBook Native Android

**Last Updated:** 2026-11-22 00:30 IST
**Branch:** `feat/native-android`
**Active Agent:** opencode (this session)

---

## Current Status

### ✅ Completed Tasks
- [x] Created master implementation plan: `docs/superpowers/plans/2026-11-21-native-android-master-plan.md`
- [x] Created branch `feat/native-android` from `main`
- [x] Set up `android-native/` Gradle project structure
- [x] Configured version catalog with Kotlin 1.8.22, AGP 8.1.1, Room 2.5.2, Compose BOM 2024.03.00
- [x] Added all dependencies: Compose, Room (KAPT), Supabase-kt, Ktor, ML Kit, CameraX, Coil, Biometric, DataStore, WorkManager
- [x] Created AndroidManifest with permissions for SMS, notifications, camera, biometric, share intent
- [x] Created theme matching PWA colors (`#0A0C11` background, `#2CE0A7` accent)
- [x] Created Room entities for all tables (books, accounts, categories, sources, payment_modes, expenses, budgets, autopay, ingest_keys, notifications, capture_events, outbox)
- [x] Created DAOs with Flow-based queries
- [x] Created SyncEngine interface + SupabaseSyncEngine implementation
- [x] Created Outbox pattern for offline-first sync
- [x] Created SupabaseRemoteDatabase wrapper
- [x] Created AppContainer for manual DI
- [x] Created SMS capture receiver with parser rules (15 bank/UPI senders)
- [x] Created Notification listener service for bank apps
- [x] Created OCR capture source with ML Kit Text Recognition v2
- [x] Created CapturePipeline for unified processing
- [x] Created basic UI screens (Auth, BookSetup, Dashboard, ExpenseList, ExpenseEdit, Settings)
- [x] Created GitHub Actions CI workflow
- [x] Created database backup script at `backups/backup_db.sh`
- [x] Created SMS parser rules at `android-native/app/src/main/assets/sms_rules.json`

### 🔄 In Progress
- **Build System**: Fixing Kotlin 1.8.22 + Room KAPT + JDK 21 incompatibility
  - **Issue**: KAPT in Kotlin 1.8.x cannot access `com.sun.tools.javac.main.JavaCompiler` on JDK 21 (module system restriction)
  - **Error**: `IllegalAccessError: superclass access check failed: class org.jetbrains.kotlin.kapt3.base.javac.KaptJavaCompiler cannot access class com.sun.tools.javac.main.JavaCompiler`
  - **Tried**: Compose Compiler 1.4.8, JVM target 1.8, incremental=false
  - **Status**: Blocked - need JDK 17 or Kotlin 2.x with KSP

### ⏳ Pending (Phase 0)
- [ ] Install JDK 17 for build compatibility (or upgrade to Kotlin 2.x + KSP when plugin portal available)
- [ ] Run database backup: `./backups/backup_db.sh <password>`
- [ ] Apply Supabase migration `supabase/migrations/001_native_sync.sql`
- [ ] Verify debug APK builds and installs on device `d79271a`

### 📋 Next Phases (from Master Plan)
| Phase | Focus | Est. Time |
|-------|-------|-----------|
| 0 | Foundation, backup, CI, REA | 0.5 weeks |
| 1 | Data layer, sync, schema | 1.5 weeks |
| 2 | Auth (replaceable) | 0.5 weeks |
| 3 | Expense/Income/Accounts UI | 1.5 weeks |
| 4 | Automation (SMS, Notif, Share, OCR) | 2.0 weeks |
| 5 | Budgets, Analytics, Advanced | 2.0 weeks |
| 6 | Platform (Widgets, Tablet, Export) | 1.5 weeks |
| 7 | Release, PWA Parity | 1.0 weeks |

---

## Key Decisions (from Master Plan)

| Decision | Choice | Rationale |
|----------|--------|-----------|
| **Architecture** | Native Android (Kotlin + Compose) + frozen PWA | Must-have automation needs native APIs |
| **Distribution** | GitHub Releases + Obtainium | Free, no Play Store $25 fee |
| **Database** | Single Supabase project, additive migrations | Shared data between native + PWA |
| **Sync** | Room (local) + Outbox + WorkManager | Offline-first, replaceable engine |
| **Auth** | Email/password + Google OAuth (browser PKCE) + BiometricPrompt | Works without Play Services |
| **Money** | `Long` paise in app, `numeric(12,2)` in DB | Never Float/Double for money |
| **Automation** | SMS (READ_SMS), Notifications, Share sheet, OCR (ML Kit) | All 4 critical must-haves |

---

## Risks (from Master Plan)

| Risk | Severity | Mitigation |
|------|----------|------------|
| SMS permission blocks Play Store | High | GitHub Releases only. If Play needed later, apply for exception or drop SMS. |
| ML Kit closed source blocks F-Droid | Medium | GitHub Releases primary. Swap to Tesseract behind interface if F-Droid needed. |
| Supabase free tier pauses | Medium | SyncWorker retries with exponential backoff. Existing RPC workaround. |
| Release keystore lost | Critical | Generate once, back up to 2 encrypted locations. Document in `docs/RELEASE_KEYSTORE.md` (gitignored). |
| Schema migration breaks live data | Critical | **pg_dump before apply**. Test on second free Supabase project first. |
| KAPT + JDK 21 incompatibility | High | Use JDK 17 for builds, or migrate to Kotlin 2.x + KSP |
| supabase-kt namespace change (late 2026) | Medium | Pin version in catalog. Update when stable. |
| No automated DB backups on free tier | High | Manual `pg_dump` before each migration. CSV exports after major changes. |

---

## Files Modified This Session

### New Files
- `docs/superpowers/plans/2026-11-21-native-android-master-plan.md` - Master implementation plan
- `android-native/` - Complete Gradle project structure
- `backups/backup_db.sh` - Database backup script (updated with pg_isready fallback)
- `android-native/app/src/main/assets/sms_rules.json` - 15 bank/UPI parser rules
- `CURRENTLY_WORKING.md` - This file

### Key Project Files
- `android-native/settings.gradle.kts` - Kotlin 1.8.22, AGP 8.1.1
- `android-native/gradle/libs.versions.toml` - Version catalog
- `android-native/app/build.gradle.kts` - Dependencies, KAPT config
- `android-native/app/src/main/AndroidManifest.xml` - Permissions, services, receivers
- `android-native/app/src/main/java/com/rupibook/app/data/local/AppDatabase.kt` - Room database
- `android-native/app/src/main/java/com/rupibook/app/data/local/entity/Entities.kt` - All Room entities
- `android-native/app/src/main/java/com/rupibook/app/data/local/dao/Daos.kt` - All DAOs
- `android-native/app/src/main/java/com/rupibook/app/data/sync/SyncEngine.kt` - Sync engine
- `android-native/app/src/main/java/com/rupibook/app/automation/sms/SmsCaptureReceiver.kt` - SMS capture
- `android-native/app/src/main/java/com/rupibook/app/automation/notification/NotificationCaptureService.kt` - Notification listener
- `android-native/app/src/main/java/com/rupibook/app/automation/ocr/OcrCaptureSource.kt` - OCR capture
- `android-native/app/src/main/java/com/rupibook/app/automation/CapturePipeline.kt` - Unified pipeline

---

## Build Commands

```bash
# Set up JDK 17 (required for Kotlin 1.8 KAPT)
# sudo dnf install -y java-17-openjdk-devel
# export JAVA_HOME=/usr/lib/jvm/java-17-openjdk

# Current workaround with JDK 21 (not working for KAPT)
export JAVA_HOME=/tmp/jdk-21.0.2+13
export PATH=$JAVA_HOME/bin:$PATH

# Build
cd android-native
./gradlew assembleDebug --no-daemon

# Install on device
adb -s d79271a install -r app/build/outputs/apk/debug/app-debug.apk
```

---

## Environment

- **OS**: Fedora 44 (Linux 7.3.3-200.fc44.x86_64)
- **JDK**: 25 (system), 21.0.2 (downloaded to /tmp/jdk-21.0.2+13) — **Need JDK 17 for KAPT**
- **Gradle**: 8.1.1 (wrapper)
- **Android SDK**: API 34 installed, Build Tools 33.0.1
- **Device**: `d79271a` (physical), `emulator-5554` (emulator)
- **Supabase**: `isqvbtclykhixguxtlkd` (project ref), `db.isqvbtclykhixguxtlkd.supabase.co`

---

## AI Agent Notes

This file is monitored by an AI agent to track progress. Update this file at the start/end of each session.

**Next session should:**
1. Install JDK 17: `sudo dnf install -y java-17-openjdk-devel`
2. Set `JAVA_HOME=/usr/lib/jvm/java-17-openjdk`
3. Run `./gradlew assembleDebug --no-daemon` in `android-native/`
4. If build succeeds, install APK on device and test basic flow
5. Run database backup before applying Supabase migration

**Blocked on:** JDK 17 installation (requires sudo password) or Kotlin 2.x + KSP availability.