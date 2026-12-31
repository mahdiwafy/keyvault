# Architecture

## 1. Topology

```
                 ┌──────────────── common (KMP: UI + domain + providers) ───────────────┐
 androidApp ────►│  feature/* screens · common/usecase · provider/{bitwarden,keyvault}  │◄──── desktopApp
 (Compose)       │  ui/theme · core/session DI (Koin) · composeResources (strings)      │      (Compose Desktop, MSIX)
 appleApp        │  native expect/actual bridges                                         │◄──── browserShared (Noise + WASM)
 (Swift/Compose) └───────────────────────────────┬───────────────────────────────────────┘            ▲
                                                │ JNI / C interop                                         │
                                       util/* Rust crates (33 workspace members)               browserExtension (WXT)
                                 crypto · age · kdbx · ssh/gpg agent ipc · fido2 · webrtc             entrypoints + features
 server/{relay,web,bw} — relay WebSocket server, landing site (Vite/Vue), Bitwarden API shim
```

74 Gradle modules (settings.gradle): 1 shared KMP core, 20+ `feature:*` and `util:*` KMP helper
modules, platform apps (`androidApp`, `wearApp`, `desktopApp`, `appleApp`), agent/CLI hosts,
integration/E2E modules and build-logic (`buildPlugins`, `detektRules`).

Entry points & concrete files:

| Piece | File / module |
| --- | --- |
| Android `Application` | `androidApp/src/main/java/com/mahdiwafy/keyvault/Main.kt` (`FlavorConfig.isFreeAsBeer` at ~L134 for `none`/`playStore` mapping) |
| Android flavors | `androidApp/src/{none,playStore,debug,…,mtlsTest}`; release builds: `assembleNoneRelease`, `assemblePlayStoreRelease` |
| Android defaults (applicationId, signing, sdk levels) | `buildPlugins/src/main/kotlin/com/mahdiwafy/keyvault/buildplugins/android/AndroidApplicationDefaults.kt` |
| KMP convention | `buildPlugins/src/main/kotlin/com/mahdiwafy/keyvault/buildplugins/kotlin/KotlinMultiplatformLibraryConventionPlugin.kt` |
| Desktop entry | `desktopApp/src/jvmMain/kotlin/com/mahdiwafy/keyvault/Main.kt`; MSIX/skiko packaging in `desktopApp/build.gradle.kts` (msix block ~L700-880) |
| Desktop native helpers | `desktopLibJvm`, `desktopLibNative`, `desktopBrowserHost`, `desktopCli`, `desktopSshAgent`, `desktopGpgAgent`, `desktopCliAgent` |
| Extension | `browserExtension/wxt.config.ts`, `entrypoints/*`, `features/*`; shared logic `browserShared/` |
| Server | `server/relay` (WebSocket relay), `server/web` (Vite landing site), `server/bw` (Bitwarden-protocol backend) |
| Native crates | `Cargo.toml` workspace: 33 members across `util/*/rust`, `commonAgent/*`, `commonCli`, CLI/agent hosts; Gradle tasks `:util:<crate>:cargoBuildNative*` |
| Domain feature modules | `feature/{p2p-sync,p2p-webrtc,passkey-hybrid-android,autofill-keyboard-android,vault-sharing,cli,agent-setup,environments,browser-extension,native-account,qr-scanner-android,android-ipc-*,autofill-keyboard-presentation,passkey-hybrid-presentation}` |
| Shared core layout | `common/src/commonMain/kotlin/com/mahdiwafy/keyvault/{common/usecase,common/usecase/impl,provider/*,feature/*,core/session,ui/theme,ui/component,ext}/*` |

## 2. Dependency injection (Koin)

- Common bindings: `common/src/commonMain/kotlin/com/mahdiwafy/keyvault/core/session/*Module.kt`
  (`ApplicationModule`, `UseCaseModule`, `ProviderModule`, …; grep `module {`).
- Platform actuals: `PlatformApplicationModule.kt` under both
  `common/src/androidMain/kotlin/com/mahdiwafy/keyvault/core/session/` and
  `common/src/desktopMain/kotlin/com/mahdiwafy/keyvault/core/session/`.
  Capability use cases `GetCanWriteImpl` and `GetCanAddAccountImpl` emit `flowOf(true)` — there
  is no entitlement source to consult.
- Adding a use case: interface + impl in `common/usecase` → bind in `UseCaseModule` →
  `expect/actual` only when platform storage is needed.
- Feature modules under `feature/*` follow the same pattern: `XxxStateProducer` (coroutine state
  machine over repositories), `XxxScreen`/`XxxRoute` Compose UI, Koin module per feature.

## 3. No entitlement layer

```
GetCanWrite (interface, Flow<Boolean>)          GetCanAddAccount (interface, Flow<Boolean>)
└── GetCanWriteImpl  → flowOf(true)              └── GetCanAddAccountImpl → flowOf(true)
```

- The app has no entitlement subsystem: no `Premium` model, `GetPurchased` use case, premium
  exception, purchase cache/debug flags, store billing clients, licence-key manager/decoder,
  subscription screens or paywall swap. Save/import/edit use cases call
  `SettingsReadWriteRepository` / `Database.mutate` directly; `ModifyDatabase` only checks the
  user's "Write access" setting (`GetWriteAccess`, default true).
- Relay pairing is unconditional: `RelayEligibility.canPairThroughRelay` and its checks in
  `AppLinkService` / `NativeAccountPairings` / `AppLinkStateProducer` are removed; app-link and
  native-account pairing always offer link actions and accept pairing codes. Hosted relay URL
  stays `wss://relay.keyvault.mahdiwafy.my.id`; `isSelfHostedRelay()` remains only to decide
  whether to prompt for a relay access token and whether to send a stored token
  (`NativeRelayFields.kt`, `NativeRelayStorage.kt`).
