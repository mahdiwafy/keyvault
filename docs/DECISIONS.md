# Architecture decision records (append-only)

Format: `D# — title` · status · date · context → decision → consequences. Add new ADRs at the bottom; never edit history (supersede instead).

---

**D1 — Standalone repository, not a GitHub fork** · accepted · 2026-12-31
Upstream fork (`mahdiwafy/keyguard`) was used only to prove CI builds. KeyVault lives in a fresh repo `mahdiwafy/keyvault` with a single initial commit (no upstream history, no fork badge, no PR entanglement). Upstream code enters via the archived `04285ae5` snapshot; future upstream syncs are manual cherry-picks. Consequence: no `git remote upstream` tracking; `docs/REBRAND.md` maps everything so a sync is mechanical.

**D2 — Package/namespace `com.mahdiwafy.keyvault`, version 1.0.0 (code 1)** · accepted · 2026-12-31
Full directory rename (not only `package` lines). applicationId + namespace + Rust crate names + gradle plugin ids all move. Version resets to 1.0.0/code 1 — a new product line; no data-migration burden from old Keyguard installs (`applicationId` differs ⇒ fresh app data anyway). Consequence: old installs don't upgrade in place; logical versionCode stays ≥ Play requirements via `((yy%1000)*500+doy)*10000+1`.

**D3 — Premium unlocked by `withoutPurchase = Premium.PURCHASED`** · accepted · 2026-12-31
`GetPurchasedImpl` treats `withoutPurchase` as the fallback entitlement when no store purchase/licence exists; `isFreeAsBeer` is a *different* concept (it marks OS-bundled free builds and disables Android autofill via `!config.isFreeAsBeer && Android|iOS` gating). Setting `withoutPurchase = Premium.PURCHASED` on Android (`PlatformApplicationModule.kt:265`) and Desktop (`:445`) unlocks every `GetPurchased` consumer (paywall UI, `RelayEligibility.canPairThroughRelay` hosted relay pairing) without touching autofill. Browser extension has no local gate; it displays the host's state. Reverse only the two lines; never flip `isFreeAsBeer`.

**D4 — Brand palette replaces system dynamic colour as default** · accepted · 2026-12-31
`appColorScheme(colors=null, …)` previously fell back to Material You (Android 12+) / platform accent, which would make KeyVault look green on a green wallpaper and lose brand identity. Decision: `BrandColorScheme.kt` defines every M3 role explicitly from seed `#0042E5` with `SchemeVibrant` (MCU 0.2.7); `Theme.kt` fallback, `plain*ColorScheme()` and the android/desktop `appDynamic*ColorScheme()` actuals all return brand schemes. User-selected seed colours (`AppColors`) keep working through `dynamicColorScheme(keyColor…)`. Rationale: deterministic brand blue everywhere; explicit token table avoids baseline-purple leakage.

**D5 — Domain & identity mapping** · accepted · 2026-12-31
`keyguard.dev → keyvault.mahdiwafy.my.id` (subpaths preserved: `/privacy/`, `/purchase/`, `/native-accounts/`, `/docs/…`), relay host becomes `wss://relay.keyvault.mahdiwafy.my.id`, `artemchep.com → mahdiwafy.my.id`, mailboxes → `keyvault@mahdiwafy.my.id`, Firefox extension id `keyvault@mahdiwafy.my.id`, npm/wasm names `keyvault_crypto.*`. These URLs must be live (DNS + server) before shipping relay/licence-dependent flows.

**D6 — Signing: new Android release keystore + MSIX self-signed cert** · accepted · 2026-12-31
Android: `androidApp/keyvault-release.keystore` (PKCS12, RSA-4096, alias `keyvault`, 10 000 d, subject `CN=KeyVault, OU=Personal, O=Wafy, L=Surabaya, ST=Jawa Timur, C=ID`), props file `keyvault-release.properties`; passwords only in `~/projects/keyguard-unlock/signing/` + GitHub secrets `KEYSTORE_B64`/`KEYSTORE_PROPS_B64`. CI gzips+base64s these. Windows: sideload identity `MahdiWafy.KeyVault`/publisher `CN=KeyVault` signed with self-signed PFX (`MSIX_PFX_B64`/`MSIX_PFX_PASSWORD`); public cert tracked at `signing/windows/keyvault-msix.cer` (import to Trusted People). Store identity values (`MSSTORE_*`) kept as secrets so store-channel submission can swap them without code changes.

**D7 — Single CI workflow `release.yml` builds everything and publishes the Release** · accepted · 2026-12-31
Upstream had ~30 workflows; most referenced upstream infra (F-Droid, Crowdin, Play, macOS signing). KeyVault keeps one manually-dispatched pipeline: `android` (none-flavor release APK), `windows` matrix (x64 on `windows-latest`, arm64 on `windows-11-arm`) → MSIX, `extension` (WXT chrome+firefox zips), `publish` (gh release create/upload for tag `v<appVersionName>`). All Gradle jobs run `-Pkeyvault.nativeCargo.cargoOffline=true` with `prefetch_native`; composite actions under `.github/actions/` are retained (already token-rewritten).

**D8 — Identity scrub scope** · accepted · 2026-12-31
Everything user-visible, code-level and config-level is renamed. Legally/factually required upstream references stay: `LICENSE` (MIT copyright), `NOTICE` (attribution), `localization_contributors.json` (translator credits), generated `public_suffix_list.txt` comments, `thirdParty/` licence texts, third-party logos. `wiki/`, `listing/` and `localization/*.json` bodies were token-rewritten but their prose may still mention old wording — fix opportunistically (no structural blockers).

**D9 — Screenshots & website imagery get placeholder cards for now** · accepted · 2026-12-31
`/screenshots` (upstream captures) deleted; `server/web/src/assets/screenshots/*.png` overwritten with branded gradient placeholder cards (same dimensions) so the landing site carries no old-brand pixels. Replace with real KeyVault captures on first stable build (ROADMAP item).

**D10 — Documentation hub as the agent contract** · accepted · 2026-12-31
`AGENTS.md` (rules) + `docs/INDEX.md` (identity card, file→concern map, progress log, onboarding) + this ADR file + `docs/REBRAND.md` (mapping) are the canonical handoff set. Every vertical slice must update the progress log and add an ADR when a decision is made. Consequence: agents can work across sessions without rediscovering the repo; stale doc lines are treated as bugs.

**D11 — Zero upstream code dependencies: `bindin` replaced by local `bindBlock`** · accepted · 2026-12-31
KeyVault no longer consumes any artifact published by the upstream author. `com.github.AChep:bindin:1.4.0` (JitPack) was used at only four call sites (`BaseApp.installWorkers`, `installVaultKeepAlive`, `installVaultPersistedSession`, `Main` attachment cleanup) via `LifecycleOwner.bindBlock`. A behavioural clone lives at `common/src/androidMain/kotlin/com/mahdiwafy/keyvault/android/util/BindBlock.kt`: observer on `LifecycleEventObserver`; when `currentState >= minimumLifecycleState` (default STARTED) and previously inactive → cancel old job, `lifecycleScope.launch { block() }`; when below → cancel + null; returns unbind lambda (removeObserver + cancel). Removed: `common/build.gradle.kts` `api(libs.achep.bindin)`, catalog `bindIn`/`achep-bindin`, `settings.gradle` `includeGroup 'com.github.AChep'`, `LicensePolicyPlugin` allowlist entry. Remaining upstream mentions are legal attribution only (LICENSE, NOTICE, README, CHANGELOG, REBRAND docs, translator credits) and the Android SDK class `android.app.KeyguardManager`.
