# Prompt for New Agent

## Context
You are taking over development of **RupiBook Native Android** - a native Kotlin/Compose expense tracker replacing the Capacitor/PWA app. The goal: full Axio feature parity with SMS parsing, OCR, notification listener, share sheet, offline-first sync with Supabase.

## Current State
- **Branch**: `feat/native-android`
- **Build**: **FAILING** - Compose Compiler version mismatch (see below)
- **Minimal app** builds & runs on device `d79271a`
- **All core data layer code written** (Room entities, DAOs, sync engine, DI)

## Critical Blocker: Compose Compiler Version Mismatch
- **Kotlin**: 1.8.22
- **Compose BOM**: 2024.03.00 → pulls Compose Compiler **1.3.2** (requires Kotlin 1.7.20)
- **Project Kotlin**: 1.8.22 → needs Compose Compiler **1.4.8+**
- `suppressKotlinVersionCompatibilityCheck=1.8.22` doesn't work
- Compose Compiler 1.4.8 not available as separate artifact via BOM

## Your First Task: Fix the Build
Try these approaches in order:

### Option 1: Use Compose Compiler 1.4.8 explicitly
```kotlin
// In app/build.gradle.kts dependencies:
implementation("androidx.compose.compiler:compiler:1.4.8")
kapt("org.jetbrains.kotlin:kotlin-compiler-embeddable:1.8.22")
// Remove compose BOM or override compiler version
```

### Option 2: Use Compose BOM that matches Kotlin 1.8.22
Check https://developer.android.com/jetpack/androidx/releases/compose-kotlin for compatible BOM version.

### Option 3: Downgrade Kotlin to 1.7.20
Matches Compose BOM 2023.10.00 (Compiler 1.3.2). Update:
- `gradle/libs.versions.toml`: `kotlin = "1.7.20"`, `kapt = "1.7.20"`
- `settings.gradle.kts`: kotlin-gradle-plugin 1.7.20
- `composeBom = "2023.10.00"`, `composeCompiler = "1.3.2"`

### Option 4: Upgrade Kotlin to 1.9.x + AGP 8.2+
Use Compose Compiler 1.5.x with Kotlin 1.9.x.

## Key Files to Check
1. `android-native/app/build.gradle.kts` - dependencies, Kotlin compile options
2. `android-native/gradle/libs.versions.toml` - version catalog
3. `android-native/settings.gradle.kts` - plugin resolution
4. `android-native/gradle.properties` - JVM args for KAPT/JDK 17

## Build Commands
```bash
cd android-native
export JAVA_HOME=/tmp/jdk-17.0.12+7
export PATH=$JAVA_HOME/bin:$PATH
./gradlew assembleDebug --no-daemon

# Install on device
adb -s d79271a install -r app/build/outputs/apk/debug/app-debug.apk
```

## After Build Fixes - Next Implementation Order
1. **Complete data layer**: Repositories + SyncEngine integration + Supabase migration
2. **Auth**: Email/password + Google OAuth (browser PKCE) + BiometricPrompt
3. **Automation (MUST-HAVE)**: SMS Capture → Notification Listener → Share Sheet → OCR
4. **UI Screens**: Auth → BookSetup → Dashboard → ExpenseList/Edit → Settings → CaptureReview
5. **Release**: Keystore, GitHub Releases, Obtainium

## Key Files to Reference
```
android-native/
├── app/build.gradle.kts              # Explicit deps, Kotlin compile options
├── gradle/libs.versions.toml         # Version catalog
├── settings.gradle.kts               # Plugin resolution
├── gradle.properties                 # JVM args for KAPT/JDK 17
├── app/src/main/java/com/rupibook/app/
│   ├── data/local/                   # Room DB, entities, DAOs, converters
│   ├── data/remote/                  # KtorRemoteDatabase (Supabase REST)
│   ├── data/sync/                    # SyncEngine, ConflictResolver
│   ├── di/AppContainer.kt            # Manual DI
│   └── ui/theme/Theme.kt             # Material3 dark theme
├── .github/workflows/android.yml     # CI workflow
└── backups/backup_db.sh              # pg_dump + CSV export
```

## Supabase Config
- URL: `https://isqvbtclykhixguxtlkd.supabase.co`
- Anon Key: in `BuildConfig.SUPABASE_ANON_KEY`
- Project: `isqvbtclykhixguxtlkd`

## Device
- `d79271a` (physical, USB debugging)
- Install: `adb -s d79271a install -r app/build/outputs/apk/debug/app-debug.apk`

## Documentation
- Full plan: `docs/superpowers/plans/2026-11-21-native-android-master-plan.md`
- Handoff: `HANDOFF.md`
- Session tracking: `CURRENTLY_WORKING.md`

## Key Gotchas
- Compose BOM + Kotlin version MUST match (check compatibility map)
- `suppressKotlinVersionCompatibilityCheck=1.8.22` (not `=true`)
- KAPT + JDK 17: `--add-exports` in gradle.properties (already set)
- KAPT needs `javacOptions { option("-source", "1.8"); option("-target", "1.8") }`
- Supabase REST uses PostgREST syntax: `?col=eq.value`, `gt.`, `lt.`, `order=`
- Device `d79271a` must have USB debugging authorized

## Supabase Migration Needed
Apply `supabase/migrations/001_native_sync.sql` (adds accounts, capture_events, type column, deleted_at, sync indexes, triggers, RLS)

---

**Start by fixing the Compose Compiler version mismatch. Once build passes, implement Phase 1 (data layer + sync) from the master plan.**
