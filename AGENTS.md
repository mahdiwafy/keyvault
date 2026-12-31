# AGENTS.md — repository contract

This file is the entry point for every agent working in this repository. Read it first, then
[`docs/INDEX.md`](docs/INDEX.md) (identity card, doc map, file→concern map, progress log).

## Project facts

| Field | Value | Canonical source |
| --- | --- | --- |
| Product | **KeyVault** | `common/src/commonMain/composeResources/values/strings.xml` (`app_name`) |
| Version / code | `1.0.0` / `1` | `gradle/libs.versions.toml` (`appVersionName`, `appVersionCode`) |
| Package / namespace | `com.mahdiwafy.keyvault` | all `*/src/*/kotlin/com/mahdiwafy/keyvault/`, `androidApp/build.gradle.kts` |
| Module | `keyvault-*` (Gradle, Cargo, JNI, wasm `keyvault_crypto.*`) | `settings.gradle`, `Cargo.toml`, `browserExtension/wxt.config.ts` |
| Android signing | `androidApp/keyvault-release.keystore` + `.properties` | CI secrets `KEYSTORE_B64`, `KEYSTORE_PROPS_B64` |
| Windows MSIX | sideload `MahdiWafy.KeyVault` / `CN=KeyVault`, x64 target | `desktopApp/build.gradle.kts` msix block; `.github/workflows/release.yml` |
| Brand colour | seed `#0042E5`, Material 3 `SchemeVibrant`, explicit light + dark tokens | `common/src/commonMain/kotlin/com/mahdiwafy/keyvault/ui/theme/BrandColorScheme.kt` |
| Domain / relay | `keyvault.mahdiwafy.my.id`, `wss://relay.keyvault.mahdiwafy.my.id` | `common/src/commonMain/kotlin/com/mahdiwafy/keyvault/Urls.kt` (relay `KeyVaultRelayDefaults.kt`) |
| Contact / author | `keyvault@mahdiwafy.my.id`, GitHub `mahdiwafy` | `SECURITY.md`, `AboutTeamCatalog.kt` |

## Invariants — do not break

1. **Premium is on by default.** `GetPurchasedImpl` is constructed with
   `withoutPurchase = Premium.PURCHASED` in
   `common/src/{androidMain,desktopMain}/kotlin/com/mahdiwafy/keyvault/core/session/PlatformApplicationModule.kt`.
   The browser extension has no local gate and inherits the paired host's state. See
   `docs/DECISIONS.md` D2.
2. **Never flip `FlavorConfig.isFreeAsBeer` on Android.** It is a different concept (OS-bundled
   builds) and disables Android autofill through `!isFreeAsBeer && Mobile.Android` gating.
3. **Android SDK symbols keep their framework names.** For example `android.app.KeyguardManager`
   and `isKeyguardLocked` in `feature/autofill-keyboard-android/.../AutofillKeyboardWindow.kt`
   come from the Android platform and must be spelled exactly as the SDK defines them.
4. **All identifiers use the `keyvault` / `com.mahdiwafy.keyvault` namespace** — packages, Gradle
   plugin ids, resource prefixes (`ic_keyvault*`), keystore/property names, Cargo crate names,
   JNI symbols, wasm/npm artifacts, URLs and emails. No other product identifiers.
5. **Medical-grade docs hygiene:** every code change that alters behaviour updates
   `docs/INDEX.md` §Progress log; every decision adds an ADR to `docs/DECISIONS.md`; every
   user-visible feature updates `docs/FEATURES.md`; every release updates `CHANGELOG.md`.

## Documentation hub

| Read | For |
| --- | --- |
| [`docs/INDEX.md`](docs/INDEX.md) | identity card, doc map, file→concern map, progress log, onboarding |
| [`docs/ARCHITECTURE.md`](docs/ARCHITECTURE.md) | modules, Koin DI, entitlement flow, providers, native bridge, extension, server |
| [`docs/BUILDING.md`](docs/BUILDING.md) | toolchains, local Gradle/pnpm commands, signing, CI, secrets, artifacts |
| [`docs/DESIGN.md`](docs/DESIGN.md) | logo/icon pipeline, full brand token table, theme wiring, OS surfaces |
| [`docs/DECISIONS.md`](docs/DECISIONS.md) | accepted ADRs (reverse only with a new ADR) |
| [`docs/FEATURES.md`](docs/FEATURES.md) | complete feature inventory per platform |
| [`docs/ROADMAP.md`](docs/ROADMAP.md) | open work with concrete entry points |
| [`README.md`](README.md) · [`CHANGELOG.md`](CHANGELOG.md) | public overview · release history |

## Build & verify commands

```sh
# Android release APK (JDK 21, Android SDK 37, NDK 27.0.12077973, 4 Rust Android targets)
./gradlew :androidApp:assembleNoneRelease

# Windows MSIX x64 (on Windows)
./gradlew :desktopApp:packageReleaseMsix -Pkeyvault.nativeCargo.cargoOffline=true

# Browser extension zips
cd browserExtension && pnpm i && pnpm zip && pnpm zip:firefox

# Focused entitlement tests
./gradlew :common:jvmTest --tests "*GetPurchasedImplTest*" --tests "*RelayEligibilityTest*"
```

CI is a single manually-dispatched workflow: `.github/workflows/release.yml`
(jobs `android`, `windows` x64, `extension`, `publish`). Exact tool versions, secrets and
artifact names are in [`docs/BUILDING.md`](docs/BUILDING.md).

## Repository layout

- `common/` — Kotlin Multiplatform core: UI, theme, domain use cases, providers, DI, compose resources.
- `androidApp/`, `wearApp/`, `androidSshAgent/`, `androidGpgAgent/`, `androidLibAutofill/` — Android platform modules and flavors (`none`, `playStore`, debug variants).
- `desktopApp/`, `desktopLib*`, `desktopBrowserHost/`, `desktopCli*`, `desktopSshAgent/`, `desktopGpgAgent/` — JVM desktop app, MSIX packaging, native-messaging host, CLI and agents.
- `appleApp/`, `appleUi/`, `appleAutofill/`, `xcode/` — Apple platforms.
- `browserExtension/` (WXT, MV3) + `browserShared/` (Noise pairing, WASM bridge).
- `feature/*` — decomposed feature modules; `util/*` — Kotlin utilities and Rust crates (`Cargo.toml` workspace).
- `server/{relay,web,bw}` — WebSocket relay, landing/docs site, Bitwarden-protocol backend.
- `buildPlugins/` — Gradle convention plugins; `scripts/keyvault/` — brand/icon/theme generators.
- `docs/` — the documentation hub described above; `localization/`, `wiki/`, `listing/` — store/localization text.

## Conventions

- Keep changes minimal and verified with real command output; no speculative "should work" claims.
- Kotlin: 4-space indent, trailing commas, Koin constructor injection, `Flow` producers/`StateProducer` state holders, expect/actual only at platform edges.
- Rust: workspace crates under `util/*/rust` and `commonAgent/*`; expose C ABI/JNI through `util/ffi`; keep `Cargo.lock` committed.
- Version bumps: edit `gradle/libs.versions.toml` then run `./gradlew generateAppVersions` (fan-out to `Cargo.toml`, `Cargo.lock`, `xcode/Version.xcconfig`, extension manifest inputs).
