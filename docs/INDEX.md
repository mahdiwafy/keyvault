# KeyVault docs — master hub

> **For any agent joining mid-flight:** read this file top-to-bottom (5 min), then open only the linked doc for your task. Every concrete value here is greppable in the repo; line numbers are indicative (they drift — use the quoted code).

## 1. Project identity card

| Field | Value | Canonical location |
| --- | --- | --- |
| Product name / short name | `KeyVault` | `strings.xml` (`app_name`), `desktopApp/build.gradle.kts`, `listing/` |
| Version / code | `1.0.0` / `1` (logical code `133650001` for 2026-12-31) | `gradle/libs.versions.toml:16,18`; `generateAppVersions` fan-out: `Cargo.toml` `version = "1.0.0"`, `Cargo.lock` members, `xcode/Version.xcconfig` `MARKETING_VERSION = 1.0.0` |
| Kotlin package | `com.mahdiwafy.keyvault` | all `*/src/*/kotlin/com/mahdiwafy/keyvault/`; namespace in `androidApp/build.gradle.kts`; convention plugins in `buildPlugins/.../keyvault/` |
| Android applicationId | `com.mahdiwafy.keyvault` (+`.debug` suffix) | `buildPlugins/.../AndroidApplicationDefaults.kt` |
| Android signing | `androidApp/keyvault-release.keystore` (PKCS12, RSA-4096, alias `keyvault`, 10,000 d), `androidApp/keyvault-release.properties` | `AndroidApplicationDefaults.kt` `loadKeyguardSigning(project, "keyvault-release")` |
| Windows MSIX sideload | identity `MahdiWafy.KeyVault`, publisher `CN=KeyVault` | `desktopApp/build.gradle.kts` msix block defaults; cert `signing/windows/keyvault-msix.cer` (PFX in secrets) |
| Windows MSIX store | `MSSTORE_IDENTITY_NAME` / `MSSTORE_PUBLISHER` / `MSSTORE_PUBLISHER_DISPLAY_NAME` → `msix_store_*` gradle props | `.github/workflows/release.yml` job `windows` |
| Domain | `keyvault.mahdiwafy.my.id` — paths `/privacy/`, `/purchase/`, `/native-accounts/`, `/docs/…`; relay `wss://relay.keyvault.mahdiwafy.my.id` | `common/.../Urls.kt`, `common/.../provider/keyvault/transport/KeyVaultRelayDefaults.kt` |
| Author site / email | `mahdiwafy.my.id` / `keyvault@mahdiwafy.my.id` | `AboutTeamCatalog.kt`, `SECURITY.md`, `browserExtension/wxt.config.ts` |
| Firefox add-on id | `keyvault@mahdiwafy.my.id` | `browserExtension/wxt.config.ts:14` |
| Extension artifact name | `keyvault-{{version}}-{{browser}}.zip` | `browserExtension/wxt.config.ts:119` |
| Brand colour seed | `#0042E5`, `SchemeVibrant` (MCU 0.2.7), full explicit light+dark token tables | `common/src/commonMain/kotlin/com/mahdiwafy/keyvault/ui/theme/BrandColorScheme.kt`; generator `scripts/keyvault/theme-scheme.mjs` |
| Icons | logo master → `scripts/keyvault/gen_icons.py` regenerates Android mipmaps, Compose resources, desktop `.png/.ico/.icns`, MSIX assets, iOS AppIcon set, web favicons, extension icons, promo art | `scripts/keyvault/gen_icons.py` |
| Author identity | Wafy 🇮🇩, GitHub/Mastodon/Instagram `mahdiwafy` | `common/.../feature/team/AboutTeamCatalog.kt` |
| Repo | `https://github.com/mahdiwafy/keyvault` (standalone, not a fork of mahdiwafy/keyguard) | git remote `origin` |

## 2. Doc map

