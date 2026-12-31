# Architecture

## 1. Topology

```
                 ┌──────────────── common (KMP: UI + domain + providers) ───────────────┐
 androidApp ────►│  feature/* screens · common/usecase · provider/{bitwarden,keepass…} │◄──── desktopApp
 (Compose)       │  ui/theme · core/session DI (Koin) · composeResources (strings)      │      (Compose Desktop, MSIX)
 iosApp/macosApp │  native/expect-actual bridges                                         │◄──── browserShared (Noise + WASM)
 (Swift/Compose) └───────────────────────────────┬───────────────────────────────────────┘            ▲
                                                │ JNI / C interop                                         │
                                       util/* Rust crates (26)                                 browserExtension (WXT)
                                 crypto · age · kdbx · ssh/gpg agent ipc · fido2 · webrtc             entrypoints + features
 server/{relay,web,bw} — relay WebSocket server, landing site (Vue/Vite), Bitwarden API shim
```

Entry points & concrete files:

| Piece | File / module |
| --- | --- |
| Android `Application` | `androidApp/src/main/java/com/mahdiwafy/keyvault/Main.kt` (`FlavorConfig.isFreeAsBeer` at ~L134 for `none`/`playStore` mapping) |
| Android flavors | `androidApp/src/{none,playStore,debug,…,mtlsTest}`; release builds: `assembleNoneRelease`, `assemblePlayStoreRelease` |
| Android defaults (applicationId, signing, sdk levels) | `buildPlugins/src/main/kotlin/com/mahdiwafy/keyvault/buildplugins/android/AndroidApplicationDefaults.kt` |
| KMP convention | `buildPlugins/src/main/kotlin/com/mahdiwafy/keyvault/buildplugins/kotlin/KotlinMultiplatformLibraryConventionPlugin.kt` |
| Desktop entry | `desktopApp/src/jvmMain/kotlin/com/mahdiwafy/keyvault/Main.kt`; MSIX/skiko packaging in `desktopApp/build.gradle.kts` (`msixPublisherDisplayName` `:704`, sideload defaults `:718-719`, pfx props `:820-825`) |
| Desktop native helpers | `desktopLibJvm`, `desktopLibNative`, `desktopBrowserHost`, `desktopCli`, `desktop{Stp,Gpg}SshAgent` etc. |
| Extension | `browserExtension/wxt.config.ts` (ids `:14`, artifact template `:119`), `entrypoints/*`, `features/*`; shared logic `browserShared/` |
| Server | `server/relay` (relay server), `server/web` (Vite landing site, `src/assets`), `server/bw` (Bitwarden-protocol backend) |
| Native crates | `util/{crypto,age,kdbx,fido2,webauthn,agent-ipc,ffi,googledrive,s3,webdav,signalr,webrtc,yubikey,zxcvbn,…}` 26 crates; Gradle tasks `:util:<crate>:cargoBuildNative*` |
| Domain feature modules | `feature/{p2p-sync,p2p-webrtc,passkey-hybrid-android,autofill-keyboard-android,vault-sharing,cli,agent-setup,environments,browser-extension,native-account,qr-scanner-android,android-ipc-*,autofill-keyboard-presentation,passkey-hybrid-presentation}` |
| Shared core layout | `common/src/commonMain/kotlin/com/mahdiwafy/keyvault/{common/usecase,common/usecase/impl,provider/*,feature/*,core/session,ui/theme,ui/component,ext}/*` |

## 2. Dependency injection (Koin)

- Common module bindings: `common/src/commonMain/kotlin/com/mahdiwafy/keyvault/core/session/*Module.kt` (e.g. `ApplicationModule`, `UseCaseModule`, `ProviderModule` — grep `module {` in `core/session`).
- Platform actuals: `PlatformApplicationModule.kt` in `common/src/{androidMain,desktopMain,iosMain}/kotlin/com/mahdiwafy/keyvault/core/session/`.
  - Android `:265` and Desktop `:445`: `GetPurchasedImpl(…, withoutPurchase = Premium.PURCHASED, …)`.
- To add a use case: interface + impl in `common/usecase` → bind in `UseCaseModule` → `expect/actual` only if platform storage is involved.

## 3. Entitlement / premium flow (the thing this fork unlocks)

