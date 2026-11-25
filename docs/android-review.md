# RupiBook Android Review

Date: 2026-11-24
Branch reviewed: `feat/native-android` (commit `b7051ea`)
Scope: the Android app only. That is the native Kotlin app in `android-native/`, plus a short look at the old web-app APK in `app/android/`.

Note: while this review ran, another session changed `PremiumComponents.kt`, `DashboardScreen.kt`, `Colors.kt` and `gradle.properties` and staged them (not committed). The build numbers here are for commit `b7051ea`, before those changes.

This doc is the one place for the review. It says what is wrong, what to change, the best option for each thing, and the order to do it in.

---

## 1. The short answer

- The native app in `android-native/` does not build today. It has 81 compile errors in 3 files. So no APK can come from the current code.
- Even with the errors fixed, the app is a shell. Screens show hard-coded empty data. The Save buttons do not save. Six screens can never be opened.
- The look is "basic" for real reasons, not taste. The theme never applies its own fonts and shapes. Text sizes are typed by hand in 147 places. There is almost no motion. The dark-plus-neon-green look is one of the most common AI-made app looks.
- The app size is not normal. The libraries alone make a 62 MB debug APK and a 42 MB release APK. One library, ML Kit OCR, is about 38 MB of that, because it ships native code for 4 CPU types. Shipping only the phone CPU type cuts it to 13.5 MB (measured). Shrinking is also off, and 8 libraries are added but never used. See section 9.
- There is a security problem to fix first. See section 2.

Best path: do not patch the current UI. Keep the data layer (Room tables, DAOs, repositories, SMS parser), fix it, and rebuild the UI on a small, real design system. Section 11 has the phased plan.

---

## 2. Fix first: database password is public

`HANDOFF.md`, `PR-PLAN.md` and `PR-PLAN_copy.md` contain the Supabase database password in plain text. It was added in commit `d9cbfa0`. That commit is pushed to `origin/feat/native-android`. The GitHub repo page `github.com/imkrishnaaaaaaa/RupiBook` loads without login, so the repo looks public.

With that password, anyone can log in to your Postgres database directly. Row Level Security does not protect against this, because it is the owner password.

What to do, in this order:
1. Change the database password in the Supabase dashboard (Project Settings, Database, Reset password). This is the real fix.
2. Remove the password lines from the three files.
3. Optional: rewrite git history to remove it (for example with `git filter-repo`). This is less important than step 1, because forks and caches may already have it.

The Supabase anon key in `android-native/app/build.gradle.kts` is a different thing. It is meant to be public. It is only safe while every table has Row Level Security on, which `supabase/schema.sql` does.

---

## 3. Which "Axio"? There are two apps

This changes the feature list, so it needs your answer.

| | Axio by Bytes Cove | Axio (old name: Walnut) |
|---|---|---|
| Package | `com.bytescove.axio` | `com.daamitt.walnut.app` |
| Company | Bytes Cove SRLS, Italy | Axio Digital (CapFloat), India |
| Main idea | Plan your future money: runway, planned costs, scenarios | Track spending automatically from bank SMS |
| Reads SMS | No evidence. Listing says no bank link needed, data typed by you | Yes, this is its core |
| Size | Not listed | About 20 MB (v8.9.6) |
| Money model | Free with ads, Pro removes ads | Free, earns from loans, Pay Later, FDs |

Your file `axio-rupi.md` uses the Bytes Cove app. But your top must-have is SMS auto-logging, which is the Walnut app's main feature. The live Play page for the Bytes Cove app also shows only 5+ downloads, not the 50,000+ and 4.7 rating in `axio-rupi.md`. That number in your doc is likely wrong.

Your answer: the target is the feature list in your own plan (`PR-PLAN.md` and the master plan). That list mixes both apps: SMS, notification and OCR capture (Walnut style) plus runway, scenarios and pots (Bytes Cove style). Section 7.0 is now the target. Sections 7.1 and 7.2 stay as background.

The APK still tells us which app it is, and its real permissions:

```
aapt2 dump badging Axio.apk | head -1
```

---

## 4. How this review was done

- Read every Kotlin file's structure, and read in full: theme, navigation, dashboard, shared components, app setup, sync, remote database, auth, SMS and notification capture, manifest, Gradle files, CI file.
- Built a copy of `android-native/` in a scratch folder with JDK 17. This gave the real compile errors. The copy was used so the repo stays clean, because the repo tracks the `.gradle` cache folder.
- Built an empty app with the same libraries to measure how much the libraries alone weigh.
- Measured the old web-app APK in `app/android/`.
- Web research on both Axio apps (Play listing, developer site, privacy policy).
- Checked contrast numbers for the proposed colors with a script.
- Design checks used three design rule sets: an audit-first redesign method, a "distinct, not templated" design method, and core UI rules (one accent color, a fixed spacing scale, at most 3 text sizes per view, one main action per screen).

Not done: the Axio APK was not reverse engineered, because the file is not on this machine. Section 8 says how to do it.

---

## 5. Where the app stands today

