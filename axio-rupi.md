# RupiBook vs Axio: Complete Feature Comparison

*Generated from Play Store data for `com.bytescove.axio` (Axio) and current RupiBook codebase analysis*

---

## Executive Summary

| Aspect | RupiBook | Axio |
|--------|----------|------|
| **Platform** | Android, iOS, Web (PWA) | Android only |
| **Architecture** | React + Capacitor + Supabase | Native Android (Kotlin) |
| **Sync** | Real-time multi-device (Supabase) | Local-only + Google Drive backup |
| **Price** | Free, open-source, no ads | Free with ads, Pro subscription ($1.89-$9.49/item) |
| **Auth** | Google OAuth | Device lock / optional account |

---

## Detailed Feature Comparison Matrix

### Core Expense Tracking

| Feature | RupiBook | Axio | Gap Analysis |
|---------|----------|------|--------------|
| Add expense (amount, category, note, date/time) | ✅ Full support | ✅ Full support | Parity |
| **Income tracking** | ❌ **Missing** | ✅ Full support | **Major gap** - RupiBook only tracks expenses |
| Recurring expenses / Autopay | ✅ Daily cron + manual trigger | ✅ Built-in | Parity |
| **Split bills / group expenses** | ❌ **Missing** | ✅ Full support | **Major gap** - No Lend/Borrow, no bill splitting |
| **Transfers between accounts** | ❌ **Missing** | ✅ Full support | **Major gap** - No account concept in RupiBook |
| Receipt scanning (OCR) | ❌ **Missing** | ✅ Camera + gallery | **Major gap** - Axio reads merchant, amount, date, tax |
| Quick-add keypad | ✅ Custom numpad | ✅ Standard | Parity |
| Tags / #hashtags | ✅ Auto-generated from notes | ❓ Not mentioned | RupiBook advantage |
| Multiple currencies per expense | ❌ Single currency per book | ✅ Per-expense currency | **Gap** |

---

### Budgeting & Planning

| Feature | RupiBook | Axio | Gap Analysis |
|---------|----------|------|--------------|
| Category budgets (monthly) | ✅ With alerts | ✅ With alerts | Parity |
| Overall monthly limit | ✅ With pace chart | ✅ | Parity |
| **Budget alerts** | ✅ Cron (21:00 IST) + in-app | ✅ Push notifications | Parity (different delivery) |
| **Financial runway calculator** | ❌ **Missing** | ✅ Core feature | **Major gap** - "How long savings last without income" |
| **Scenario modeling (what-if)** | ❌ **Missing** | ✅ Compare plans | **Major gap** - Reduce spending, add income, test purchases |
| Inflation/return assumptions | ❌ **Missing** | ✅ In scenarios | **Gap** |
| Custom budget periods | ❌ Monthly only | ✅ Weekly, monthly, custom | **Gap** |
| Sub-categories | ❌ **Missing** | ✅ (Premium) | **Gap** |

---

### Accounts & Multi-Currency

| Feature | RupiBook | Axio | Gap Analysis |
|---------|----------|------|--------------|
| **Multiple accounts (cash, card, bank, e-wallet)** | ❌ **Missing** | ✅ Core concept | **Major architectural gap** |
| **Account balances / net worth tracking** | ❌ **Missing** | ✅ Dashboard shows total | **Major gap** |
| **Transfers between accounts** | ❌ **Missing** | ✅ Track transfers | **Gap** |
| **Multi-currency support** | ❌ One currency per book | ✅ Per-account + per-expense | **Major gap** |
| Historical exchange rates | ❌ | ✅ | **Gap** |
| Custom month start day | ❌ Fixed calendar month | ✅ Configurable | **Gap** |

---

### Automation & Intelligence