| Doc | Read it when… |
| --- | --- |
| [`ARCHITECTURE.md`](ARCHITECTURE.md) | you need module boundaries, DI graph, vault-provider interfaces, native bridge layout, exact classes and files per layer |
| [`BUILDING.md`](BUILDING.md) | you install toolchains, run Gradle/pnpm locally, or touch CI (`release.yml`), signing, secrets, artifact names |
| [`DESIGN.md`](DESIGN.md) | you touch colours/theme, icons, typography, MSIX/Android visual assets, or add screens |
| [`REBRAND.md`](REBRAND.md) | you need the upstream→KeyVault mapping, the transform scripts, or the list of deliberately kept upstream references |
| [`DECISIONS.md`](DECISIONS.md) | before reversing anything "odd" (premium unlock, package rename, version reset, theme replacement, single workflow) |
| [`ROADMAP.md`](ROADMAP.md) | choosing the next vertical slice; known gaps and ideas with concrete entry points |
| [`features/`](features/) | per-feature deep dives (created as features are built; index below) |

### Feature docs index
_(empty — add `docs/features/<slug>.md` and link it here when you ship a vertical slice)_

## 3. Architecture in one screen

- **Entry points** — Android `androidApp/src/main/java/com/mahdiwafy/keyvault/Main.kt` (`FlavorConfig.isFreeAsBeer` only for `none`/`playStore` mapping at `:134`); Desktop `desktopApp` → `com.mahdiwafy.keyvault.Main`; Extension `browserExtension/entrypoints/*`; server `server/{web,relay,bw}`.
- **DI** — Koin. Common modules under `common/src/commonMain/kotlin/com/mahdiwafy/keyvault/core/session/` (`*Module.kt`), platform actuals `PlatformApplicationModule.kt` in `androidMain:265` / `desktopMain:445` provide `GetPurchasedImpl(withoutPurchase = Premium.PURCHASED)`.
- **Entitlement** — `GetPurchased` (`common/.../common/usecase/GetPurchased.kt`) → `Flow<Premium>`; `GetPurchasedImpl` (`.../usecase/impl/GetPurchasedImpl.kt:48-51`: `unpaid = if (config.isFreeAsBeer) INCLUDED else withoutPurchase`) combines store + license + cache. `RelayEligibility.canPairThroughRelay` requires `Premium.PURCHASED || self-hosted`. Browser extension has **zero** local premium checks (167 files scanned); it shows whatever the paired desktop reports over `browserShared` Noise channel.
- **Vault providers** — `common/src/commonMain/kotlin/com/mahdiwafy/keyvault/provider/{bitwarden,keepass,…}`; server-side Bitwarden Sends premium (`SendPremiumEligibility.kt`) is the account's own flag, unrelated to the app gate.
- **Native** — `util/` Rust crates compiled per-ABI by `:util:*:cargoBuildNative*` tasks (NDK 27.0.12077973, targets aarch64/armv7/i686/x86_64-linux-android; Windows x86_64/aarch64-pc-windows-msvc). `nativeCargo.cargoOffline=true` enables offline vendored builds; prefetch actions fetch crates.
- **Extension protocol** — `browserShared/` Noise client, WASM crypto (`keyvault_crypto.wasm` via `keyvault-crypto-wasm` package resolved in `wxt.config.ts:48`).
- **Theme** — `MaterialExpressiveTheme`; `appColorScheme()` (`ui/theme/Theme.kt:442`) falls back to `brandDarkColorScheme()` / `brandLightColorScheme()` (`:454/:456`); `plainDark/LightColorScheme()` delegate to brand (`:468/:470`); Android `appDynamic*ColorScheme()` returns brand scheme (system dynamic colour intentionally disabled — ADR D4); desktop actuals same in `common/src/desktopMain/.../ui/theme/Theme.kt`.

## 4. Golden file→concern map (fast lookup)