| Area | State | Proof |
|---|---|---|
| Build | Broken. 81 errors | `PremiumComponents.kt` 56, `DashboardScreen.kt` 24, `Colors.kt` 1 |
| CI (GitHub Actions) | Broken twice over. Uses JDK 21, which your own notes say breaks KAPT on Kotlin 1.8. And the code does not compile | `.github/workflows/android.yml` |
| Data on screens | None. 11 screens get `emptyList()` or `0L` from `AppNavHost.kt` | `AppNavHost.kt` |
| Saving | Add expense and add income only close the screen. Nothing is written | `onSave = { ... navController.popBackStack() }` |
| Reachable screens | Auth, Dashboard, Expense log, Expense edit, Income, Settings, Capture review | Only these are ever navigated to |
| Unreachable screens | Accounts, Categories, Sources, Payment modes, Budget, Book setup | No `navigate(...)` call leads to them |
| Login | Not real. `SupabaseAuthProvider` hands every call to a local fake | `signInWithEmail` calls `LocalAuthProvider` |
| Google login | Not built. Returns an error | `signInWithGoogle` |
| Sync push | Runs, but sends the anon key, not the user's login token. With Row Level Security on, every insert should be refused | `authHeaders()` in `KtorRemoteDatabase.kt` |
| Sync pull | Not built. A `TODO` returns zeros | `pullRemoteChanges()` |
| SMS, notification, share capture | Code runs, but every capture is dropped. It looks up a book for user `0000...0000`, and no code ever creates a book | `SmsCaptureReceiver.kt`, `ShareCapture.kt`, `NotificationCaptureService.kt` |
| Tests | 6 tests, all for the SMS parser | `SmsParserTest.kt` |

The status docs (`HANDOFF.md`, `PR-PLAN.md`) say "BUILD PASSES" and about 76% done. The code does not support that.

---

## 6. Design review

### 6.1 Audit: what makes it look basic

Ranked worst first. Effort: S = small, M = medium.

| # | Problem | Why it matters | Severity | Effort |
|---|---|---|---|---|
| D1 | The theme never applies its own type scale or shapes. `RupiBookTheme` passes only `colorScheme` to `MaterialTheme` | `Typography.kt` and `Shapes.kt` are dead. Every screen falls back to defaults or hand-typed sizes | Critical | S |
| D2 | 147 hand-typed `fontSize = ...sp` values, 11 different sizes (11 to 32 sp) | No type hierarchy. Every screen looks a bit different. This is the biggest "basic app" tell | Critical | M |
| D3 | 22 different `dp` values, including 1.5, 6, 10, 20, 28, 96, 300, 320 | Spacing has no rhythm. The scale in `Colors.kt` (4, 8, 12, 16, 24, 32, 48, 64) is not used | Major | M |
| D4 | Dashboard has no single main action. Two equal big buttons (Add expense, Add income), plus two list cards | The eye has nowhere to go first. A money app's main action is "add" or "review" | Major | S |
| D5 | "Add expense" uses a trash-can icon | Looks broken and confuses users | Major | S |
| D6 | Dashboard is a menu, not a view of your money. No recent spends, no chart, no budget, no month | It looks like a settings page. Premium finance apps lead with your numbers | Critical | M |
| D7 | Shadows plus borders plus tinted icon boxes on every card | Visual noise. Premium apps use spacing and one surface change, not three effects | Major | S |
| D8 | No real motion. Only one file mentions animation. No screen transitions, no list changes, no number changes | Motion is what makes an app feel "smooth" and expensive | Major | M |
| D9 | Dark only. `darkTheme = true` is the default and the system setting is ignored | Many users and most enterprise apps use light mode | Major | S |
| D10 | System font (Roboto) with default number shapes | Money columns do not line up. Numbers jump in width when they change | Major | S |
| D11 | Caption grey `#7A7E8A` on card `#14171E` is 4.42 to 1 contrast | Below the 4.5 to 1 minimum for normal text | Minor | S |
| D12 | Settings is four full-width buttons in 18 sp text | Looks unfinished. No grouping, no icons, no links to the hidden screens | Major | S |
| D13 | Launcher icon is two plain circles in neon green | First thing users see. Reads as a placeholder | Major | S |

Rule behind D1 and D2: a design system only works if screens are forced through it. If a screen can type `fontSize = 18.sp`, it will. Text sizes should only come from `MaterialTheme.typography`.

### 6.2 Why the green theme should go

The current look is near-black `#0A0C11` with one bright green `#2CE0A7`. That exact pairing is one of the most common looks in generated apps. It also has a real money problem: green means "money in" in finance, so a green brand color fights with your income color. Red for every expense is the other half of the problem. It makes normal spending look like an error.

### 6.3 New direction: "Ledger lavender"

The idea comes from the subject. RupiBook is a rupee book. The ₹100 note is lavender, and Indian account books are ruled paper with dark ink. So the palette is cool paper, deep ink, and one indigo-lavender accent. Expenses are shown in ink, not red. Green appears only for money coming in. Red appears only for real alerts like "over budget".

Light (default)

