# RupiBook: Product Requirements, Plan and Progress Tracker

Last updated: 2026-11-24
Branch: `feat/native-android`
Owner: the repo owner. Agents work for the owner and follow Part 1.

This is the one tracker for the whole project. It replaces these files, which were merged into it and deleted: `PR-PLAN.md`, `PR-PLAN_copy.md`, `HANDOFF.md`, `CURRENTLY_WORKING.md`, `TALK.md`, `NEW_AGENT_PROMPT.md`, `todo.md`, `checklist.md`, `revamp.md`, `axio-rupi.md`. Their old text is still in git history (commit `b7051ea` and earlier).

Reference docs that stay separate are listed in Part 12.

---

## Contents

- Part 0. How to use this file
- Part 1. Rule book (agents must follow)
- Part 2. Product: vision, users, must-haves, non-goals
- Part 3. Decisions (frozen unless the owner changes them)
- Part 4. Verified state on 2026-11-24
- Part 5. Progress tracker: native Android app
- Part 6. Advanced features roadmap
- Part 7. UX backlog (from owner testing)
- Part 8. Web app (PWA) track
- Part 9. Feature parity with Axio
- Part 10. Architecture
- Part 11. Risks, open problems and fix log
- Part 12. Environment, commands, key files, reference docs

---

## Part 0. How to use this file

- **Read Part 1 first.** Every agent, every session.
- **One tracker only.** Do not create new status, handoff or "currently working" files. Update this one.
- **Ticks need proof.** Tick an item only after you ran or tested it. Add the date and how you checked it.
- **Old ticks are claims.** Items ticked before 2026-11-24 were ticked by earlier agents. Those agents also wrote "build passes" when the build was broken. Treat an old tick as "claimed" until Part 4 or a dated note says it was verified.
- **Status marks:**
  - `[x]` done
  - `[~]` partly done, the note says what is missing
  - `[ ]` not started
  - `(verified YYYY-MM-DD: how)` proof that it works
  - `(claimed)` ticked earlier, not re-checked
- **At the end of a session**, update Part 4 (what you verified), the tracker ticks, Part 11 (problems), and the "Last updated" date.

---

## Part 1. Rule book (agents must follow)

Each rule comes from a real problem on this branch. See the fix log in Part 11.

### Building

1. **Never say "build passes" without running it.** From `android-native/`, run `./gradlew assembleDebug test lint --no-daemon`. Only write "build passes" if you saw `BUILD SUCCESSFUL` in this session. Write the command and result in Part 4.
2. **Use Java 21.** GitHub CI uses Java 21. Gradle 8.4 supports Java up to 21. Set it with `JAVA_HOME` on your own machine.
3. **No machine paths in tracked files.** Never put a path like `/tmp/...`, `/home/...` or `/Users/...` in `gradle.properties`, `build.gradle.kts`, the CI file, scripts or the commands in this doc. That path does not exist on other machines. Do not set `org.gradle.java.home` in `gradle.properties`.
4. **Code against the library version the build really uses.** Check it with `./gradlew :app:dependencies --configuration debugCompileClasspath`. Then read that version's source or docs, not the latest docs. Today: Material3 `1.1.2`, Compose UI and foundation `1.5.4`, Navigation Compose `2.7.6`.
5. **Every dependency version must exist.** Check Google Maven (`https://dl.google.com/dl/android/maven2/<group path>/<name>/maven-metadata.xml`) or Maven Central before you add or change a version.
6. **One build at a time.** Two Gradle builds on one machine fight over the cache in `~/.gradle` and fail with "Timeout waiting to lock". Wait for the other one. Do not kill it.

### Material3 1.1.2 facts (these caused 81 compile errors)

7. `Radius.*` in `ui/theme/Colors.kt` are sizes (`Dp`). `CustomShapes.*` in `ui/theme/Shapes.kt` are shapes. Use `CustomShapes.Card`, `CustomShapes.Button`, `CustomShapes.Input`, `CustomShapes.Chip` or `CircleShape` where a `Shape` is needed.
8. Icons are values, not functions. Write `Icon(imageVector = Icons.Filled.Add, contentDescription = null)`. Never `Icons.Filled.Add(...)`.
9. `rememberRipple` is in `androidx.compose.material.ripple`. `collectIsPressedAsState` is in `androidx.compose.foundation.interaction`. `KeyboardOptions` and `KeyboardActions` are in `androidx.compose.foundation.text`. There is no `rememberHoverable`.
10. `Button` and `OutlinedButton` content runs in a `RowScope`. Wrap a plain lambda: `Button(onClick) { content() }`.
11. `ButtonDefaults.outlinedButtonColors` has no border color. Set it with `border = BorderStroke(...)`.
12. `TextFieldDefaults.outlinedTextFieldColors` and `textFieldColors` take `focusedTextColor`, `unfocusedTextColor` and `containerColor`. There is no `textColor` or `backgroundColor`. Both need `@OptIn(ExperimentalMaterial3Api::class)`.
13. `FilterChip(selected, onClick, label, ...)` has no `onSelectedChange`. Its colors take `selectedContainerColor`, `selectedLabelColor`, `selectedLeadingIconColor`.
14. `LinearProgressIndicator` takes `strokeCap = StrokeCap.Round`, not `true`.
15. One import per line, no repeats. A repeated import gives "Conflicting import".

