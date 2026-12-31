# Changelog

## 1.0.0 — 2026-12-31

Initial KeyVault release, forked from the Keyguard 4.0.0 codebase (upstream commit 04285ae5).

### Identity
- Rebranded to **KeyVault** — package `com.mahdiwafy.keyvault`, version 1.0.0 (versionCode 1).
- New logo, Material 3 Expressive brand theme (seed `#0042E5`, `SchemeVibrant`), regenerated Android / Windows / iOS / website / extension icon sets.
- Domains moved to `keyvault.mahdiwafy.my.id`; browser extension IDs `keyvault@mahdiwafy.my.id` (Firefox) and `com.mahdiwafy.keyvault` (Chromium); author links `mahdiwafy`.
- New Android release keystore (`androidApp/keyvault-release.keystore`) and Windows MSIX self-signed certificate (`signing/windows/keyvault-msix.cer`).

### Premium unlock
- Android + Desktop: `GetPurchasedImpl` now reports `Premium.PURCHASED` unconditionally (`withoutPurchase`), unlocking all premium UI gates and hosted relay pairing without breaking autofill (`isFreeAsBeer` untouched).
- Browser extension has no local paywall; it inherits the host state.

### CI
- Single `Release` workflow building signed Android APK (none flavor), Windows MSIX x64 + arm64, and Chrome/Firefox extension zips, then publishing them to a GitHub Release.