| Token | Hex | Use | Contrast |
|---|---|---|---|
| Paper | `#F7F6FA` | Screen background | |
| Card | `#FFFFFF` | Cards, sheets | |
| Ink | `#18172B` | Main text, expense amounts | 16.3 on Paper |
| Muted | `#5E5C72` | Captions, labels | 6.0 on Paper |
| Accent (Rupi indigo) | `#4F46C8` | Main buttons, selected tab, links, charts | 6.4 on Paper. White text on it: 6.9 |
| Accent tint | `#ECEBFA` | Selected chips, soft fills | Accent text on it: 5.9 |
| Money in | `#1B7F55` | Income amounts only | 4.6 on Paper |
| Alert | `#B93A2B` | Over budget, errors only | 5.3 on Paper |

Dark

| Token | Hex | Contrast |
|---|---|---|
| Paper | `#111019` | |
| Card | `#1B1A27` | |
| Ink | `#ECEBF4` | 16.0 on Paper |
| Muted | `#A3A1B5` | 7.5 on Paper |
| Accent | `#9C95F2` | 7.2 on Paper. Use Paper-colored text on accent buttons (7.2), not white (2.6) |
| Accent tint | `#26244A` | Accent on it: 5.6 |
| Money in | `#5CC79A` | 9.1 on Paper |
| Alert | `#F08A7B` | 7.8 on Paper |

All text pairs pass the 4.5 to 1 rule (checked with a script).

Why indigo over teal, blue or black: blue is what every bank uses, black-and-gold is CRED's look, and teal is close to the green we are removing. Indigo is calm, reads as "trusted", and is not owned by a big Indian money app.

### 6.4 Type

- One family: IBM Plex Sans. It has true tabular numbers (every digit the same width, so amounts line up). It has the ₹ sign. And it has a matching Devanagari version if you add Hindi later.
- Bundle 3 weights (Regular, Medium, SemiBold), cut down to Latin plus ₹. About 60 KB each.
- Amounts always use tabular numbers (`fontFeatureSettings = "tnum"`).
- Scale, and nothing else: Display 40 (hero amount), Title 20, Body 16, Label 14, Caption 12. At most 3 of these per screen.

### 6.5 Spacing, shape, depth

- Spacing: 4, 8, 12, 16, 24, 32, 48. Screen side padding 16. Gap between sections 24.
- Corners: 12 for cards, 20 for bottom sheets, full round for chips and the add button. Three values, each with a clear job.
- Depth: no card shadows. Cards are white on Paper. Only the bottom sheet and the add button get a shadow. Hairline dividers inside lists, not borders around cards.

### 6.6 Layout

Bottom bar with 4 tabs and one raised add button in the middle:

```
+---------------------------------+
| November           [avatar]     |
|                                 |
| Spent this month                |
| ₹42,380          of ₹60,000     |
| [====pace line vs budget====]   |
|                                 |
| 3 new from SMS  ->  Review      |  <- the inbox card
|                                 |
| Today                           |
|  Swiggy         Food   ₹420     |
|  Uber           Travel ₹186     |
| Yesterday                       |
|  Salary         In   +₹85,000   |
+---------------------------------+
| Home  Activity  (+)  Plan   You |
+---------------------------------+
```

- Home: the month, spent so far, a pace line against the budget (your unique chart from the old app), the review inbox card, then recent items grouped by day.
- Activity: search, filters as chips, list grouped by day, swipe to delete or edit.
- Add (+): a bottom sheet, not a new screen. Big amount, number pad, category chips, account, date. One "Save" button.
- Plan: budgets, runway, planned costs, scenarios (Axio features live here).
- You: accounts, categories, payment modes, sources, security, export, sync, about. This is where the six hidden screens get linked.

### 6.7 The one memorable thing: the review inbox

Spend the boldness in one place. Captured SMS and notifications land in a stack of cards. Swipe right to confirm, left to dismiss, tap to fix the category. The card flies off with a spring and the Home total counts up to the new value. Neither Axio app has this. It turns automation into a 2-second habit.

Everything else stays quiet.

### 6.8 Motion rules

- Motion answers a user action. No looping or "attention" effects.
- Durations: 120 ms for taps, 220 ms for sheets and lists, 300 ms for screen changes. Standard Material easing.
- Screen change: shared element from a list row to its detail (the amount and the category icon move into place).
- Lists: items slide and fade when added or removed (`Modifier.animateItem()`).
- Numbers: when a total changes, it counts to the new value. Never on first load.
- Press: cards scale to 0.98 on press.
- Back: support predictive back (the preview when you swipe back).
- Respect the phone's "Remove animations" setting. When it is on, skip all of the above.

These need Compose 1.7 or newer. The project is on Compose 1.4.3, so the upgrade in Phase 1 comes first.

### 6.9 What to keep from the current UI

- The amount number pad idea in `ExpenseEditScreen.kt`.
- Confidence badges on captured items.
- The spacing scale numbers in `Colors.kt` (just enforce them).

---

## 7. Feature comparison

Status words:
- Works: code exists and is wired to data.
- Not wired: screen or logic exists but nothing connects it.
- Missing: no code.

### 7.0 The target: every feature in your plan

Source: the feature checklist in `PR-PLAN.md` and phases 3 to 7 of `docs/superpowers/plans/2026-11-21-native-android-master-plan.md`. "Plan says" is what those files claim. "Real state" is what the code shows at commit `b7051ea`. "Phase" points to section 11.

Must-haves

