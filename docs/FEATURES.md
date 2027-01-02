# KeyVault features

KeyVault is a Bitwarden/Vaultwarden client: signing in to a Bitwarden cloud or
self-hosted Vaultwarden server is the one supported way to add an account. The KeePass and
KeyVault native-account providers below are legacy code kept for accounts added by older
versions; they are no longer offered in the UI and are scheduled for removal (see
`dev-progress.md`).

Complete inventory of shipped functionality, mapped to the modules that implement it. Platform
availability is noted per feature: **A** = Android, **W** = Wear OS, **D** = Desktop
(Windows/Linux/macOS), **M** = Apple (iOS/macOS), **B** = Browser extension, **C** = CLI/agents,
**S** = Server/relay.

## 1. Vault providers & sync

| Capability | Detail | Platforms | Code |
| --- | --- | --- | --- |
| Bitwarden / Vaultwarden | Login (master password, SSO, login with device), end-to-end crypto, folders, collections, organizations, 2FA, Sends, attachments, password history, live sync over SignalR + REST fallback | A D M B | `provider/bitwarden`, `util/signalr` |
| KeePass KDBX (legacy, not offered) | KDBX 3/4 read/write, key files, Argon2/AES-KDF, attachments, custom fields; opened from local storage, Google Drive, WebDAV or S3 | A D M | `util/kdbx`, `provider/bitwarden/keepass`(see module) |
| KeyVault native account (legacy, not offered) | Device roster + authority keys, encrypted relay transport, direct P2P sync over WebRTC, relay-less mode, QR/app-link device pairing | A D M B | `provider/keyvault`, `feature/p2p-sync`, `feature/p2p-webrtc`, `util/webrtc` |
| Hosted relay (legacy) | Default `wss://relay.keyvault.mahdiwafy.my.id`; self-hostable `server/relay`; pairing always allowed (hosted or user-supplied self-hosted relay URL) | A D B S | `KeyVaultRelayDefaults.kt`, `provider/keyvault/applink/AppLinkService.kt`, `server/relay` |
| Local encrypted vault (legacy) | Offline vault backed by local storage / SQLite | A D M | `provider/nativeaccount`, `util/instance` |
| Sync engine | Bidirectional reconciliation, conflict handling, per-field merge, offline queue, background workers | A D M | `common/service/sync`, `common/worker` |
| App link import/export | `keyvault://` app links for vault handoff between devices and profiles | A D M | `feature/applink` |

## 2. Android & Wear OS

- **Inline autofill service** (`androidLibAutofill`, `feature/autofill-keyboard-android`): matches
  apps/browsers via URL rules, fills username, password, TOTP, card number/expiry/CVV, custom
  fields; inline save/update prompts; field classification; webview + native app support.
- **Autofill keyboard (IME)** (`feature:autofill-keyboard-android`, `AutofillKeyboardWindow.kt`):
  quick-fill bar above the keyboard for apps that block standard autofill, including locked-screen
  awareness (`KeyguardManager.isKeyguardLocked`) and sensitive-field masking.
- **Passkeys**: Android Credential Manager provider, WebAuthn/FIDO2 assertion + attestation,
  hybrid transport (QR code + BLE proximity) via `feature/passkey-hybrid-android`,
  `util/fido-hybrid`, `util/webauthn`, `util/fido2`; passkey storage in Bitwarden/KeyVault vaults.
- **Wear OS** (`wearApp`, `integration:wearCredentialProviderApp`): standalone vault access,
  credential provider for watch apps, TOTP display; pairs with phone vault.
- **System integration**: quick-settings tile, app shortcuts, notification actions, biometric
  unlock (fingerprint/face), PIN unlock (4–8 digits, Argon2id-wrapped master key,
  5-attempt lockout, master-password fallback), screen-off auto-lock, clipboard clearing, attachment previews,
  Android Credential Exchange import/export, QR scanner, Android IPC bridge (`feature:android-ipc-*`).
- **SSH agent** (`androidSshAgent`, `feature:sshagent`) and **GPG agent** (`androidGpgAgent`,
  `feature:gpgagent`): expose vault SSH/GPG keys to terminal apps via IPC with approval prompts.
