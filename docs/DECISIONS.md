# Architecture decision records

Append-only. New decisions get the next number; to change a decision, add a new ADR that
supersedes the old one instead of editing history.

**D1 — Product identity & module namespace** · accepted · 2026-12-31
Single monorepo `mahdiwafy/keyvault`; everything user-visible and code-level uses the `keyvault`
namespace: package/namespace/applicationId `com.mahdiwafy.keyvault` (debug builds add `.debug`),
Gradle plugin ids `com.mahdiwafy.keyvault.buildplugins.*`, Cargo crates `keyvault-*` with JNI
symbols matching `com.mahdiwafy.keyvault.*`, resource prefixes `ic_keyvault*`, signing name
`keyvault-release`, gradle property prefix `keyvault.*` (e.g.
`-Pkeyvault.nativeCargo.cargoOffline=true`), wasm/npm artifacts `keyvault_crypto.*` /
`keyvault-crypto-wasm`, extension zips `keyvault-<version>-<browser>.zip`. Version line starts at
`1.0.0` / code `1`.

**D2 — Premium enabled by default** · accepted · 2026-12-31
`GetPurchasedImpl` is constructed with `withoutPurchase = Premium.PURCHASED` on Android
(`common/src/androidMain/.../core/session/PlatformApplicationModule.kt`) and Desktop
(`common/src/desktopMain/.../core/session/PlatformApplicationModule.kt`), so
`GetPurchased` reports `Premium.PURCHASED` whenever no store purchase or licence key overrides
it. This unlocks every `GetPurchased` consumer (paywall surfaces, `RelayEligibility.canPairThroughRelay`
hosted-relay pairing). `FlavorConfig.isFreeAsBeer` is a separate concept (OS-bundled free builds)
and must stay `false` on Android because autofill is gated on `!isFreeAsBeer && Mobile.Android`.
Browser extension has no local entitlement check and renders the host's state.

**D3 — Explicit brand colour scheme as the default** · accepted · 2026-12-31
`appColorScheme(colors = null, …)` would otherwise fall back to Material You / platform accent,
making the brand colour depend on wallpaper. Decision: `BrandColorScheme.kt` spells out every
Material 3 role explicitly from seed `#0042E5` using `SchemeVibrant` (MCU 0.2.7); `Theme.kt`
default/plain schemes and the Android/desktop `appDynamic*ColorScheme()` actuals return brand
tokens. User-selected seed colours (`AppColors`) keep working through
`dynamicColorScheme(keyColor…)`. Full token table in `docs/DESIGN.md`.

**D4 — Domains, mailbox and extension identifiers** · accepted · 2026-12-31
Site `keyvault.mahdiwafy.my.id` with paths `/privacy/`, `/purchase/`, `/native-accounts/`,
`/docs/…`; relay `wss://relay.keyvault.mahdiwafy.my.id`; contact/security mailbox
`keyvault@mahdiwafy.my.id`; Firefox add-on id `keyvault@mahdiwafy.my.id`; Chromium extension
package `com.mahdiwafy.keyvault`; author site `mahdiwafy.my.id`. Update feed:
`https://api.github.com/repos/mahdiwafy/keyvault/releases?per_page=30`. These endpoints must be
served with valid TLS before release.

**D5 — Signing and packaging identities** · accepted · 2026-12-31
Android release keystore `androidApp/keyvault-release.keystore` (PKCS12, RSA-4096, alias
`keyvault`, 10 000 days, subject `CN=KeyVault, OU=Personal, O=Wafy, L=Surabaya, ST=Jawa Timur,
C=ID`) + `androidApp/keyvault-release.properties`; CI secrets `KEYSTORE_B64` and
`KEYSTORE_PROPS_B64` are gzip+base64 of those files. Windows MSIX sideload identity
`MahdiWafy.KeyVault`, publisher `CN=KeyVault`, signed with self-signed PFX (`MSIX_PFX_B64`,
`MSIX_PFX_PASSWORD`); public cert checked in at `signing/windows/keyvault-msix.cer` (import into
Trusted People for sideload). Store identity values (`MSSTORE_IDENTITY_NAME`,
`MSSTORE_PUBLISHER`, `MSSTORE_PUBLISHER_DISPLAY_NAME`) are CI secrets so a store submission can
use different values without code edits.