### Android

16. `BIND_NOTIFICATION_LISTENER_SERVICE` and `BROADCAST_SMS` are system-only. Put them on the `<service>` or `<receiver>` as `android:permission`. Never request them with `<uses-permission>`.
17. When you request a hardware permission (camera, SMS), add `<uses-feature ... android:required="false" />`.
18. **Navigation routes must match.** A route with arguments needs them in the pattern, for example `expense_edit?amount={amount}`. A `NavType.LongType` default must be a `Long` (`0L`), not `0`.
19. **Money is `Long` paise in the app** and `numeric(12,2)` in the database. Never `Float` or `Double` for money.

### Git and secrets

20. **This repo is public.** Never write a password, private key or token into any tracked file, docs included. Read it from an environment variable. The Supabase anon key in `build.gradle.kts` is fine, it is public by design.
21. **Never commit build output, caches or keys.** `.gitignore` blocks `.gradle/`, `build/`, `local.properties`, `*.apk`, `*.aab`, `*.jks`, `*.keystore`. Do not force-add them.
22. **Stage only the files you changed**, by path: `git add path/to/file`. Never `git add -A` or `git add .`.
23. **Never commit or push unless the owner asks in that same message.**
24. **One agent per folder.** If another session works in this folder, stop and tell the owner.

---

## Part 2. Product

### Vision

A personal expense tracker that logs money by itself. When money leaves an account, the app already knows, with no typing. It is free, ad-free, works offline, and keeps the data under the owner's control.

### Users

One user today: the owner, on Android, with web access from other devices. The design still assumes many users (row level security per book), so it can grow later.

### Must-haves (owner's words: "I need this at any cost")

| Must-have | What it means | Native status |
|---|---|---|
| SMS auto-parsing | Bank and UPI SMS become expense drafts | [~] parser and receiver exist, 6 unit tests pass (verified 2026-11-24: `./gradlew test`). Not tested on a device. |
| Email auto-parsing | Email receipts and invoices become drafts | [ ] no code exists (verified 2026-11-24: code search) |
| Bank notification parsing | Bank app notifications become drafts | [~] service and 30-package allowlist exist (claimed). Not tested on a device. |
| Receipt OCR | Photo or PDF receipt becomes a draft | [~] only `OcrEngine.kt`, which reads text from an image with ML Kit. Nothing in the app calls it. No camera screen, no receipt parser (verified 2026-11-24: code search). |
| Zero-touch logging | Drafts become expenses with little or no review | [~] review queue screen exists (claimed). Auto-confirm is a placeholder. |
| Income tracking | Log income, not only spending | [~] IncomeScreen exists (claimed) |
| Accounts | Cash, bank, card, wallet with balances | [~] AccountsScreen exists (claimed) |

### Non-goals (for now)

- Play Store release. SMS permission makes it hard. Distribution is GitHub Releases + Obtainium.
- iOS native app. iOS and desktop use the web app.
- Paid backend. Everything stays on free tiers.

---

## Part 3. Decisions (frozen unless the owner changes them)