| Feature | Plan says | Real state | Phase |
|---|---|---|---|
| SMS auto-parsing | Done | Parser and receiver exist with 6 tests. Every capture is dropped (no book). No debit vs credit check. Rules JSON never read | 4 |
| Email auto-parsing | Not started | Missing. An `ingest_keys` table exists, which fits a forwarding approach | 4 |
| Bank notification parsing | Done | Service exists. Package names look made up. Captures dropped (no book) | 4 |
| Receipt OCR | Done | `OcrEngine.kt` exists. `OcrCaptureSource.kt` and `OcrParser.kt` do not exist. No screen opens it | 4 |
| Income tracking | Done | Screen exists. Save does nothing | 3 |
| Accounts | Done | Screen exists. Cannot be opened, gets empty data | 3 |
| Zero-touch auto logging | Partial | Not working end to end | 4 |

Core and setup

| Feature | Plan says | Real state | Phase |
|---|---|---|---|
| Add, edit, delete expense | Done | Screens exist. Nothing saves | 3 |
| Expense log with filters | Done | Screen exists. Empty data | 3 |
| Categories, sources, payment modes | Done | Screens exist. Cannot be opened | 3 |
| Book setup wizard | Done | Screen exists. Never shown | 3 |
| Review queue (confirm, edit, duplicate, dismiss) | Done | Screen and repository calls exist. Receives an empty list | 4 |
| Email login | Done | Fake. Goes to a local stub | 3 |
| Forgot password screen | Done | File does not exist | 3 |
| Google login | Pending | Not built | 3 |
| Local-only private mode | Pending | Not built | 3 |
| Biometric lock on resume | Done | Not wired. Returns success without asking | 4 |
| Sync push and pull | Done | Push sends wrong token and wrong units. Pull is a `TODO` | 3 |

Plan and analytics

| Feature | Plan says | Real state | Phase |
|---|---|---|---|
| Budgets: category and overall, with alerts | Done (screen) | Screen exists. Cannot be opened | 3 |
| Custom budget periods (weekly, monthly, custom) | Not started | Missing | 5 |
| Custom month start day (for example the 25th) | Not started | Missing | 5 |
| Financial runway | Not started | Missing | 5 |
| Planned expenses over time (EMIs, temporary costs) | Not started | `autopay` table only | 5 |
| Scenarios, including inflation and return | Not started | Missing | 5 |
| Asset pots: savings, investments, property, debts | Not started | Missing | 5 |
| Subscriptions and cancel reminders | Not started | Missing | 5 |
| Charts: Sankey, period compare, merchants, payment modes | Not started | Missing | 5 |
| Year in review ("Money Wrapped") | Not started | Missing | 6 |
| Multi-currency with past rates | Not started | Missing | 6 |

Platform

| Feature | Plan says | Real state | Phase |
|---|---|---|---|
| Widgets (runway, quick add, budget) | Not started | Missing | 6 |
| Quick Settings tile | Not started | Missing | 6 |
| Tablet two-pane layout | Not started | Missing | 6 |
| CSV and JSON export and import | Not started | Missing | 4 |
| Google Drive backup (optional) | Not started | Missing | 6 |
| Notifications: budget alerts, autopay, daily digest | Not started | Missing | 5 |
| Light, dark, system theme | Not started | Dark only | 2 |
| Dynamic colors (colors from your wallpaper) | Not started | Missing | 6, as an off-by-default switch. Turning it on replaces the brand palette |
| Onboarding | Not started | Missing | 3 |
| Accessibility | Not started | Missing | 6 |
| Signed release on GitHub, Obtainium install | Not started | No keystore, no signing | 1 and 6 |
| Web app (PWA) parity | Not started | Out of scope. This review is Android only | none |

Email parsing, best option: give each user a private forwarding address. They set a Gmail filter to forward bank emails to it. A small server function parses the email and writes a capture. Why this over reading Gmail directly: the Gmail read permission needs a paid Google security audit for any public app. Forwarding needs no Google approval. Not tested.

### 7.1 Against Axio by Bytes Cove

| Axio feature | What it does | RupiBook today | Best option |
|---|---|---|---|
| Financial runway | How long savings last with no income | Missing | Build. Pure math on accounts plus planned costs. Phase 5 |
| Planned expenses over time | Regular costs, EMIs, temporary costs with start date and length | Partly: `autopay` table exists, Not wired | Extend `autopay` with an end date. Phase 5 |
| Scenarios (what if) | Compare plan vs "cut spending", "lose income", "one big purchase" | Missing | Build after runway. Phase 5 |
| Asset pots | Savings, investments, property, debts with dated updates | Partly: `accounts` table, Not wired | Add a `kind` and a balance history table. Phase 5 |
| Multi-currency | Per item currency with live and past rates | Missing | Build late. It is in your plan, but it touches every amount on every screen. Phase 6 |
| CSV and JSON import and export | Backup and move data | Missing | Build. Phase 4. Cheap and builds trust |
| Tablet layout | Sidebar on big screens | Missing | Use `NavigationSuiteScaffold`, which switches bar to rail by itself. Phase 3 |
| Home widget, Quick Settings tile | Runway widget, quick add tile | Missing | Build "quick add" tile and a "spent this month" widget. Phase 6 |
| Device lock | Biometric or phone PIN | Biometric library added, Not wired | Build with `BiometricPrompt` and `DEVICE_CREDENTIAL`. Phase 4 |
| Local only, no account | Works without sign up | Not wired (fake local login) | Make "use without account" real. Sync becomes optional. Phase 3 |
| Wear OS, voice input | Watch summary, voice add | Missing | Skip. Low value for effort |
| Ads and Pro | Paid tier | None | Keep ad free. It is a selling point |