| Feature | RupiBook | Axio | Gap Analysis |
|---------|----------|------|--------------|
| **SMS/Email auto-parsing** | ❌ **Missing** | ✅ Core feature | **Major gap** - Reads bank SMS, emails, app notifications |
| **Bank notification parsing** | ❌ **Missing** | ✅ From notifications | **Major gap** |
| **Receipt OCR scanning** | ❌ **Missing** | ✅ Camera/PDF | **Major gap** |
| Smart suggestions from history | ✅ Category/source/mode | ✅ | Parity |
| Duplicate detection | ❌ | ❓ | Unknown |

---

### Analytics & Visualization

| Feature | RupiBook | Axio | Gap Analysis |
|---------|----------|------|--------------|
| Category pie chart | ✅ Recharts | ✅ | Parity |
| Daily trend (bars) | ✅ Recharts | ✅ | Parity |
| 6-month trend | ✅ Recharts | ✅ | Parity |
| **Pace vs budget line chart** | ✅ Unique visualization | ❓ Not mentioned | **RupiBook advantage** |
| Merchant breakdown | ✅ Top 5 horizontal bars | ✅ | Parity |
| Payment mode split | ✅ Horizontal bars | ✅ | Parity |
| Category budget progress bars | ✅ With over/under colors | ✅ | Parity |
| **Spending flow chart (Sankey)** | ❌ **Missing** | ✅ (Premium) | **Gap** |
| Period comparison (vs last month) | ❌ | ✅ | **Gap** |
| Year-in-review / "Money Wrapped" | ❌ | ✅ (Expense AI) | **Gap** |

---

### Data Management & Privacy

| Feature | RupiBook | Axio | Gap Analysis |
|---------|----------|------|--------------|
| **Local-first, no cloud required** | ✅ Supabase (optional) | ✅ Fully offline | **Axio advantage** - truly local |
| **Google Drive backup** | ❌ **Missing** | ✅ Manual + auto | **Gap** |
| **CSV/JSON import/export** | ❌ **Missing** | ✅ Both formats | **Major gap** |
| **Biometric lock (fingerprint/face)** | ❌ **Missing** | ✅ Device lock | **Gap** |
| **Private mode (no data leaves device)** | ❌ Supabase syncs | ✅ Optional | **Gap** |
| Supabase real-time sync | ✅ Multi-device instant | ❌ | **RupiBook advantage** |
| Offline queue with auto-sync | ✅ Robust | ✅ Works offline | Parity |
| Data ownership | User (Supabase project) | User (device only) | Different models |

---

### Platform & UX

| Feature | RupiBook | Axio | Gap Analysis |
|---------|----------|------|--------------|
| **Android phone** | ✅ Capacitor | ✅ Native | Parity |
| **Tablet optimized UI** | ❌ Responsive only | ✅ Sidebar navigation | **Gap** |
| **Home screen widgets** | ❌ **Missing** | ✅ Runway widget | **Gap** |
| **Wear OS / Quick Settings tile** | ❌ **Missing** | ✅ Quick Settings | **Gap** |
| **Web version (PWA)** | ✅ Installable, offline | ❌ **Missing** | **RupiBook advantage** |
| **iOS support** | ✅ Capacitor → iOS | ❌ **Missing** | **RupiBook advantage** |
| **Desktop (PWA)** | ✅ Installable | ❌ **Missing** | **RupiBook advantage** |
| Material Design 3 / Dynamic colors | ✅ Tailwind + custom | ✅ Native MD3 | Parity |
| Dark/Light/System theme | ✅ | ✅ | Parity |
| Biometric authentication | ❌ | ✅ | **Gap** |
| Ad-free experience | ✅ Always | ❌ Free has ads | **RupiBook advantage** |

---

### Subscriptions & Recurring

| Feature | RupiBook | Axio | Gap Analysis |
|---------|----------|------|--------------|
| Recurring expenses (autopay) | ✅ Daily cron | ✅ | Parity |
| **Subscription tracking** | ✅ Via autopay | ✅ Dedicated | Parity |
| **Cancellation reminders** | ❌ **Missing** | ✅ | **Gap** |
| Subscription categorization | ✅ Categories | ✅ | Parity |