```
GetPurchased (interface, Flow<Premium>)
└── GetPurchasedImpl (common/usecase/impl/GetPurchasedImpl.kt:48-51)
      unpaid = if (config.isFreeAsBeer) Premium.INCLUDED else withoutPurchase   // android: PURCHASED, desktop: PURCHASED
      combine(store purchases, licence keys, unpaid, cache)
Premium.isActive  ⇔  this != Premium.NONE
RelayEligibility.canPairThroughRelay(premium, relayUrl)  (provider/keyvault/RelayEligibility.kt:12)
      ⇒ premium == PURCHASED || isSelfHostedRelay(relayUrl)
```

- UI readers: `SettingLicensePurchase.kt`, `SettingSubscriptions.kt`, paywall gates inside `common/feature/**`.
- **Do not** set `FlavorConfig.isFreeAsBeer = true` on Android: `GetCanWriteImpl` / autofill gating checks `!config.isFreeAsBeer && Mobile.Android` (`AppLinkService` consumers), flipping it disables autofill.
- Extension: no `Premium` symbol in any of its 167 source files — state arrives from the paired desktop host via `browserShared` Noise protocol (`browserExtension/features/pairing`, `browserShared/protocol`). Bitwarden Sends server-side premium (`provider/…/SendPremiumEligibility.kt`) is independent.

## 4. Vault providers & data flow

`provider/` packages: `bitwarden` (REST + SignalR sync, Sends, attachments), `keepass` (KDBX 4 via util/kdbx), `keyvault` (native account, relay transport `KeyVaultRelayDefaults.RELAY_URL = wss://relay.keyvault.mahdiwafy.my.id`), local files / Google Drive (`util/googledrive`), WebDAV/S3 (`util/webdav`,`util/s3`), CSV import/export (`util/csv`).
Each provider implements the `VaultProvider` / `VaultRepository` contracts in `common/.../provider`; sync engine drives repository reconciliation + `SyncEvent`s over `signalr`/websocket transports. Secrets never leave the device in plaintext; network payloads use the provider's own E2E crypto (Bitwarden: AES-CBC+HMAC/PBKDF2/Argon2, KDBX: ChaCha20/AES-KDF via Rust).

## 5. Native bridge

- Rust crates expose C ABI (`util/ffi`) or JNI wrappers; Gradle convention plugin `buildPlugins/.../cargo/*` compiles per-ABI (`cargoBuildNativeAgeAndroidArm64V8a`, `cargoBuildNativeCryptoAndroid*`, Windows msvc equivalents) and stages `.so`/`.dll` into the app modules.
- Offline vendoring: `-Pkeyvault.nativeCargo.cargoOffline=true` + `.github/actions/prefetch_native` (cargo fetch with locked Cargo.lock; caches under `.cargo`).
- Verification helpers: `scripts/verify_native_bundle.py <android|windows> <artifact>`, `scripts/verify_windows_msix.ps1 -Directory … -Architecture {x86_64|aarch64}`.

## 6. Browser extension internals

- WXT (Manifest V3, Chromium + Firefox builds; `pnpm zip`, `pnpm zip:firefox` → `browserExtension/.output/keyvault-1.0.0-{chrome,firefox}.zip`).
- Background worker: `entrypoints/background.ts` (native-messaging host discovery via `desktopBrowserHost`), content scripts per feature under `entrypoints/content/*`, popup UI `entrypoints/popup`.
- Crypto: Rust `util/crypto` compiled to WASM (`:util:crypto:buildNativeCryptoWasmNoise`) consumed as `keyvault-crypto-wasm` / `keyvault_crypto.mjs` (`wxt.config.ts:48-67`).
- Pairing state machine + protocol messages in `browserShared/` (Noise XX handshake, encrypted records, identity keys).
- Tests: `pnpm -C browserExtension test:identities|phone|otp|checkouts`.

## 7. Server

- `server/relay` — WebSocket relay for native-account pairing and browser↔desktop tunnels (deployed at `wss://relay.keyvault.mahdiwafy.my.id` per `KeyVaultRelayDefaults`).
- `server/web` — marketing/docs site (Vite, Vue), consumes `browserShared` wasm; assets under `src/assets/screenshots` (currently branded placeholder cards until real screenshots are captured).
- `server/bw` — optional Bitwarden-compatible API surface for native accounts.