### 7.2 Against Axio (Walnut), the SMS app

| Feature | RupiBook today | Best option |
|---|---|---|
| Auto-track from bank SMS | Parser exists and has tests. Captures are dropped (no book) | Fix the book bug, add debit vs credit detection, read past SMS on first run. Phase 4 |
| Account balance from SMS | Missing | Parse "Avl bal" lines into the account. Phase 4 |
| Bills and reminders | Missing | Use `autopay` plus a notification the day before. Phase 5 |
| Budgets | Screen exists, Not wired, unreachable | Wire and link from Plan. Phase 3 |
| Split bills | Missing | Later. Needs contacts and settle-up. Phase 6 or skip |
| Receipt photo / OCR | ML Kit engine exists, no screen uses it | Use Android's photo picker plus the engine. Phase 4 |
| Export | Missing | Phase 4 |
| Loans, Pay Later | None | Do not copy. It is their business, not a user feature |

### 7.3 Where RupiBook can win

- Review inbox with swipe (6.7). Neither Axio has it.
- Both planning (Bytes Cove) and auto tracking (Walnut) in one app.
- Pace-vs-budget line from the old web app.
- Multi-device sync through your own Supabase. Bytes Cove Axio has no Android sync.
- No ads, no loans.

---

## 8. How to reverse engineer the Axio APK

Tool: `rea` (github.com/morluto/rea). It is a command line tool and MCP server [a plug-in that gives an AI agent extra tools]. For APKs it runs JADX [turns Android app code back into readable Java] and returns JSON.

Needs: Node.js, JDK 17 or newer, and the `jadx-headless-mcp-0.8.0-all.jar` file with `REA_JADX_MCP_JAR` pointing to it.

```
npx rea-agents setup
rea inspect-android-package /path/Axio.apk
rea search-android-classes /path/Axio.apk MainActivity
rea inspect-android-class /path/Axio.apk <class name>
rea trace-android-references /path/Axio.apk <class name>
```

Things to check, so the work is useful and fair:
- Manifest: permissions (does it ask for `READ_SMS`?), screens, widgets, tiles.
- Resources: color values, font files, motion durations, screen layouts.
- APK size breakdown: `unzip -l Axio.apk | sort -rn | head`.
- Use it to learn how features work. Do not copy their code or art. Decompiling another company's app may break its terms of service.

Cautions: `setup` edits your agent config (it backs it up and shows a plan first). `npx` downloads and runs code from npm. The repo's star count (476k for a repo made in April 2026) looks inflated. Not tested on this machine.

---

## 9. App size

### 9.1 Is it normal?

No. It is about 10 to 20 times bigger than it needs to be.

Test: an empty app (one line of text on screen) with exactly the same libraries and settings as `android-native/`. This shows what the libraries alone cost, before any of your code.

| Build | Size |
|---|---|
| Debug, all CPU types (what you install while testing) | 61.9 MB |
| Release with shrinking ON, all 4 CPU types | 42.0 MB |
| Release, shrinking ON, phone CPU only (`arm64-v8a`) | 13.5 MB |
| Release, shrinking ON, phone CPU only, no ML Kit | 1.8 MB |

What this means:
- ML Kit text recognition (the OCR library) is about 38 MB of native code. It ships 4 copies, one for each CPU type (`arm64-v8a`, `armeabi-v7a`, `x86`, `x86_64`). Real phones only need `arm64-v8a`. The `x86` ones are for emulators.
- Everything else (Compose, Room, Ktor, WorkManager) shrinks to under 2 MB.
- The real project has shrinking off, so its release build would be bigger than 42 MB. Your current keep rules would also stop most shrinking. This was not measured, because the project does not compile.
- The old web-app debug APK in `app/android/` is 8.0 MB. That is normal for a debug build. Most of it is debug code (8.4 MB unpacked) and 12 splash PNGs (about 3.3 MB unpacked).

### 9.2 Why it is big