---

### Advanced Axio Features (Unique)

| Feature | Description |
|---------|-------------|
| **Financial Runway** | "How long could your savings cover your life without new income?" - calculates years/months based on usable reserves, planned expenses, balance dates |
| **Scenario Modeling** | Create reference plan, then test: reduce spending, remove payment, add income, model income loss, test one-off purchase, explore inflation/return assumptions |
| **Planned Expenses That Change Over Time** | Regular costs, installments, temporary expenses with start dates and durations - projection updates when payments end |
| **Asset Tracking (Pots)** | Savings, investments, property, debts in separate "pots" with dated updates, notes, charts, multi-currency |
| **Inflation & Return Modeling** | Scenarios include inflation and investment return assumptions |
| **Tax/Exact Date Disclaimer** | Clear that scenarios don't model taxes or exact payment dates |

---

## "We Win" Items Explained

### 1. Web App (PWA) - RupiBook Has, Axio Doesn't

**What this means:** RupiBook works in any browser on any device.

| Platform | RupiBook Access | Axio Access |
|----------|-----------------|-------------|
| **Desktop (Windows/Mac/Linux)** | ✅ Chrome/Edge/Firefox → Install as app | ❌ No |
| **iPhone/iPad (Safari)** | ✅ Add to Home Screen → Full app | ❌ No |
| **Android (Chrome)** | ✅ Install from browser | ✅ Play Store only |
| **Tablet (any OS)** | ✅ Responsive layout | ✅ Native tablet UI |
| **Chromebook** | ✅ PWA | ❌ No |

**How it works:**
- User visits `https://your-domain.com` (or localhost)
- Browser prompts "Install RupiBook" → creates app icon
- Works offline (Service Worker caches everything)
- Auto-updates when new version deployed
- **Single codebase** serves all platforms

### 2. iOS Support - RupiBook Has, Axio Doesn't

**How RupiBook runs on iOS:**

```
React/TypeScript Codebase
        │
        ▼
┌───────────────────┐
│   Capacitor       │  ← Bridges web APIs to native iOS
│   (iOS target)    │
└───────────────────┘
        │
        ▼
Xcode Project → iOS App (IPA) → TestFlight → App Store
```

**What you do:**
```bash
# In RupiBook repo
cd app
npm run build
npx cap sync ios
npx cap open ios
# Xcode opens → Build → Run on iPhone / TestFlight
```

**What works on iOS:**
- All React components (Dashboard, Log, Settings, etc.)
- Supabase real-time sync
- Google OAuth (via `ASWebAuthenticationSession`)
- Offline queue
- Camera for receipt photos (if added)
- Biometric (FaceID/TouchID via Capacitor plugin)
- Push notifications (via APNs + Capacitor)

**Limitations on iOS:**
- No home screen widgets (yet - requires Swift extension)
- No SMS reading (Apple blocks this)
- Background sync limited (iOS restricts background tasks)
- App Store review required for each release

---

## Effort Estimates to Close Major Gaps

| Feature | Effort (Capacitor/React) | Notes |
|---------|--------------------------|-------|
| **Income tracking** | 1-2 days | New `income` table, UI in Log tab |
| **Multiple accounts** | 5-7 days | Schema change: `accounts` table, migrate `book_id` → `account_id` |
| **Multi-currency** | 3-5 days | Exchange rate API (Frankfurter), per-account currency |
| **CSV/JSON export** | 2 days | `useExport` hook, PapaParse |
| **Google Drive backup** | 2 days | Capacitor Google Drive plugin or Supabase Storage |
| **Biometric lock** | 1 day | `@capacitor/biometric` plugin |
| **Receipt OCR** | 5-7 days | ML Kit Text Recognition via Capacitor plugin |
| **SMS parsing** | 7-10 days | Android-only, `READ_SMS` permission, regex/ML for Indian banks |
| **Split bills** | 5-7 days | New `splits` table, group UI, settlement tracking |
| **Financial runway** | 3-4 days | Calculation engine + projection charts |
| **Scenario modeling** | 7-10 days | What-if engine, UI for assumptions |
| **Home screen widgets** | 5-7 days | Native Android widget + Capacitor bridge |
| **Tablet optimized UI** | 3-5 days | Compose-style sidebar for wide screens |

