# KeyVault docs — master hub

> For any agent joining mid-flight: read this file top-to-bottom, then open only the linked doc
> for your task. Values here are greppable in the repo; line numbers are indicative.

## 1. Project identity card

| Field | Value | Canonical location |
| --- | --- | --- |
| Product name | `KeyVault` | composeResources `strings.xml` (`app_name`), `desktopApp/build.gradle.kts`, `listing/` |
| Version / code | `1.0.0` / `1` (logical code `133650001` for 2026-12-31) | `gradle/libs.versions.toml`; fan-out via `./gradlew generateAppVersions` → `Cargo.toml`, `Cargo.lock`, `xcode/Version.xcconfig` |
| Kotlin package | `com.mahdiwafy.keyvault` | all `*/src/*/kotlin/com/mahdiwafy/keyvault/`; namespace `androidApp/build.gradle.kts`; convention plugins `buildPlugins/.../keyvault/` |
| Android applicationId | `com.mahdiwafy.keyvault` (+`.debug` suffix) | `buildPlugins/.../AndroidApplicationDefaults.kt` |
| Android signing | `androidApp/keyvault-release.keystore` (PKCS12, RSA-4096, alias `keyvault`, 10 000 d) + `androidApp/keyvault-release.properties` | `AndroidApplicationDefaults.kt`; CI secrets `KEYSTORE_B64`, `KEYSTORE_PROPS_B64` |
| Windows MSIX (x64) | sideload identity `MahdiWafy.KeyVault`, publisher `CN=KeyVault`; store identity from `MSSTORE_*` secrets | `desktopApp/build.gradle.kts` msix block; cert `signing/windows/keyvault-msix.cer` |
| Domain / relay | `keyvault.mahdiwafy.my.id` (`/privacy/`, `/purchase/`, `/native-accounts/`, `/docs/…`); relay `wss://relay.keyvault.mahdiwafy.my.id` | `common/.../Urls.kt`, `common/.../provider/keyvault/transport/KeyVaultRelayDefaults.kt` |
| Author site / email | `mahdiwafy.my.id` / `keyvault@mahdiwafy.my.id` | `AboutTeamCatalog.kt`, `SECURITY.md`, `browserExtension/wxt.config.ts` |
| Entitlement | none — every feature unconditional; no purchase/paywall code (D2, D13) | — |
| Firefox add-on id | `keyvault@mahdiwafy.my.id` | `browserExtension/wxt.config.ts` |
| Extension artifact | `keyvault-{{version}}-{{browser}}.zip` | `browserExtension/wxt.config.ts` |
| Brand colour | seed `#0042E5`, `SchemeVibrant` (MCU 0.2.7), explicit light + dark tokens | `common/.../ui/theme/BrandColorScheme.kt`; generator `scripts/keyvault/theme-scheme.mjs` |
| Icons | logo master → `scripts/keyvault/gen_icons.py` regenerates Android mipmaps, Compose resources, desktop `.png/.ico/.icns`, MSIX assets, Apple AppIcon set, web favicons, extension icons, promo art | `scripts/keyvault/gen_icons.py` |
| Author | Wafy 🇮🇩; GitHub/Mastodon/Instagram `mahdiwafy` | `feature/team/AboutTeamCatalog.kt` |
| Repository | `https://github.com/mahdiwafy/keyvault` | `origin` |

## 2. Doc map

| Doc | Read it when… |
| --- | --- |
| [`ARCHITECTURE.md`](ARCHITECTURE.md) | module boundaries, DI graph, provider interfaces, native bridge, exact files per layer |
| [`BUILDING.md`](BUILDING.md) | toolchains, Gradle/pnpm commands, CI (`release.yml`), signing, secrets, artifact names |
| [`DESIGN.md`](DESIGN.md) | colours/theme, icons, typography, store/OS surfaces, brand token table |
| [`FEATURES.md`](FEATURES.md) | complete feature inventory per platform and implementing modules |
| [`DECISIONS.md`](DECISIONS.md) | accepted ADRs — read before reversing anything non-obvious |
| [`ROADMAP.md`](ROADMAP.md) | next vertical slices with concrete entry points |
| [`features/`](features/) | per-feature deep dives (create `docs/features/<slug>.md` and link here) |

### Feature docs index
_(empty — add entries as feature deep-dives are written)_

## 3. Architecture in one screen

- **Entry points** — Android `androidApp/src/main/java/com/mahdiwafy/keyvault/Main.kt`;
  Desktop `desktopApp` → `com.mahdiwafy.keyvault.Main`; Apple `appleApp`; Extension
  `browserExtension/entrypoints/*`; server `server/{relay,web,bw}`.