| Cause | Where | Fix | Expected effect |
|---|---|---|---|
| Shrinking is off for release | `app/build.gradle.kts` has no `buildTypes` block, so `isMinifyEnabled` is false | Turn on `isMinifyEnabled = true` and `isShrinkResources = true` for release | Biggest single cut |
| Keep rules block shrinking | `proguard-rules.pro` keeps all of `androidx.compose.**`, `kotlinx.coroutines.**`, `io.ktor.**`, `okhttp3.**`, `androidx.room.**` and more | Delete almost all of it. Libraries ship their own rules. Keep only the rule for your `@Serializable` classes if needed | Lets the shrinker work at all |
| 8 libraries added but never used | CameraX (4 parts), Coil, security-crypto, datastore-rxjava3 (pulls in RxJava), room-paging, browser, ktor-logging | Remove them | Smaller APK and faster builds |
| Test library in the app | `kotlinx-coroutines-test` is `implementation` | Make it `testImplementation` | Removes test code from the APK |
| Tooling in the app | `ui-tooling` is `implementation` | Keep only the `debugImplementation` line | Removes preview tooling from release |
| Two design libraries | Material 2 (`compose.material`) and Material 3 both added | Keep Material 3 only | Smaller |
| Icons library | `material-icons-extended` is huge. Code uses 10 icons | Copy those 10 as vector XML, or use `material-icons-core` | Big cut in debug, small in release |
| AppCompat | Only used for the XML theme parent | Use `android:Theme.Material.Light.NoActionBar` as parent and drop AppCompat | Smaller |
| ML Kit OCR ships 4 copies of its native code | `com.google.mlkit:text-recognition` | Best: ship only `arm64-v8a` (`ndk { abiFilters += "arm64-v8a" }`), or build one APK per CPU type (`splits { abi { ... } }`). Other option: the Play Services version (`play-services-mlkit-text-recognition`), which downloads the model on the phone but needs Google Play | 42.0 MB down to 13.5 MB (measured). Play Services version: under 2 MB plus a one-time download (not measured) |
| Unused asset files | `sms_rules.json`, `notification_packages.json` are never read | Use them or delete them | Tiny |
| Old web-app APK only: 12 splash PNGs | `app/android` debug APK, about 3.3 MB of splash images | Use one vector splash | Only matters if you still ship the web app |

### 9.3 Target

Based on the test above, plus room for your own code, fonts and icons:

| Choice | Expected release size |
|---|---|
| Bundled ML Kit, `arm64-v8a` only | about 15 MB |
| Play Services ML Kit (model downloads later) | about 3 to 4 MB |
| No OCR | about 3 MB |

For context, Walnut Axio is about 20 MB with many more features.

Best option: ship `arm64-v8a` only with bundled ML Kit for now. It keeps your "no Google Play needed" goal, and nearly every phone from the last 7 years is `arm64-v8a`. Move to the Play Services version later if size matters more than that goal.

---

## 10. Code quality review

Ranked worst first. Rule for each is in the last column, so it carries to next time.

| # | Problem | Where | Fix | Rule |
|---|---|---|---|---|
| C1 | Local database is wiped on any schema change | `fallbackToDestructiveMigration()` in `AppDatabase.kt` | Remove it. Write a `Migration` for each version bump. Add a test with `MigrationTestHelper` | In an offline-first money app, the phone may hold the only copy of the data. Never wipe it |
| C2 | Amounts are stored in paise (`Long`) in the app but sent raw to a `numeric(12,2)` rupees column | `expenseToJson` in `ExpenseRepository.kt`, schema `amount numeric(12,2)` | Convert at the network edge: paise / 100 with 2 decimals. Test it | Convert units at one boundary, and test that boundary |
| C3 | JSON built by joining strings | `expenseToJson`, notification capture | Use `@Serializable` data classes and `Json.encodeToString` | A note with a `"` in it breaks hand-made JSON. Use the serializer you already have |
| C4 | `null` sent as the text `"null"` | `"source_id":"${expense.sourceId ?: "null"}"` | Same fix as C3 | Same |
| C5 | Sync sends the anon key, not the user token | `authHeaders()` | Send `Authorization: Bearer <access token>` from the session | Row Level Security can only check a user it can see |
| C6 | `Map<String, Any>` decoded with kotlinx.serialization | `KtorRemoteDatabase.kt` | Decode to `JsonObject` or real data classes | kotlinx.serialization has no serializer for `Any`. It fails at runtime |
| C7 | No ViewModels. UI state lives in the nav graph | `AppNavHost.kt` | One `ViewModel` per screen with a `StateFlow<UiState>` | Screens show state, ViewModels own it. This survives rotation and can be tested |
| C8 | Placeholder user and book IDs (`0000...0001`) in 11 places | `AppNavHost.kt`, capture files | A `CurrentBook` holder in `AppContainer`, set after onboarding | A magic ID copied 11 times is 11 bugs later |
| C9 | Two dependency lists disagree | `libs.versions.toml` says Ktor 3.0.2. `app/build.gradle.kts` hard-codes Ktor 2.3.7 and ignores the catalog | Use the catalog only | One source of truth for versions |
| C10 | Old toolchain | Kotlin 1.8.22, AGP 8.1.1, Compose 1.4.3, Material 3 1.1.2, KAPT | Kotlin 2.x with the Compose compiler plugin, a Compose BOM, KSP for Room, current AGP | The JDK problems in your notes all come from this. Modern motion APIs need it too |
| C11 | Machine-specific paths in git | `gradle.properties` has `org.gradle.java.home=/tmp/jdk-17...`. `local.properties` is tracked. `.gradle/` (193 files) is tracked | Remove the line, untrack both, add them to `.gitignore` | Files that differ per machine never go in git |
| C12 | SMS: no debit vs credit check | `SmsParser.kt` | Detect "debited / spent / paid" vs "credited / received". Ignore OTP and promo SMS | A salary SMS must not become an expense |
| C13 | Notification capture: package names look made up | `NotificationCaptureService.kt` (for example `com.hdfc.bank`, `com.sbi`). Also differs from `notification_packages.json` | Check each name on the Play Store. Keep one list, loaded from the JSON | Verify external IDs against the real source |
| C14 | `"rs"` matches any word with "rs" in it | `looksLikeTransaction` | Match `Rs.` or `Rs ` with a word boundary | Substring checks on words need boundaries |
| C15 | Each receiver and service makes its own coroutine scope that is never cancelled | `SmsCaptureReceiver`, `NotificationCaptureService` | Receiver: `goAsync()` then hand work to WorkManager. Service: cancel in `onDestroy` | A receiver may be killed right after `onReceive` returns |
| C16 | Theme code casts to `AppCompatActivity`, but `MainActivity` is a `ComponentActivity` | `Theme.kt` | Delete that block. `enableEdgeToEdge()` already handles system bars | Dead code that looks alive is worse than none |
| C17 | OAuth deep link result is thrown away | `MainActivity.handleDeepLink` | Wire when Google login is built | |
| C18 | Duplicate imports, unused imports, fully qualified names everywhere | Most UI files | Fixed by the rewrite. Turn on ktlint or detekt in CI | Let a tool catch style, so review can catch logic |
| C19 | `READ_EXTERNAL_STORAGE`, `READ_MEDIA_IMAGES`, `FOREGROUND_SERVICE_CAMERA`, `CAMERA`, `USE_FINGERPRINT` asked but not needed | `AndroidManifest.xml` | Remove. Photo picker needs no permission. `USE_BIOMETRIC` is enough | Ask only for what you use. Users read the permission list |
| C20 | Backup rules exclude the database from Android backup | `backup_rules.xml` | Fine if sync works. Until then, it means a phone reset loses everything. Add CSV and JSON export (Phase 4) | |