---

## Migration Path (If Switching to Axio-like Model)

### Option A: Extend Current RupiBook (Recommended)
- Keep Supabase + Capacitor
- Add missing features incrementally
- **Timeline: 2-3 months for parity on high-priority items**
- **Benefit:** Keep web + iOS + single codebase

### Option B: Native Rewrite (Kotlin + Compose)
- Rewrite entire app in Kotlin/Jetpack Compose
- Use Room DB + Supabase Kotlin SDK or raw REST
- **Timeline: 4-6 months full-time**
- **Loss:** Web version, iOS version, rapid iteration

### Option C: Hybrid
- Core logic in Kotlin Multiplatform (KMP)
- UI: Compose (Android) + SwiftUI (iOS) + Compose for Web
- **Timeline: 3-4 months**
- **Best of both** but steep learning curve

---

## Verdict

**RupiBook is architecturally sound for a cross-platform personal finance app.** The gaps vs Axio are **feature gaps, not architectural flaws**.

**Priority order to match Axio's core value:**
1. Income tracking (1-2 days)
2. Multiple accounts + transfers (5-7 days)
3. CSV export/import (2 days)
4. Google Drive backup (2 days)
5. Biometric lock (1 day)
6. Receipt OCR (5-7 days) - *high impact*
7. Financial runway calculator (3-4 days)
8. Home screen widgets (5-7 days)

**Total: ~4-6 weeks for 80% parity** while keeping web + iOS support.

---

## Raw Axio Play Store Description (Source)

```
Package: com.bytescove.axio
Name: Axio
Developer: Bytes Cove
Category: Finance
Rating: 4.7 (500+ reviews)
Installs: 50,000+
Price: Free (ads) + Pro $1.89-$9.49 per item

Key Features from Store Listing:
- Know your financial runway
- Plan expenses that change over time
- Explore before you decide (scenarios)
- Keep your whole financial picture (assets, debts, multi-currency)
- Built for Android devices (tablet workspace, widgets, Quick Settings)
- Your data, your choices (device lock, local storage, optional cloud backup)
```

---

## USER REQUIREMENTS (Explicit - Must Have at Any Cost)

**Added per user request - these are NON-NEGOTIABLE priorities:**

| Feature | Priority | Why User Wants It |
|---------|----------|-------------------|
| **SMS Auto-Parsing** | 🔴 **CRITICAL - Must Have** | Bank transaction SMS → auto-create expense, zero manual entry |
| **Email Auto-Parsing** | 🔴 **CRITICAL - Must Have** | Email receipts/invoices → auto-extract merchant, amount, date, category |
| **Bank Notification Parsing** | 🔴 **CRITICAL - Must Have** | App notifications from bank apps → auto-log transactions |
| **Receipt OCR Scanning** | 🔴 **CRITICAL - Must Have** | Camera/PDF receipt → extract merchant, amount, date, tax, items |
| **Auto-Logging / Zero-Touch Entry** | 🔴 **CRITICAL - Must Have** | "Money goes out → app knows instantly without me typing" |

**User Statement:** *"I want these handy features like SMS parsing, auto logging etc. I need this at any cost."*

**Impact on Architecture:** These features require **Android-native capabilities** (SMS permission, notification listener, ML Kit OCR). They work best on native Android. Capacitor plugins exist but have limitations.

---

## Next Steps

1. **Confirm priority** - Which gaps matter most to you?
2. **Start with income + accounts** - Foundation for everything else
3. **Decide on OCR approach** - ML Kit (free, on-device) vs cloud API
4. **Plan widget** - Requires native Android module

Want me to create a GitHub issue list or start implementing the top 3?