- **DI** — Koin. Common modules under
  `common/src/commonMain/kotlin/com/mahdiwafy/keyvault/core/session/` (`*Module.kt`); platform
  actuals `PlatformApplicationModule.kt` in `androidMain` and `desktopMain` bind services.
- **No entitlement layer** — no `Premium` type, `GetPurchased` flow, purchase flag, paywall
  screen, store billing or licence-key code exists. `GetCanWriteImpl`/`GetCanAddAccountImpl`
  emit `flowOf(true)`; imports, saves, multi-account, app-link and hosted-relay pairing are
  unconditional (`RelayEligibility.kt` deleted). Browser extension has no gate either. Bitwarden
  server fields named `premium` remain protocol data.
- **Vault providers** — `provider/bitwarden` (Bitwarden/Vaultwarden + KeePass KDBX),
  `provider/keyvault` (native account, relay, P2P), `provider/nativeaccount`.
- **Native** — `util/` Rust crates compiled per ABI via `:util:*:cargoBuildNative*` (NDK
  27.0.12077973; Android targets aarch64/armv7/i686/x86_64-linux-android; Windows
  x86_64-pc-windows-msvc). `-Pkeyvault.nativeCargo.cargoOffline=true` enables offline builds.
- **Extension protocol** — `browserShared/` Noise XX client; WASM crypto `keyvault_crypto.wasm`
  from `keyvault-crypto-wasm`.
- **Theme** — `MaterialExpressiveTheme`; `appColorScheme()` falls back to
  `brandDarkColorScheme()` / `brandLightColorScheme()` (`ui/theme/Theme.kt`); plain schemes
  delegate to brand; Android/desktop `appDynamic*ColorScheme()` return brand schemes (ADR D3).
- **Lifecycle helper** — `LifecycleOwner.bindBlock` in
  `common/src/androidMain/.../android/util/BindBlock.kt` (ADR D11).

## 4. Golden file→concern map

| Concern | File |
| --- | --- |
| Capability providers | `common/src/commonMain/kotlin/com/mahdiwafy/keyvault/common/usecase/impl/GetCanWriteImpl.kt`, `GetCanAddAccountImpl.kt` (`flowOf(true)`) |
| Platform DI modules | `common/src/{androidMain,desktopMain}/kotlin/com/mahdiwafy/keyvault/core/session/PlatformApplicationModule.kt` |
| Relay pairing path | `common/src/commonMain/kotlin/com/mahdiwafy/keyvault/provider/keyvault/applink/AppLinkService.kt` (unconditional; `RelayEligibility.kt` removed) |
| Theme wiring | `common/src/commonMain/.../ui/theme/Theme.kt`, `Expressive.kt`, `BrandColorScheme.kt` |
| App URLs / relay default | `common/.../Urls.kt`, `common/.../provider/keyvault/transport/KeyVaultRelayDefaults.kt` |
| App version | `gradle/libs.versions.toml` + `build.gradle.kts` task `generateAppVersions` |
| Android defaults / signing | `buildPlugins/.../android/AndroidApplicationDefaults.kt`, `.../kotlin/KotlinMultiplatformLibraryConventionPlugin.kt` |
| MSIX packaging + assets | `desktopApp/build.gradle.kts` (msix block), `desktopApp/msix/Assets/` |
| Extension manifest / id / zips | `browserExtension/wxt.config.ts` |
| CI | `.github/workflows/release.yml` only; composite actions in `.github/actions/` |
| Brand tooling | `scripts/keyvault/theme-scheme.mjs`, `scripts/keyvault/gen_icons.py` |
| Lifecycle binding | `common/src/androidMain/.../android/util/BindBlock.kt` |

## 5. Progress log (append-only, newest first)

- **2027-01-02** — Standalone extension signed accountKeys verification +
  periodic sync: encryption-v2 accounts verify the ML-DSA/Ed25519 signed
  public key and security state in the Rust core (new
  `bitwarden-account-state` Cargo feature in the noise Wasm) before any
  account key is used; missing/invalid signatures fail closed with a
  readable MITM warning. Background alarm syncs every 5 minutes while
  unlocked, plus a manual sync button in the popup; new sync payloads are
  verified/decrypted before replacing the stored vault. 4479 extension
  tests pass. Store submission deliberately skipped (personal use).
  Detail in `dev-progress.md`.

- **2027-01-02** — Standalone extension encryption v2 fix: COSE user keys
  (XAES-256-GCM), type 7 EncStrings (XAES/XChaCha/CBC-HMAC profile), sealed
  cipher documents read/write, org keys RSA + wrapped, stage-specific login
  errors in the popup. Signed accountKeys (ML-DSA) verification not yet in the
  standalone path. 4475 extension tests pass. Detail in `dev-progress.md`.