What is good and should stay:
- Money as `Long` paise inside the app. Never `Double`.
- Room tables with soft delete and an outbox table for sync. The right shape for offline-first.
- Repositories behind interfaces, and a simple manual `AppContainer`. No need for Hilt in a one-person app.
- The SMS parser has tests. Grow them with real (anonymized) SMS samples.

---

## 11. Phased roadmap

Each phase ends with a working app. Design, features, code quality and size get equal weight, spread across phases.

```
Phase 0 -> Phase 1 -> Phase 2 -> Phase 3 -> Phase 4 -> Phase 5 -> Phase 6
 safety    foundation  design     make it     automation  plan       polish
           + size      system     real        + trust     (Axio)     + release
```

### Phase 0: Safety and cleanup (1 day)

- Change the Supabase database password (section 2). Remove it from the three docs.
- Untrack `.gradle/` and `local.properties`. Remove the `/tmp` Java path from `gradle.properties`.
- Delete the docs in section 12 that you approve.

Done when: no secret in the repo, `git status` clean after a build.

### Phase 1: Modern foundation and size (3 to 5 days)

Approach: upgrade first, then fix the build. Fixing 81 errors on a 2023 toolchain is wasted work.

- Upgrade: Kotlin 2.x, Compose compiler Gradle plugin, Compose BOM, Material 3 current, AGP current, KSP for Room (drop KAPT), JDK 17 or 21 in CI.
- Use `libs.versions.toml` only.
- Remove the 8 unused libraries, Material 2, AppCompat, test and tooling from `implementation`.
- Turn on R8 shrinking for release. Replace `proguard-rules.pro` with only what is needed.
- Make `PremiumComponents.kt` and `DashboardScreen.kt` compile by deleting them, and use a plain placeholder Home until Phase 2.
- Add a release signing config read from environment variables.
- CI: build, unit tests, lint, and print the release APK size.

Done when: CI is green, release APK builds, size is written down as the baseline.

### Phase 2: Design system (4 to 6 days)

Approach: build a small set of parts on top of Material 3, not a big custom kit. Every screen must use them.

- `RupiBookTheme`: color tokens from 6.3 for light and dark, the IBM Plex type scale from 6.4, shapes from 6.5. Pass all three to `MaterialTheme`. Follow the system dark mode setting.
- About 8 parts: `AmountText` (tabular numbers, count-up), `MoneyRow`, `SectionHeader`, `AppCard`, `CategoryChip`, `PrimaryButton`, `EmptyState`, `AmountSheet` (number pad in a bottom sheet).
- Motion tokens (6.8) in one file, with the "Remove animations" check.
- New launcher icon: ₹ mark in indigo on paper, as an adaptive icon.
- A preview screen that shows every part in light and dark.
- Lint rule or simple check in CI: no `fontSize =` and no raw `Color(0x` outside the theme folder.

Done when: preview screen looks right in both modes, and the check passes.

Why build on Material 3 instead of fully custom: Material 3 gives touch targets, ripple, accessibility and predictive back for free. A custom kit would need all of that rebuilt.

### Phase 3: Make it real (1.5 to 2 weeks)

- One `ViewModel` per screen with a `UiState`. Remove all `emptyList()` and `0L` from the nav graph.
- Type-safe navigation routes. Bottom bar with Home, Activity, Add, Plan, You (6.6). Link the six hidden screens from You and Plan.
- First-run onboarding: create the first book and default categories. This also fixes the dropped captures.
- "Use without account" as a real option. Real Supabase email login over REST, with token refresh.
- Sync: send the user token, convert paise to rupees, build pull, and add tests for the conversion.
- Remove `fallbackToDestructiveMigration()` and add a migration test.
- Redesign Home, Activity, Add sheet, You with the new parts.