| Concern | File |
| --- | --- |
| Premium entitlement impl | `common/src/commonMain/kotlin/com/mahdiwafy/keyvault/common/usecase/impl/GetPurchasedImpl.kt` |
| Android/Desktop unlock injection | `common/src/{androidMain,desktopMain}/kotlin/com/mahdiwafy/keyvault/core/session/PlatformApplicationModule.kt` (`:265`, `:445`) |
| Relay pairing gate | `common/.../provider/keyvault/RelayEligibility.kt` (`canPairThroughRelay`) |
| Licence UI rows | `common/.../feature/home/settings/component/SettingLicensePurchase.kt`, `SettingSubscriptions.kt` |
| Theme wiring | `common/src/commonMain/.../ui/theme/Theme.kt`, `Expressive.kt`, `BrandColorScheme.kt` |
| App URLs / domains | `common/.../Urls.kt`, `.../provider/keyvault/transport/KeyVaultRelayDefaults.kt` |
| App version | `gradle/libs.versions.toml:16,18` + `build.gradle.kts` task `generateAppVersions` |
| Android app defaults / signing | `buildPlugins/src/main/kotlin/com/mahdiwafy/keyvault/buildplugins/android/AndroidApplicationDefaults.kt`, `.../kotlin/KotlinMultiplatformLibraryConventionPlugin.kt` |
| MSIX packaging + assets | `desktopApp/build.gradle.kts` (msix block ~L790-880), `desktopApp/msix/Assets/` |
| Extension manifest / id / zips | `browserExtension/wxt.config.ts` |
| CI | `.github/workflows/release.yml` (only workflow); composite actions in `.github/actions/` |
| Brand tooling | `scripts/keyvault/theme-scheme.mjs`, `scripts/keyvault/gen_icons.py` |

## 5. Progress log (append-only, newest first)

- **2026-12-31** — Removed last upstream-code dependency: vendored local `bindBlock` (`common/src/androidMain/.../android/util/BindBlock.kt`, D11); dropped `com.github.AChep:bindin` from catalog, common deps, JitPack group filter, license allowlist. Tree now builds with zero AChep artifacts (Maven Central + Google + JitPack Kyant0/open-keychain only).

- **2026-12-31** — CI run 4 (52887251196): Android compile reached `:feature:autofill-keyboard-android` and failed on Android SDK class renamed by the rewrite (`android.app.KeyVaultManager`) -> restored `android.app.KeyguardManager` + `isKeyguardLocked` in `AutofillKeyboardWindow.kt`. Framework symbols are never renamed; add them to the REBRAND §4 allowlist when found.

- **2026-12-31** — CI run 2 (52882905804): extension OK; Android failed on `Unresolved reference bindin` -> restored imports to `com.artemchep.bindin.bindBlock`; Windows arm64 failed in `signReleaseMsix` because `msix_sideload_pfx_path` backslashes were unescaped by gradle.properties -> workflow now writes forward-slash path.

- **2026-12-31** — CI run 1 (52881097707): extension zips built OK; Android failed resolving rewritten JitPack coordinate → restored `com.github.AChep:bindin` in `gradle/libs.versions.toml` + `settings.gradle` (commit `4e4e9fd4`).

- **2026-12-31** — Rebrand complete: package `com.mahdiwafy.keyvault`, version reset 1.0.0, domains/emails/ids mapped, team catalog, keystore + MSIX cert generated, version fan-out files patched (Cargo.toml/lock, xcode config), Material 3 brand scheme (`SchemeVibrant`, `#0042E5`) wired across common/android/desktop theme entry points, icon raster pass over Android/desktop/iOS/MSIX/web/extension/promo art, old screenshots replaced with branded placeholders, docs hub written, single `release.yml` workflow authored (signed none-release APK + MSIX x64/arm64 + extension zips → GitHub Release v1.0.0).
- **2026-12-31** — Premium unlock (earlier, pre-rebrand): `withoutPurchase = Premium.PURCHASED` on Android + Desktop; verified via CI build on fork `mahdiwafy/keyguard`.
- **2026-12-30** — Baseline: upstream Keyguard `04285ae5` cloned; CI build pipeline (APK/MSIX/extension) proven on GitHub Actions.

## 6. Onboarding checklist for a new agent

1. `git -C ~/apps/keyvault log --oneline -5` and read §1+§5 above.
2. Open `docs/DECISIONS.md` — skim D1–D10 titles.
3. Before editing: locate the file in §4; after editing: run the proof command (`docs/BUILDING.md` §Verification), append one line to §5, and add an ADR only if a decision was made.
4. Never introduce `keyguard`-named identifiers, resources, properties or URLs (see `docs/REBRAND.md` §Mapping).