- **2027-01-02** — Browser extension standalone vault: direct Bitwarden/Vaultwarden
  sign-in (prelogin, PBKDF2/Argon2id, token grant + TOTP 2FA, refresh), encrypted sync
  stored in extension IndexedDB, user key in memory/session storage only, local
  autofill/save/TOTP/cards/identities/passkeys through the existing protocol UI,
  PIN unlock + lock timeout in options. Pairing/use-phone unchanged as fallback.
  4465 extension tests pass, sideload + Firefox zips build. Detail in `dev-progress.md`.

- **2027-01-01** — PIN unlock: `FingerprintPin` protector (Argon2id+HKDF-wrapped master key, PIN never stored), settings set/change/remove behind elevated-access confirmation, unlock-screen PIN mode with master-password fallback, persisted 5-attempt lockout deleting the protector, PIN removed on master-password change. Local compile unverified (no SDK/Gradle distribution in VM); needs CI + device test. Detail in `dev-progress.md`.

- **2027-01-01** — Login with device (auth request) requesting side implemented: entry on the Bitwarden login screen, `POST /api/auth-requests` + poll `GET /api/auth-requests/{id}/response` + token exchange with the access code, account saved with the user key (`BitwardenToken.Key.userKeyBase64`). Approving side already existed. Detail and Vaultwarden bounds in `dev-progress.md`.

- **2026-12-31** — Removed the entire entitlement subsystem (D2/D13): deleted `Premium`/`GetPurchased`/billing/licence-key/subscription models, use cases, DI, settings rows, screens, routes, exceptions, paywall swaps, pairing gates and tests; `GetCanWriteImpl`/`GetCanAddAccountImpl` now emit `flowOf(true)`, `ModifyDatabase` checks only `GetWriteAccess`, `RelayEligibility.kt` removed, app-link/native pairing unconditional; Android/iOS/desktop/extension builds aligned. Attribution cleanup: `LICENSE`/`NOTICE` deleted, author names stripped from data/PNG metadata, docs/strings rewritten with no premium/paywall references.
- **2026-12-31** — Docs slate finalized: rewritten `AGENTS.md` (single agent contract; `CLAUDE.md` removed), `README.md`, `CHANGELOG.md`, `FEATURES.md`, `ARCHITECTURE.md`, `BUILDING.md`, `DESIGN.md`, `DECISIONS.md` (D1–D12), `ROADMAP.md`, `SECURITY.md`, `NOTICE`; added `LICENSE`; removed mapping doc. Release pipeline narrowed to **Windows x64 only** (arm64 matrix dropped); signing helper/docs cleaned, placeholder identity strings removed (relay image `ghcr.io/mahdiwafy/keyvault-relay`, test fixtures, `localization_contributors.json` emptied, code comments cleaned).
- **2026-12-31** — In-repo `LifecycleOwner.bindBlock` (`common/src/androidMain/.../android/util/BindBlock.kt`, D11) replaced external binding dependency; catalog/dependency/allowlist entries removed.
- **2026-12-31** — Entitlement default `Premium.PURCHASED` on Android + Desktop (D2); brand scheme `SchemeVibrant` seed `#0042E5` wired across common/android/desktop theme entry points (D3); 1.0.0 version fan-out; asset pass over Android/desktop/Apple/MSIX/web/extension/promo art; URL/mailbox/extension-id mapping applied (D4); keystores/certs generated and CI secrets set (D5); single `release.yml` pipeline authored and run green for APK, Windows MSIX x64, Chrome/Firefox zips, GitHub Release `v1.0.0` (D6).
- **2026-12-30** — Repository initialized at `mahdiwafy/keyvault`: module tree, Koin DI, providers, Rust workspace, extension and server sources imported; docs hub and brand generators (`scripts/keyvault/`) added.

## 6. Onboarding checklist

1. `git -C ~/apps/keyvault log --oneline -5`; read §1 and §5.
2. Skim `docs/DECISIONS.md` titles (D1–D13).
3. Locate files in §4; after edits run the proof command (`docs/BUILDING.md` §Verification),
   append one line to §5, add an ADR for any decision, update `FEATURES.md`/`CHANGELOG.md` for
   user-visible changes.
4. Keep identifiers in the `keyvault` / `com.mahdiwafy.keyvault` namespace; never rename Android
   SDK symbols (`android.app.KeyguardManager`, `isKeyguardLocked`) or third-party product names.