Done when: you can add, edit, delete and see expenses and income after an app restart, and they appear in Supabase with correct rupee amounts.

### Phase 4: Automation and trust (1.5 to 2 weeks)

- SMS: debit vs credit, ignore OTP and promo, read balance lines, read the last 90 days of SMS on first run (with clear consent text).
- Load bank sender and app package lists from the JSON assets. Verify every package name.
- Email parsing through a private forwarding address (see 7.0).
- Review inbox with swipe cards (6.7).
- OCR from a photo using the system photo picker. Write the missing receipt parser.
- Device lock with `BiometricPrompt`.
- CSV and JSON export and import.
- Grow parser tests with real samples.

Done when: a real bank SMS and a forwarded bank email both show up in the inbox, and one swipe saves each.

### Phase 5: Plan features, Axio parity (2 to 3 weeks)

- Budgets wired with the pace line on Home. Custom budget periods. Custom month start day.
- Planned expenses (extend `autopay` with end date and length).
- Subscriptions with cancel reminders.
- Runway: reserves divided by planned monthly spend, with an end date.
- Scenarios: copy the plan, change one thing (including inflation and return), compare two lines on one chart.
- Asset pots: savings, investments, property, debts, with dated balance updates.
- Charts: Sankey (money in to categories), this month vs last, merchants, payment modes.
- Local notifications: budget alerts, autopay logged, daily digest, bill reminders.

Done when: Plan tab answers "how long would my money last" and "what if I cut X", and every chart in the plan is on screen.

### Phase 6: Platform, polish and release (1.5 to 2 weeks)

- Quick Settings tile for quick add. Widgets for runway, quick add and budget.
- Tablet two-pane layout through `NavigationSuiteScaffold`.
- Multi-currency with past rates (Frankfurter API).
- Optional Google Drive backup.
- Year in review ("Money Wrapped").
- Dynamic colors as an off-by-default switch.
- Baseline profile for fast start.
- Accessibility pass: TalkBack labels, 48 dp touch targets, font scale 200%.
- Release on GitHub Releases with checksums. Test install with Obtainium. Write the final size in this doc.

Done when: every row in section 7.0 (except PWA parity) is built, the release APK is signed and under the size target, and the accessibility pass is clean.

---

## 12. Docs: which ones to delete

Nothing has been deleted. You decide.

| File | Keep or delete | Why |
|---|---|---|
| `docs/android-review.md` | Keep | This review |
| `docs/superpowers/plans/2026-11-21-native-android-master-plan.md` | Keep for now | The original plan. Useful history. Replace with this review once you agree with it |
| `docs/SUPABASE_SETUP.md` | Keep | Still true setup steps for the backend |
| `app/README.md` | Keep or delete | Default Vite template text. Delete if you are freezing the web app |
| `PR-PLAN_copy.md` | Delete | An older copy of `PR-PLAN.md`. Contains the database password |
| `PR-PLAN.md` | Delete | Its status ("76% done", "build passes") is wrong. Contains the database password. Its full feature list is copied into section 7.0, so nothing is lost |
| `HANDOFF.md` | Delete | Same wrong status. Contains the database password |
| `TALK.md` | Delete | Another copy of the handoff plus an agent log |
| `CURRENTLY_WORKING.md` | Delete | Session log for one old agent run |
| `NEW_AGENT_PROMPT.md` | Delete | Prompt for an old agent. Its build fix advice is out of date |
| `axio-rupi.md` | Delete | Compares against the web app, uses wrong Axio numbers. Replaced by section 7 |
| `revamp.md` | Delete | September plan for the web app revamp. Done or replaced |
| `checklist.md` | Delete | Checklist for that same revamp |
| `todo.md` | Delete | Web-app UX fixes from September |
| `monitor_changes.sh` (not a doc) | Delete | Points to an old Linux path (`/home/krishna/IMK/...`). Not used here |

---

## 13. Decisions you need to make

1. Answered: the target is the feature list in your plan (section 7.0).
2. OCR: keep the bundled ML Kit model (bigger APK, no Play Services) or the Play Services version (smaller APK, needs Google Play)?
3. Is the old web app (`app/`) frozen? If yes, it can leave this branch later.
4. Accept the "Ledger lavender" palette, or ask for 2 more options.

---

## 14. Certainty

Verified (ran or measured):
- The 81 compile errors and which files they are in (built a copy with JDK 17 and build-tools 34).
- Library usage counts (searched the source).
- Which screens are navigated to, and the placeholder IDs (searched the source).
- Contrast numbers for the palette (script).
- The old web-app APK size and its biggest files (`unzip -l`).
- The repo page loads without login.
- The library-only size test in section 9.

From reading code only, not run on a phone:
- Captures being dropped, sync auth failing, the paise-to-rupees error, the `Map<String, Any>` runtime failure.

From web research, not checked against the APK:
- Axio feature lists, and that Bytes Cove Axio does not read SMS.
- The `rea` tool behavior.