**D6 — Single release workflow** · accepted · 2026-12-31
`.github/workflows/release.yml` is the only workflow; triggered by manual `workflow_dispatch`
(input `publish`, default true). Jobs: `android` (ubuntu-latest → `setup_gradle` →
`setup_android_ndk` → `setup_rust` → `prefetch_native` → decode signing → `build_android_licenses`
→ `:androidApp:assembleNoneRelease -Pkeyvault.nativeCargo.cargoOffline=true` → native bundle
verification → upload `android-apk`), `windows` (single `windows-latest` x64 runner, JDK 11 + 21,
rust `x86_64-pc-windows-msvc`, MSIX store+sideload props with forward-slash PFX path →
`:desktopApp:packageReleaseMsix -Pkeyvault.nativeCargo.cargoOffline=true` →
`verify_windows_msix.ps1 -Architecture x86_64` → upload `windows-msix-x64`), `extension`
(`pnpm zip` + `pnpm zip:firefox` → upload `browser-extension` including hidden files), `publish`
(needs all, downloads artifacts, creates/updates GitHub Release tag `v1.0.0` via
`gh release create/upload --clobber`).

**D7 — Windows packaging targets x64** · accepted · 2026-12-31
The Windows release pipeline builds and verifies **x64 only** (`windows-latest`); no arm64
matrix entry, to keep pipeline time and signing surface small. `desktopApp` still supports
building other architectures locally through `msixArchitecture` Gradle property.

**D8 — Versioning and generated fan-out** · accepted · 2026-12-31
Single source of truth is `gradle/libs.versions.toml` (`appVersionName`, `appVersionCode`).
`./gradlew generateAppVersions` writes the version to root `Cargo.toml`, workspace members in
`Cargo.lock`, `xcode/Version.xcconfig` (`MARKETING_VERSION`), the premium-version pin and
browser-extension inputs; commit all fan-out files together. Build versionCode is computed as
`((yy % 1000) * 500 + dayOfYear) * 10000 + appVersionCode`, giving `133650001` for 1.0.0 on
2026-12-31.

**D9 — Identity scrub and legitimate exceptions** · accepted · 2026-12-31
Product name, package, module, URL, mailbox, extension id and author metadata all use KeyVault /
`mahdiwafy` values. Deliberate exceptions that keep their own spelling:
- Android framework SDK symbols `android.app.KeyguardManager` and `isKeyguardLocked`
  (`feature/autofill-keyboard-android/.../AutofillKeyboardWindow.kt`, generated baseline profiles).
- Third-party brand names and marks: Bitwarden, KeePass, Vaultwarden, browser/OS logos, email
  relay providers, `rebrandly.com` in `tfa.json`, public suffix data, wordlists.
- Third-party licence texts (`thirdParty/`, `browserExtension/licenses/`, `browserShared/licenses/`,
  `common/.../files/licenses.json`) and `localization_contributors.json` (empty list reserved for
  future KeyVault translator credits).
- MIT copyright holder line in `LICENSE` (required legal notice).

**D10 — Documentation hub as the working contract** · accepted · 2026-12-31
Canonical handoff set: `AGENTS.md` (contract + invariants), `docs/INDEX.md` (identity card,
file→concern map, progress log, onboarding), `docs/ARCHITECTURE.md`, `docs/BUILDING.md`,
`docs/DESIGN.md`, `docs/FEATURES.md`, `docs/DECISIONS.md`, `docs/ROADMAP.md`, plus root
`README.md` and `CHANGELOG.md`. Every behavioural change appends one line to the INDEX progress
log; decisions add an ADR here; user-visible features update `FEATURES.md` and `CHANGELOG.md`.

**D11 — In-repo lifecycle-bound coroutine helper** · accepted · 2026-12-31
`LifecycleOwner.bindBlock(minimumLifecycleState = STARTED, block)` is implemented locally in
`common/src/androidMain/kotlin/com/mahdiwafy/keyvault/android/util/BindBlock.kt` rather than
pulling a third-party binding library. Behaviour: `LifecycleEventObserver` on the owner; when
`lifecycle.currentState >= minimumLifecycleState` and the owner was previously inactive, cancel
the previous job and `lifecycleScope.launch { block() }`; when below the threshold cancel and
clear the job; returns an unbind lambda that removes the observer and cancels the job. Used by
`BaseApp.installWorkers`, `installVaultKeepAlive`, `installVaultPersistedSession` and the
attachment clean-up block in `Main.kt`.

**D12 — Placeholder screenshot assets** · accepted · 2026-12-31
`server/web/src/assets/screenshots/*.png` hold branded gradient placeholder cards (correct
dimensions) until real KeyVault UI captures are taken; replace via ROADMAP item 6 and keep the
same filenames.