- Browser extension: no entitlement state or gating symbols exist; it pairs and syncs directly.
- Bitwarden server data keeps its own field names: `ProfileEntity.premium`
  (`PremiumFromOrganization`, `UsersGetPremium` on `OrganizationEntity`) and
  `SendPremiumEligibility` / `DSend.requiresPremium` describe Bitwarden account capabilities
  from the server response — not a client paywall.
- Files removed with the subsystem: `common/model/{Premium,Subscription,Product}.kt`,
  `common/usecase/{GetPurchased,GetSubscriptions,GetProducts,…}.kt`, `common/service/licensekey/**`,
  `common/service/subscription/**`, `common/{androidMain,appleMain,jvmMain}` billing/licences
  bindings, `feature/home/settings/component/Setting{License*,Subscriptions*}.kt`,
  `feature/home/settings/subscriptions/**`, `appleApp/.../apple/billing/**`, Swift billing views,
  `provider/keyvault/RelayEligibility.kt`. Capability providers `GetCanWriteImpl` /
  `GetCanAddAccountImpl` return `flowOf(true)`.

## 4. Vault providers & data flow

- `provider/bitwarden` — REST API (`api/`), SignalR live sync, entity/codec/mapper/model layers,
  Sends, attachments, folder/collection/organization handling; also hosts KeePass KDBX support
  over `util/kdbx`.
- `provider/keyvault` — native account: device roster + authority keys
  (`KeyVaultAuthorityKeys`, `KeyVaultDeviceFactory`), P2P group membership/relay
  (`P2pGroupHost`, `P2pMembershipStore`), app-link transport (`applink/`), relay endpoint
  default `KeyVaultRelayDefaults.RELAY_URL = wss://relay.keyvault.mahdiwafy.my.id`.
- `provider/nativeaccount` — local/native account storage and device linking.
- Storage backends: local files/SAF trees, Google Drive (`util/googledrive`), WebDAV
  (`util/webdav`), S3 (`util/s3`), Dropbox-style remote pickers (`feature/remotepicker`).
- Crypto: Bitwarden-compatible AES-CBC + HMAC with PBKDF2/Argon2id; KDBX ChaCha20/AES-KDF via
  Rust; KeyVault native records use the `util/crypto` Rust core (X25519 + ChaCha20-Poly1305
  envelopes). Secrets never leave the device in plaintext; each provider keeps its own E2E
  envelope format.
- Import/export: `service/imports` (importer per product under `impl/` + CSV/JSON/text paths)
  and `service/backup` (encrypted backup repository object stores over local folder, SAF tree,
  Google Drive, WebDAV, S3).

## 5. Native bridge

- Rust crates expose C ABI (`util/ffi`) or JNI wrappers. Gradle convention plugins under
  `buildPlugins/.../cargo/*` compile per-ABI targets (`cargoBuildNativeAgeAndroidArm64V8a`,
  `cargoBuildNativeCryptoAndroid*`, Windows msvc equivalents) and stage `.so`/`.dll`/wasm into
  consuming modules.
- Offline builds: `-Pkeyvault.nativeCargo.cargoOffline=true` + `.github/actions/prefetch_native`
  (cargo fetch against committed `Cargo.lock`, cache under `.cargo/`).
- Lifecycle binding helper: `LifecycleOwner.bindBlock` is implemented in-repo at
  `common/src/androidMain/kotlin/com/mahdiwafy/keyvault/android/util/BindBlock.kt`
  (`LifecycleEventObserver` + `lifecycleScope`, STARTED default, returns unbind lambda); used by
  `BaseApp.installWorkers/installVaultKeepAlive/installVaultPersistedSession` and `Main.kt`.
- Verification helpers: `scripts/verify_native_bundle.py <android|windows> <artifact>`,
  `scripts/verify_windows_msix.ps1 -Directory … -Architecture x86_64`, and their unit tests under
  `scripts/test_*.py`.

## 6. Browser extension internals

- WXT Manifest V3, Chromium + Firefox builds; `pnpm zip` → `.output/keyvault-1.0.0-chrome.zip`,
  `pnpm zip:firefox` → `.output/keyvault-1.0.0-firefox.zip`.
- Entry points: `background.ts` (native-messaging host discovery via `desktopBrowserHost` and
  phone relay websocket), `content/*` and `webauthn*.content.ts` (page scripts), `inline-menu`,
  `save-bar`, `menu-details`, `popup`, `options`, `offscreen`, `phone` (pairing UI).
- Crypto: Rust `util/crypto` compiled to WASM (`:util:crypto:buildNativeCryptoWasmNoise`) consumed
  as `keyvault-crypto-wasm` / `keyvault_crypto.mjs`.
- Pairing/protocol: `browserShared/` — Noise XX handshake, encrypted record framing, identity
  keys, protobuf messages (generated via `setup_protobuf`).
- Tests: `pnpm -C browserExtension test:identities|phone|otp|checkouts`.

## 7. Server

- `server/relay` — WebSocket relay for native-account pairing and browser↔desktop tunnels;
  deployment at `wss://relay.keyvault.mahdiwafy.my.id`; compose file generated by
  `server/web/src/pages/relay/compose.yaml.ts`.
- `server/web` — marketing/docs site (Vite + Vue) using `browserShared` wasm; branded screenshots
  under `src/assets/screenshots` are placeholder cards until real captures exist.
- `server/bw` — optional Bitwarden-compatible API surface for native accounts.