- **CLI bridge** (`feature:cli`, `feature:cliagent`): run commands with secrets injected/proxied
  from the Android app via IPC.

## 3. Desktop (Windows, Linux, macOS)

- Compose Desktop JVM app (`desktopApp`) with system tray, adaptive title bar, native file
  dialogs, multi-window support, launch at login (`util:launch-at-login`).
- **Windows installer**: MSIX packaging for x64 (sideload signed + store identities), tile
  assets, toast notifications, file associations for `keyvault://`.
- **Windows passkeys**: `util:windows-passkeys` integrates Windows Hello/passkey APIs.
- **Browser host**: `desktopBrowserHost` (Rust native-messaging host) bridges extension tabs to
  the desktop vault; Noise XX pairing; `browserShared` protocol; WASM crypto.
- **SSH agent** (`desktopSshAgent`), **GPG agent** (`desktopGpgAgent`) and **CLI**
  (`desktopCli`, `desktopCliAgent`) — commands run with environment secrets; approval cache with
  configurable scopes, caller identity and timeout.
- **Global search**, **large-type view**, **two-pane layout**, **QR code display**, **Auto-Type-style**
  clipboard/keystroke helpers, YubiKey challenge-response (`util:yubikey`).

## 4. Browser extension

WXT Manifest V3 build for Chromium (Chrome, Edge), Firefox and Safari — entry points
`background`, `popup`, `options`, `content`, `inline-menu`, `save-bar`, `menu-details`,
`webauthn`, `webauthn-bridge`, `offscreen`, `phone`.

- Standalone vault: direct sign-in to Bitwarden (bitwarden.com/.eu) or a self-hosted
  Vaultwarden server from the popup — prelogin/KDF (PBKDF2, Argon2id via hash-wasm),
  token grant with TOTP 2FA, `/api/sync` decryption (EncString type 0/2, RSA org keys,
  per-cipher keys), local popup list/autofill/save-bar/TOTP/cards/identities/SSH keys
  and passkey get/create, master-password or PIN unlock, lock timeout. Encryption-v2
  accounts verify their signed account keys (ML-DSA) before use and refuse keys that
  do not verify; the vault syncs in the background every 5 minutes while unlocked,
  with a manual sync button in the popup. No desktop app needed; pairing remains an
  alternative.
- Inline autofill menu on username/password/TOTP/card fields; mutation-observed field detection.
- Save/update bar after form submission; identity capture.
- Passkey ceremony host: WebAuthn requests bridged from page (`webauthn-bridge.content.ts`) to
  vault credentials, with hybrid phone handoff.
- Phone pairing page: pair extension with Android/iOS app through the relay.
- Encrypted channel to desktop app over Noise XX (`browserShared/protocol`), records encrypted
  with vault-derived keys; WASM bridge to Rust crypto (`keyvault_crypto.wasm`).
- Store/telemetry-free by default; all URL/asset config in `browserExtension/wxt.config.ts`.

## 5. Apple platforms

`appleApp`, `appleUi`, `appleAutofill`, `xcode` project: shared KMP core via Swift bridge,
Compose UI rendering on iOS/macOS, AutoFill credential provider extension, Google Drive OAuth
token source (app-link/native pairing, backup, autofill), AppIcon set generated from KeyVault logo.

## 6. Security & audit tooling

- **Crypto core** (`util:crypto`, `util:age`, `util:kdbx`, `util:fido2`, `util:webauthn`,
  `util:yubikey`): Rust implementations of AES-CBC + HMAC, ChaCha20-Poly1305, Argon2id, PBKDF2,
  HKDF, X25519, ECDSA P-256, age encryption, KDBX parsing, FIDO2/CTAP2, WebAuthn verification.
- **Unlock**: master password KDF tuning (`feature:masterkdf`, `feature:changekdf`),
  biometrics (Android BiometricPrompt, Apple LocalAuthentication, Windows Hello), PIN, key-file and
  hardware-key second factors; session lock on screen-off / timeout (`VaultSessionLocker`).