| Area | Decision | Why |
|---|---|---|
| Android app | Native Kotlin + Jetpack Compose in `android-native/` | SMS, notification listener and OCR need native APIs |
| Web app | React 19 + Vite + TypeScript + Tailwind v4 PWA in `app/`, frozen during native work | Keeps web, desktop and iOS access |
| Backend | One Supabase project (`isqvbtclykhixguxtlkd`) for both apps, additive migrations only | Shared data, free tier |
| Local data | Room, offline-first | App works with no network |
| Sync | Outbox table + WorkManager, last-write-wins | Simple, replaceable later |
| Auth | Email/password + Google OAuth (browser PKCE) + BiometricPrompt, behind `AuthProvider` | Works without Play Services |
| Money | `Long` paise in app, `numeric(12,2)` in DB | No rounding errors |
| OCR | ML Kit bundled model, behind `OcrEngine` | Free, on-device. Swap to Tesseract if F-Droid is ever needed. |
| Distribution | GitHub Releases + Obtainium | Free, no Play Store fee |
| CI | GitHub Actions `ubuntu-latest` | Free on public repos (checked on GitHub's billing docs 2026-11-24) |
| Debug APK | Keep all 4 CPU types (owner, 2026-11-24) | Runs on any phone or emulator. Size is about 63 MB. |
| Release APK size | Turn on R8 for release when signing is set up | Debug stays big on purpose |
| Web stack details | Framer Motion, TanStack Query v5, Recharts, Lucide icons, dark-first theme with mint accent `#2CE0A7` on `#0A0C11` | From the Sep 2026 revamp |
| Web cron | Supabase `pg_cron` for autopay and budget alerts | No server to run |

---

## Part 4. Verified state on 2026-11-24

Checked on the owner's Mac with Java 21. Everything else in this file is a claim until checked like this.

| Check | Result |
|---|---|
| `./gradlew clean assembleDebug test lint --no-daemon` | `BUILD SUCCESSFUL` |
| `./gradlew assembleRelease --no-daemon` | `BUILD SUCCESSFUL`, makes `app-release-unsigned.apk` |
| Unit tests | 1 file (`SmsParserTest.kt`), 6 tests, all pass |
| Code size | 54 Kotlin files, about 7,900 lines |
| SDK levels | `minSdk 26`, `targetSdk 34`, `compileSdk 34` |
| Screens in code | Accounts, Auth, BookSetup, Budget, CaptureReview, Categories, Dashboard, ExpenseEdit, ExpenseLog, Income, PaymentModes, Settings, Sources |
| Routes in `AppNavHost.kt` | Auth, Dashboard, ExpenseLog, IncomeLog, Accounts, Categories, Sources, PaymentModes, Settings, CaptureReview, Budget, ExpenseEdit |
| APK size | Debug 63 MB, release 56 MB. ML Kit OCR engine is about 37 MB (4 CPU types). Code is about 21 MB. |
| App opened on a phone | Not done since the fixes. No device was connected. |

### Gaps found by reading code (not tested on a device)

- [ ] **BookSetupScreen cannot be opened.** No route in `AppNavHost.kt` points to it. A new user has no way to create the first book.
- [ ] **Forgot password does nothing.** `AppNavHost.kt` has `onForgotPassword = { /* TODO */ }`. There is no ForgotPasswordScreen.
- [ ] **Editing an expense from the log likely crashes.** It navigates to `expense_edit/<amount>/...`, but the route pattern is only `expense_edit`. Also the `LongType` arguments use `defaultValue = 0` instead of `0L`.
- [ ] **LocalOnlyAuthProvider does not exist.** It is only a comment in `AuthProvider.kt`. A `LocalAuthProvider.kt` exists.
- [ ] **Email parsing does not exist.**
- [ ] **OCR is not wired.** `OcrEngine.kt` is never called. Old docs named `OcrCaptureSource.kt`, `OcrParser.kt` and `CapturePipeline.kt` as done. None of these files exist. The ML Kit library still adds about 37 MB to the APK.
- [ ] **`PremiumCard` ignores its `elevation` parameter.** The shadow is always 4dp at rest.
- [ ] **`PremiumTextField` stores `isError` once.** A later change to `isError` does not show.

`docs/android-review.md` has a longer review by another session on the same day.

---

## Part 5. Progress tracker: native Android app

### Phase summary

| Phase | Focus | Status |
|---|---|---|
| 0 | Foundation, build, CI, backup script | Done. Build fixed and verified 2026-11-24. |
| 1 | Data layer and offline sync | Code claimed done. Migration not applied. No sync tests. |
| 2 | Authentication | Partly done. Google OAuth, forgot password and private mode missing. |
| 3 | Expense, income, accounts UI | Screens claimed done. Book setup unreachable, edit route likely broken. |
| 4 | Automation (SMS, notifications, share, OCR, review queue) | SMS, notification and share capture exist. OCR not wired. Email missing. Nothing tested on a device. |
| 5 | Budgets, analytics, advanced features | Not started (BudgetScreen exists) |
| 6 | Platform features and polish | Not started |
| 7 | Release and web app parity | Not started |

### Phase 0. Foundation

- [x] Branch `feat/native-android` from `main`
- [x] Gradle project in `android-native/` (Kotlin 1.8.22, AGP 8.1.1, Gradle 8.4)
- [x] Theme matching the web app colors (`Theme.kt`, `Colors.kt`, `Shapes.kt`, `Type.kt`)
- [x] Navigation graph (`navigation/AppNavHost.kt`)
- [x] Manual DI container (`di/AppContainer.kt`), `RupiBookApplication.kt`, `MainActivity.kt`
- [x] SMS rules asset (`assets/sms_rules.json`, 15 bank and UPI senders)
- [x] GitHub Actions CI (`.github/workflows/android.yml`)
- [x] DB backup script (`backups/backup_db.sh`)
- [x] Build, tests and lint pass (verified 2026-11-24: Part 4)
- [ ] Replace the hand-written `gradlew` with the standard Gradle wrapper script (run `gradle wrapper` once)
- [ ] Move `app/build.gradle.kts` to the version catalog, or delete the unused library entries in `libs.versions.toml`
- [ ] Optional: REA setup for Axio APK analysis (reference only, write own code)

### Phase 1. Data layer and offline sync

- [x] Room entities: Book, Account, Category, Source, PaymentMode, Expense (with type and accountId), Budget, Autopay, IngestKey, Notification, CaptureEvent, OutboxEntry (claimed)
- [x] 13 DAOs with Flow queries (claimed)
- [x] Type converters: Instant, UUID, enums, `List<String>`, ParsedTransaction (claimed)
- [x] `SyncEngine` interface + `SupabaseSyncEngine`, outbox push and pull, soft delete sync (claimed)
- [x] `ConflictResolver` + `LastWriteWinsResolver` (claimed)
- [x] `RemoteDatabase` + `KtorRemoteDatabase` (Supabase REST) (claimed)
- [x] `SyncWorker`: network constraint, every 15 min, exponential backoff, 429/503 handling (claimed)
- [x] Repositories with outbox writes: Book, Account (with balance), Category, Source, PaymentMode, Expense, Budget, Capture, plus `OutboxWriter` (claimed)
- [x] Migration file `supabase/migrations/001_native_sync.sql`
- [ ] Change the leaked DB password first (Part 11, open problem 1)
- [ ] Back up the live DB (`backups/backup_db.sh`)
- [ ] Test the migration on a second free Supabase project
- [ ] Apply the migration to the live project
- [ ] DAO unit tests (insert, query, soft delete)
- [ ] Sync test: add offline, go online, row reaches Supabase
- [ ] Conflict test: same row edited on two devices
- [ ] Soft delete sync test

### Phase 2. Authentication

- [x] `AuthProvider` interface
- [x] `SupabaseAuthProvider`: email/password, session in DataStore (claimed)
- [x] Biometric unlock on app resume (claimed)
- [x] AuthScreen: login, sign up, Google button (claimed)
- [~] Google OAuth: PKCE and deep link code exist in `SupabaseAuthProvider.kt`, `MainActivity.kt` and the manifest. Supabase dashboard config not done. Not tested.
- [ ] Supabase dashboard: Google provider with redirect `rupibooknative://auth-callback`
- [ ] Forgot password screen and navigation (Part 4 gap)
- [ ] `LocalOnlyAuthProvider` for private mode, no cloud
- [ ] Test: sign in, kill app, reopen, session restored, biometric prompt
- [ ] Decide and test sign-out data handling (plan: keep data offline, wipe when a different user signs in)

### Phase 3. Expense, income and accounts UI

- [x] DashboardScreen with balance, income, expenses, net (compile fixed 2026-11-24)
- [x] ExpenseLogScreen with type and category filter (claimed)
- [x] ExpenseEditScreen with numpad, category and account pickers, date and time (claimed)
- [x] IncomeScreen (claimed)
- [x] AccountsScreen: list, add, edit, delete, balance (claimed)
- [x] CategoriesScreen, SourcesScreen, PaymentModesScreen with add/edit dialog (claimed)
- [x] BudgetScreen: category and overall budgets (claimed)
- [x] SettingsScreen (basic) (claimed)
- [~] BookSetupScreen exists but cannot be opened (Part 4 gap)
- [ ] Fix the expense edit route (Part 4 gap)
- [ ] Transfers between accounts
- [ ] Category icons (Lucide style `ImageVector`)
- [ ] Swipe actions on expense rows (see Part 7)
- [ ] Empty states, loading skeletons, error banners on every screen
- [ ] Test: add expense offline, it shows at once, it syncs later
- [ ] Test: add income, dashboard shows the right net
- [ ] Test: account balance = opening + income - expenses

### Phase 4. Automation pipeline

| Source | Parser | Capture | Review queue | Tested |
|---|---|---|---|---|
| SMS | [x] regex rules from JSON | [x] `SmsCaptureReceiver` with dedup | [~] | [x] unit tests only |
| Notification | [x] | [x] `NotificationCaptureService`, 30-package allowlist | [~] | [ ] |
| Share sheet | [x] heuristic | [x] `ShareCapture` (`ACTION_SEND`) | [~] | [ ] |
| OCR | [ ] no receipt parser | [~] `OcrEngine` reads text from an image URI, nothing calls it, no camera screen | [ ] | [ ] |
| Email | [ ] | [ ] | [ ] | [ ] |

Review queue (`CaptureReviewScreen`), all claimed:
- [x] List with confidence badge
- [x] Confirm creates an expense and marks the capture confirmed
- [x] Edit amount, merchant, notes, type before confirm
- [x] Category, source, payment mode and account pickers
- [x] Duplicate badge from `dedup_hash`, mark duplicate, dismiss
- [~] Auto-confirm threshold setting (placeholder only)
- [~] Enabled sources toggle (placeholder only)

Still to do:
- [ ] OCR: camera or gallery screen, receipt parser (amount, merchant, date), send the result to the review queue
- [ ] Email parsing: pick an approach (Gmail API with OAuth, or forwarding to an ingest address) and build it
- [ ] Device test: real bank SMS reaches the review queue
- [ ] Device test: test notification reaches the review queue
- [ ] Device test: receipt photo gives correct fields
- [ ] Move SMS rules to remote config so new bank formats need no app update

### Phase 5. Budgets, analytics and advanced features

See Part 6 for the full list.

- [~] Budgets: category and overall (BudgetScreen claimed). Custom periods and alerts not started.
- [ ] Analytics screens
- [ ] Financial runway, scenarios, planned expenses, assets, multi-currency

### Phase 6. Platform features and polish

- [ ] Home screen widgets with Glance: runway, quick add, budget
- [ ] Quick Settings tile and app shortcuts: quick add expense
- [ ] Tablet two-pane layout (`WindowSizeClass`)
- [ ] CSV and JSON export and import
- [ ] Google Drive backup (optional)
- [ ] Push notifications: budget alerts, autopay, daily digest
- [ ] Biometric lock settings: timeout, quick unlock
- [ ] Accessibility: TalkBack labels, large fonts, contrast, touch targets
- [ ] Light, dark and system theme with Material 3 dynamic colors
- [ ] Onboarding flow for new users
- [ ] Deep links for all screens

### Phase 7. Release and web app parity

- [x] CI workflow exists (build, test, lint, upload debug APK)
- [ ] Generate a release keystore and back it up in 2 encrypted places. Never commit it.
- [ ] `signingConfigs` in `app/build.gradle.kts`, keys read from environment variables
- [ ] Fix the CI release upload path (it looks for `app-release.apk`, the build makes `app-release-unsigned.apk`)
- [ ] Turn on R8 for release (`isMinifyEnabled`, `isShrinkResources`) with keep rules for Ktor, kotlinx.serialization and Room, then test on a device
- [ ] GitHub Release with signed APK and checksums
- [ ] Obtainium test install from GitHub Releases
- [ ] Web app: schema update (accounts, type, capture_events) and regenerated Supabase types
- [ ] Web app: screens for income, accounts and review queue
- [ ] Web app: test on desktop, iOS Safari, Android Chrome
- [ ] README, CHANGELOG and setup guide

### Definition of done (for any phase)

- [ ] Every item has a passing test or a dated device check
- [ ] Offline to online sync checked for that feature
- [ ] `./gradlew assembleDebug test lint` passes
- [ ] Tested on a real device
- [ ] This file updated with what was verified

### Time estimates (from the Nov 2026 master plan)

| Phase | Agent weeks | Depends on |
|---|---|---|
| 0 | 0.5 | none |
| 1 | 1.5 | 0 |
| 2 | 0.5 | 1 |
| 3 | 1.5 | 1, 2 |
| 4 | 2.0 | 1, 3 |
| 5 | 2.0 | 3 |
| 6 | 1.5 | 3, 5 |
| 7 | 1.0 | 6 |

Phases 2 and 3 can overlap after Phase 1. Phase 4 can start after Phase 1.

---

## Part 6. Advanced features roadmap

These close the gap with Axio and go past it. Rough effort is in brackets.

### Financial runway (1 week)
- [ ] Usable reserves: savings minus money set aside
- [ ] Monthly burn rate: average of the last 3 months
- [ ] Runway: how many months the savings last with no income
- [ ] Projection chart that includes autopay and planned expenses

### Scenario modeling, "what if" (2 weeks)
- [ ] Reference plan engine
- [ ] Scenarios: cut spending by X percent, remove a payment, add income, lose income, one-off purchase
- [ ] Inflation and investment return assumptions
- [ ] Side-by-side comparison chart

### Planned expenses over time (1 week)
- [ ] Installments and temporary expenses with start and end dates
- [ ] Projection updates when a payment ends

### Assets and debts, "pots" (2 weeks)
- [ ] Pot types: savings, investments, property, debts
- [ ] Dated balance updates with notes and a chart per pot
- [ ] Net worth from accounts plus pots
- [ ] Currency per pot

### Analytics (2 weeks)
- [ ] Category pie, daily bars, 6-month trend, pace versus budget (the web app has these, port them)
- [ ] Spending flow chart (Sankey): income to categories
- [ ] Period comparison: this month versus last month and last year
- [ ] Year in review ("money wrapped")
- [ ] Merchant breakdown and payment mode split

### Money and periods (1.5 weeks)
- [ ] Multi-currency with Frankfurter.app (free) and historical rates
- [ ] Custom month start day, for example salary day
- [ ] Custom budget periods
- [ ] Sub-categories

### Subscriptions and recurring (1 week)
- [ ] Autopay screen in the native app (the web app has it)
- [ ] Subscription list with cancellation reminders
- [ ] Split bills and group expenses (nice to have)

### Smart logging (after Phase 4 is tested)
- [ ] Suggestions from history: category and payment mode from merchant
- [ ] Auto-confirm captures above a confidence level the user sets
- [ ] Learn from corrections: when the user fixes a category, use it next time for that merchant

---

## Part 7. UX backlog (from owner testing)

These came from testing the web app in Sep 2026. Each one also applies to the native app.

1. **Pull to refresh**
   - [ ] Keep the spinner until sync really finishes
   - [ ] Show "Synced" or "All caught up" when done
2. **No flash on tap**
   - [ ] Chart cards must not flash a white box when tapped. Make charts non-clickable or use a soft effect.
3. **Categories in settings**
   - [ ] Drag to reorder, instead of arrow buttons
   - [ ] Show the real error message when delete fails. The web app showed "[object Object]".
   - [ ] Ask before deleting a category that expenses still use
4. **Swipe actions on expense rows**
   - [ ] Swipe right to delete, with a red background, trash icon and confirm
   - [ ] Swipe left to edit, with a pencil icon, opening the edit screen
   - [ ] Smooth spring animation and haptic feedback
   - [ ] Works on the Dashboard recent list and the analytics results list
5. **Tab navigation**
   - [ ] Swipe on the content area to switch tabs. Row swipe actions win over tab swipe.
   - [ ] Edge swipe from the left goes back
   - [ ] At most 5 tabs: Log (far left), Stats, Search, Profile (far right). Add sits in the middle.
   - [ ] Move Settings out of the bottom bar into Profile. Profile shows avatar, email, sign out, app version and a Settings link.

---

## Part 8. Web app (PWA) track

The web app lives in `app/` (React + Vite + Supabase). It is frozen while the native app is built, except for fixes. `app/android/` is its older Capacitor Android wrapper, still on `main`.

### Done (Sep 2026)

- [x] Vite + React 19 + TypeScript, Tailwind v4, design tokens, oxlint, path aliases
- [x] Routes: Log, Dashboard, Analytics, Settings with animated shell
- [x] Supabase schema `supabase/schema.sql`: books, categories, sources, payment_modes, expenses, budgets, autopay, ingest_keys, notifications
- [x] Row level security on all 9 tables with the `owns_book()` helper
- [x] `expense_details` view, `pg_cron` jobs for autopay and budget alerts
- [x] Setup guide `docs/SUPABASE_SETUP.md`, sheet import script `app/scripts/import-sheet-csv.mjs`
- [x] Typed API client with TanStack Query hooks
- [x] UI kit: Button, Card, Sheet, Skeleton, Toast, ProgressRing, EmptyState
- [x] Google sign-in, book switcher, add expense with keypad, dashboard, analytics, edit and delete, undo
- [x] Budgets, autopay, categories, sources and payment modes managers
- [x] Offline queue with auto-flush on reconnect
- [x] PWA manifest, service worker, new SVG app icon

### Still relevant

- [ ] Ingest Edge Function for the iOS Shortcut, authorized by a per-book key
- [ ] Loading skeletons, empty and error states with retry on every page
- [ ] Accessibility pass: labels, focus rings, contrast, touch targets
- [ ] Lighthouse score of 95 or more for performance, accessibility and best practices
- [ ] README and setup guide for the current stack
- [ ] Owner check: was the Google Sheet data imported and the old vanilla app removed? (`main` has a "cleanup old app" commit)
- [ ] Phase 7 parity work (Part 5, Phase 7)

### Moved to the native app

The old Capacitor plan (SMS plugin, biometric lock, push, widgets, Quick Settings tile, share target with OCR, signed release) is now done natively in `android-native/`. Do not build it in Capacitor.

---

## Part 9. Feature parity with Axio

Axio (`com.bytescove.axio`, Bytes Cove) is the reference app. Its store listing promises: financial runway, expenses that change over time, scenarios, assets and debts with multi-currency, tablet workspace, widgets, Quick Settings, device lock, local storage and optional cloud backup.

| Feature | Web app | Axio | Native app |
|---|---|---|---|
| Add expense with keypad, tags from notes | yes | yes | claimed done |
| Income tracking | no | yes | claimed done |
| Accounts and balances | no | yes | claimed done |
| Transfers between accounts | no | yes | not started |
| Recurring and autopay | yes | yes | entity only, no screen |
| Category and overall budgets | yes | yes | claimed done |
| Budget alerts | yes (cron) | yes (push) | not started |
| SMS and notification capture | no | yes | code exists, untested on device |
| Receipt OCR | no | yes | wrapper only, not wired |
| Email parsing | no | yes | not started |
| Duplicate detection | no | unknown | claimed done |
| Charts: pie, trend, pace, merchants | yes | yes | not started |
| Sankey, period compare, year in review | no | yes | not started |
| Runway, scenarios, planned expenses, assets | no | yes | not started |
| Multi-currency, custom month start | no | yes | not started |
| Offline-first | yes | yes | claimed done (Room + outbox) |
| Multi-device sync | yes | no | claimed done |
| Biometric lock | no | yes | claimed done |
| Private mode, no cloud | no | yes | not started |
| CSV/JSON export, Drive backup | no | yes | not started |
| Widgets, Quick Settings, tablet layout | no | yes | not started |
| Web, desktop and iOS access | yes | no | through the web app |
| No ads | yes | no (free tier has ads) | yes |

Where RupiBook wins: web and iOS access, multi-device sync, no ads, free forever.

---

## Part 10. Architecture

### Replaceable parts

Each capability sits behind an interface. A new implementation can replace the old one without touching the UI.

| Capability | Interface | Default | Possible swaps |
|---|---|---|---|
| Local database | Room DAOs | Room | SQLDelight |
| Remote database | `RemoteDatabase` | `KtorRemoteDatabase` (Supabase REST) | Firebase, own REST |
| Sync | `SyncEngine` | `SupabaseSyncEngine` (outbox + last write wins) | custom |
| Auth | `AuthProvider` | `SupabaseAuthProvider` | `LocalOnlyAuthProvider` (to build), Firebase |
| OCR | `OcrEngine` | ML Kit bundled | Tesseract, cloud OCR |
| SMS parsing | `SmsParser` | regex rules from JSON | ML model, remote rules |
| Notifications | to design | FCM | local only, UnifiedPush |
| Backup | to design | Supabase | Google Drive, local file |
| Exchange rates | to design | Frankfurter.app | ECB |

DI is the manual `AppContainer`. ViewModels get interfaces through the constructor. Hilt or Koin can replace it later.

### Sync design

- Every write goes to Room and adds an outbox row.
- Push: send outbox rows to Supabase (POST, PATCH, DELETE).
- Pull: fetch rows with `updated_at` newer than the last sync, then upsert into Room.
- Conflicts: the newer `updated_at` wins.
- Deletes are soft (`deleted_at`) so they sync.

### Database changes

The schema change for the native app is in `supabase/migrations/001_native_sync.sql`. It adds the `accounts` and `capture_events` tables, adds `type`, `account_id` and `deleted_at` to `expenses`, adds `updated_at` and `deleted_at` to the catalog tables, and adds triggers, row level security and sync indexes. Read that file, do not copy it here.

---

## Part 11. Risks, open problems and fix log

### Open problems

1. **The database password was public.** Commit `d9cbfa0` put the Supabase DB password in 3 docs, and the repo is public. Those docs are now deleted, but git history keeps them. The owner must change the password in the Supabase dashboard (Project Settings, Database). After that, the old one is useless.
2. **Release upload path is wrong** in `.github/workflows/android.yml`. See Phase 7.
3. **APK size**: 63 MB debug, kept on purpose (Part 3). Release needs R8.
4. **Code gaps** listed in Part 4.

### Risk register

| Risk | Severity | Plan | Status |
|---|---|---|---|
| Leaked DB password used by someone | Critical | Change the password | Open, owner action |
| Release keystore lost | Critical | Back up in 2 encrypted places, never in git | Not created yet |
| Migration breaks live data | Critical | `pg_dump` backup first, test on a second free project | Backup script ready |
| No automatic DB backups on free tier | High | Manual `pg_dump` before each migration, CSV export after big changes | Script ready |
| DB backup connection fails (IPv6 route) | High | Use the Supabase pooler (IPv4) connection string | Open |
| SMS permission blocks Play Store | High | GitHub Releases only | Accepted |
| Two agents edit the same folder | High | Rule 24 | Rule added |
| ML Kit is closed source, blocks F-Droid | Medium | Swap to Tesseract behind `OcrEngine` if needed | Interface ready |
| Supabase free tier pauses | Medium | SyncWorker retries with backoff | Claimed done |
| Bank SMS formats change | Medium | Rules in JSON, move to remote config | JSON done |
| OCR misreads Indian receipts | Medium | Edit before confirm in review queue, collect samples | Review queue claimed |
| Kotlin 1.8 and KAPT are old | Medium | Plan a move to Kotlin 2.x + KSP when stable | Not started |
| Analyzing the Axio APK (REA) | Low | Only for reference, write own code | Noted |
| Google OAuth consent limits | Low | Testing mode allows 100 users | Fine |

### Fix log

| Date | Problem | Cause | Fix |
|---|---|---|---|
| 2026-11-24 | Build stopped: "Value '/tmp/jdk-17.0.12+7' given for org.gradle.java.home is invalid" | `gradle.properties` pointed at a Java folder from the old Fedora machine | Removed the line. Gradle uses `JAVA_HOME` (Java 21). Rule 3. |
| 2026-11-24 | 81 Kotlin compile errors in `PremiumComponents.kt`, `DashboardScreen.kt`, `Colors.kt` | Code was written for APIs that Material3 1.1.2 does not have, and never compiled | Rewrote the calls for 1.1.2, same function names and parameters. Rules 4, 7 to 15. |
| 2026-11-24 | Lint: "Could not find androidx.test:core:1.5.3" | That version does not exist | `core 1.5.0`, `rules 1.5.0`, `ext:junit 1.1.5`. Rule 5. |
| 2026-11-24 | Lint: 6 errors | System-only permissions requested, missing `uses-feature`, API 27 theme item | Fixed manifest and theme. Rules 16, 17. |
| 2026-11-24 | Gradle 8.4 download timed out | Java on the owner's Mac cannot reach `release-assets.githubusercontent.com`. `curl` can. | Downloaded with `curl` into `~/.gradle/wrapper/dists/gradle-8.4-all/56r6xik2f6skrm47et0ibifug/` |
| 2026-11-24 | Gradle cache and `local.properties` were tracked by git | Committed by mistake in `d9cbfa0` | Removed from git, added to `.gitignore`. Rule 21. |
| 2026-11-24 | Second build failed: "Timeout waiting to lock" | Another session built at the same time | Waited for it. Rule 6. |
| 2026-11-24 | DB password in docs in a public repo | Earlier agent wrote it into docs | Docs merged here without it. Password change still needed. Rule 20. |
| 2026-11-24 | 10 overlapping status docs that disagreed | Each agent started its own file | Merged into this file. Part 0. |

---

## Part 12. Environment, commands, key files, reference docs

### Environment

- Owner's machine: macOS, Java 21 (Temurin), Android SDK in `~/Library/Android/sdk`
- Earlier sessions ran on a Fedora Linux machine. Paths from it (`/tmp/jdk-*`, `/home/...`) do not exist on the Mac.
- Physical test device: `d79271a`, USB debugging on, currently disconnected
- Supabase project `isqvbtclykhixguxtlkd`, URL `https://isqvbtclykhixguxtlkd.supabase.co`
- Supabase anon key: in `app/build.gradle.kts`, public by design
- Database password: never in files. Set `SUPABASE_DB_PASSWORD` in your shell.

### Commands

```bash
# Build, test and lint (JAVA_HOME must be Java 21)
cd android-native
./gradlew assembleDebug test lint --no-daemon
# APK: android-native/app/build/outputs/apk/debug/app-debug.apk

# Check which library versions the build really uses
./gradlew :app:dependencies --configuration debugCompileClasspath

# Install and watch logs on the device
adb -s d79271a install -r app/build/outputs/apk/debug/app-debug.apk
adb -s d79271a logcat | grep -i rupibook

# DB backup before any migration (needs psql)
./backups/backup_db.sh "$SUPABASE_DB_PASSWORD"

# Test the DB connection. URL-encode the password: @ is %40, $ is %24
psql "postgresql://postgres:<url-encoded password>@db.isqvbtclykhixguxtlkd.supabase.co:5432/postgres?sslmode=require" -c "SELECT 1"
```

### Known gotchas

- KAPT with Kotlin 1.8 on Java 21 needs the `--add-exports` flags in `gradle.properties`. They are set.
- Compose versions are set by hand in `app/build.gradle.kts`. Other libraries pull Compose UI and foundation up to 1.5.4.
- Room KAPT needs `javacOptions { option("-source", "1.8"); option("-target", "1.8") }`.
- Supabase REST uses PostgREST syntax: `?col=eq.value`, `gt.`, `lt.`, `order=`.

### Key files

```
.github/workflows/android.yml            CI: build, test, upload APK, lint
android-native/
  settings.gradle.kts                    plugin versions
  gradle/libs.versions.toml              version catalog (plugins only are used)
  gradle.properties                      JVM flags for KAPT
  app/build.gradle.kts                   app module, dependency versions
  app/src/main/AndroidManifest.xml       permissions, services, receivers
  app/src/main/assets/                   sms_rules.json, notification_packages.json
  app/schemas/                           Room schema export, keep in git
  app/src/main/java/com/rupibook/app/
    data/local/                          Room database, entities, DAOs, converters
    data/remote/                         RemoteDatabase, KtorRemoteDatabase
    data/sync/SyncEngine.kt              SyncEngine, ConflictResolver, LastWriteWinsResolver
    data/repository/                     repositories with outbox writes
    auth/                                AuthProvider, SupabaseAuthProvider, LocalAuthProvider
    automation/                          sms, notification, share, ocr (OcrEngine only)
    navigation/AppNavHost.kt             all routes
    ui/components/PremiumComponents.kt   shared UI pieces
    ui/screens/                          all screens
    ui/theme/                            Colors.kt, Shapes.kt, Theme.kt, Type.kt
    work/SyncWorker.kt                   background sync
    di/AppContainer.kt                   manual DI
    MainActivity.kt                      entry point, OAuth deep link
  app/src/test/                          SmsParserTest
app/                                     web app (React PWA), app/android is its Capacitor wrapper
supabase/schema.sql                      base schema used by the web app
supabase/migrations/001_native_sync.sql  native app schema change, not applied yet
backups/backup_db.sh                     pg_dump + CSV export
```

### Reference docs (kept separate)

- `docs/superpowers/plans/2026-11-21-native-android-master-plan.md`: the detailed native plan with TDD steps. Its status marks are old. This file wins when they differ.
- `docs/android-review.md`: full Android review by another session on 2026-11-24.
- `docs/SUPABASE_SETUP.md`: Supabase setup for the web app. The web app's setup screen links to it.
