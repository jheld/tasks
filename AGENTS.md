# AGENTS.md - Fake Billing & Pro Features Branch

## Bash Command Convention

**All bash commands must use project-relative paths.** The current working directory (`cwd`/`pwd`) is implicitly the project root. Do not use absolute paths or `cd` commands — paths in commands are relative to the project root.

Examples:
```bash
# Correct
./gradlew :app:compileGenericDebugKotlin
git status
cat app/src/main/java/org/tasks/billing/Inventory.kt

# Incorrect
cd /path/to/project && ./gradlew :app:compileGenericDebugKotlin
/path/to/project/gradlew :app:compileGenericDebugKotlin
```

---

## Overview

This branch (`fakePurchaseSupporterHasPro`) implements a complete fake billing system for development/testing that makes all Pro features available without requiring actual purchases. The branch rebases onto `main` and replaces real billing implementations with fake ones across all platforms (Android, Desktop, iOS).

## Key Changes

### 1. Fake Billing Infrastructure (KMP Common)

**New Files Created:**
- `kmp/src/commonMain/kotlin/org/tasks/billing/FakeSubscriptionProvider.kt` - Returns mock subscription data
- `kmp/src/commonMain/kotlin/org/tasks/billing/FakePurchaseEntitlement.kt` - Fake entitlement storage/checking
- `kmp/src/commonMain/kotlin/org/tasks/billing/FakeStripePurchases.kt` - Implements `StripeCheckouts` & `PurchaseClaim` with fake data
- `kmp/src/commonMain/kotlin/org/tasks/billing/FakeGitHubSponsorVerifier.kt` - Always returns successful verification
- `kmp/src/androidMain/kotlin/org/tasks/billing/FakePlayPurchases.kt` - Android-specific fake Play Store purchases

**Modified Files:**
- `kmp/src/commonMain/kotlin/org/tasks/billing/SubscriptionProvider.kt` - Added `googleTasksRequiresPro` property (replaced `googleAndMicrosoftRequirePro`)
- `kmp/src/commonMain/kotlin/org/tasks/billing/PurchaseEntitlement.kt` - Updated for fake implementation
- `kmp/src/commonMain/kotlin/org/tasks/billing/GitHubSponsorVerifier.kt` - Updated interface
- `kmp/src/commonMain/kotlin/org/tasks/auth/TasksServerEnvironment.kt` - Updated for fake billing

### 2. Android (Hilt/Dagger)

**`app/src/main/java/org/tasks/injection/ApplicationModule.kt`:**
- Added `FakePlayPurchases` import
- Changed `providePlayPurchases()` to return `FakePlayPurchases()` instead of real `PlayPurchases`

**`app/src/main/java/org/tasks/injection/StripeModule.kt`:**
- Added imports for all fake billing classes
- `providesPurchaseEntitlement()` → returns `FakePurchaseEntitlement`
- `provideSubscriptionProvider()` → returns `FakeSubscriptionProvider()`
- `providesStripePurchases()` → returns `FakeStripePurchases()`
- `providesGitHubSponsorVerifier()` → returns `FakeGitHubSponsorVerifier`
- Updated dependent providers to use fake implementations

**`app/src/main/java/org/tasks/billing/Inventory.kt`:**
- **Critical**: `hasPro` now always returns `true` (was conditional on subscription/debug flags)

### 3. Android Compose (Koin)

**`composeApp/src/androidMain/kotlin/org/tasks/di/AndroidModule.kt`:**
- Added fake billing imports
- `PurchaseEntitlement` → `FakePurchaseEntitlement`
- `SubscriptionProvider` → `FakeSubscriptionProvider()`
- `GitHubSponsorVerifier` → `FakeGitHubSponsorVerifier`
- `GitHubSponsorClient` → `LoopbackGitHubSponsorClient` (was `GitHubSponsorOAuthClient`)

### 4. Desktop (Koin)

**`composeApp/src/desktopMain/kotlin/org/tasks/di/DesktopModule.kt`:**
- Added fake billing imports
- `PurchaseEntitlement` → `FakePurchaseEntitlement`
- `SubscriptionProvider` → `FakeSubscriptionProvider()`
- `GitHubSponsorVerifier` → `FakeGitHubSponsorVerifier`
- `GitHubSponsorClient` → `GitHubSponsorOAuthClient` with `LoopbackRedirect()` (no path parameter)
- PlatformConfiguration: uses `googleTasksRequiresPro = true` (no `thirdPartySyncRequiresPro` field exists)
- Added missing directory resolution variables: `directoryLock`, `overrideResolved`, `cachedOverrideDir`, `cachedDataDir`, `cachedCookieDir`, `cachedLogDir`
- Fixed `resolveOverrideDir()` to use safe calls: `path?.let { File(it) }?.also { ... }`
- `CommonUpgrades.all()` requires `KeyStoreEncryption` parameter

### 5. iOS (Koin)

**`composeApp/src/iosMain/kotlin/org/tasks/di/IosModule.kt`:**
- Added fake billing imports
- `PurchaseEntitlement` → `FakePurchaseEntitlement`
- `SubscriptionProvider` → `FakeSubscriptionProvider()`
- Removed real `TasksOAuthSignIn`, `KtorGoogleTasksApiFactory`, `GoogleTasksAccountSynchronizer` setup
- Simplified to use `TasksOAuthClient()`, `IosOAuthFlow`, `IosSignInHandler`
- No merge conflicts in IosModule.kt

## Behavior Changes

| Feature | Before | After |
|---------|--------|-------|
| `hasPro` | Required subscription or debug flag | **Always `true`** |
| Stripe checkout | Real API calls | Fake prices, instant "success" |
| GitHub Sponsors | Real OAuth + verification | Always returns `VerifyResult.Success` |
| Google Play | Real billing client | `FakePlayPurchases` (always has pro) |
| Subscription tier | Checked against server | Mock `monthly_01` active subscription |
| Google Tasks sync | Required Pro | Uses `googleTasksRequiresPro = true` flag |

## Build Verification

All compilation targets pass:
```bash
./gradlew :composeApp:compileKotlinDesktop    # ✓ Desktop/JVM
./gradlew :app:compileGenericDebugKotlin      # ✓ Android
./gradlew :kmp:compileKotlinJvm               # ✓ KMP JVM
```

Note: iOS compilation requires native libical which may fail in CI environments without the native toolchain.

## Usage

This branch is intended for:
- Development/testing without real payment setup
- CI environments without billing credentials
- Feature development requiring Pro features unlocked
- Demo/staging builds where all features should be available

## Notes

- The fake implementations return realistic mock data (monthly/annual prices, active subscription status)
- All entitlement checks pass (`hasPro`, `hasSubscription`, `hasTasksSubscription` all return true)
- No network calls are made for billing verification
- The `FakeStripePurchases` implements both `StripeCheckouts` and `PurchaseClaim` interfaces
- Desktop uses `googleTasksRequiresPro = true` in PlatformConfiguration (no `thirdPartySyncRequiresPro` field)
- During rebase, several issues were fixed in DesktopModule.kt:
  - Missing directory resolution state variables added
  - Safe calls added to `resolveOverrideDir()`
  - `LoopbackRedirect()` used without path (LOOPBACK_PATH is private)
  - `CommonUpgrades.all()` passed `KeyStoreEncryption`
- ApplicationModule.kt required `OAuthSignInHandler` import for `OAuthSignInHandler` class