- **Watchtower** (`feature/watchtower`): weak, reused, improved, missing-2FA, leaked and
  unsecured-website findings with per-vault scan and fix actions.
- **Leak monitors**: HIBP Pwned Passwords (k-anonymity range API, `service/hibp`), email leak
  check (`feature/emailleak`), website breach check (`feature/websiteleak`), username/secret
  scan (`feature/secretscan`).
- **Creator tools**: password & passphrase generator with strength estimation (`util:zxcvbn`),
  custom wordlists, history/memory suggestions (`feature/passwordmemory`), duplicate finding
  (`feature:duplicates`), URL overrides/blocks, equivalent-domain table, per-site icon fetching.
- **TOTP**: SHA-1/256/512, 6/8 digits, custom period, Steam guard codes, import from Google
  Authenticator, QR scanning (`feature:tfa`, `tfa.json`).
- **Attachments**: streaming encrypt/decrypt, preview for images/PDF/text, S3/WebDAV/Google
  Drive/local folder backup object stores, encrypted backup repositories (`service/backup`).
- **Email alias relays** (`service/relays`): AnonAddy, Cloudflare, DuckDuckGo, Fastmail, Firefox
  Relay, Forward Email, ImprovMX, Mailcow, Migadu, SimpleLogin, Stalwart + generic JMAP/base URL.
- **Import/export**: Bitwarden JSON/CSV, Chromium, Firefox, Safari, 1Password, Dashlane, Enpass,
  KeePass/KeePassXC, Keeper, LastPass, NordPass, Proton Pass, Pass, Google Authenticator,
  KeyVault backup, generic CSV/JSON/text (`service/imports`).

## 7. Identity, UI & customisation

- Material 3 Expressive UI with explicit KeyVault brand schemes (light/dark) and optional
  AMOLED-black variant; user-selectable seed colour with generated tonal scheme.
- Full list/detail editing: drag-and-drop custom fields, per-field types and masking, tags,
  folders, favourites, attachments, history, large-type mode, two-pane tablet/desktop layout.
- Icon packs (`ic_logo_*`: Bitwarden, KeePass, browser/OS/service marks) and automatic favicon
  fetching; QR code display/share; screen protection (FLAG_SECURE); localisation resources for
  30+ languages with Crowdin sync tooling.
- **No entitlement layer**: there is no purchase flag, paywall screen, store billing, licence-key
  redemption, subscription state or `Premium` type in the codebase; every feature is always on.
  Bitwarden/Vaultwarden account fields named `premium` (profile premium, organisation
  usersGetPremium, Sends eligibility) are third-party server protocol data and stay.
- **About & team** (`feature/team`): Wafy (author), GitHub/Mastodon/Instagram `mahdiwafy`,
  link tree, licence acknowledgements (`licenses.json`).

## 8. Server components

| Component | Purpose |
| --- | --- |
| `server/relay` | WebSocket relay for KeyVault native-account pairing and browser↔desktop tunnels; TLS-terminated at `wss://relay.keyvault.mahdiwafy.my.id` |
| `server/web` | Vite + Vue landing/docs site: privacy, purchase, native accounts, docs pages, relay deployment compose/file downloads, branded screenshots |
| `server/bw` | Bitwarden-protocol compatible backend for KeyVault native accounts (identity, sync, Sends shim) |

## 9. Build, packaging & release

| Surface | Outputs |
| --- | --- |
| Android `none` release | Universal signed APK + R8 mapping; package `com.mahdiwafy.keyvault`, version 1.0.0 (versionCode 133650001) |
| Windows MSIX (x64) | Sideload signed `KeyVault-1.0.0-x64.msix`, store-identity `KeyVault-1.0.0-x64-store.msix`; portable zip path in Gradle |
| Browser extension | `keyvault-1.0.0-chrome.zip`, `keyvault-1.0.0-firefox.zip` (hidden files preserved) |
| CI | `.github/workflows/release.yml` manual dispatch → build jobs → GitHub Release `v1.0.0` |
