# Changelog

All notable changes to KeyVault are documented here. Format follows Keep a Changelog; versions
follow `gradle/libs.versions.toml` (`appVersionName` / `appVersionCode`).

## [1.0.0] — 2026-12-31

First public release of **KeyVault**.

### Added

- **Cross-platform password manager** — Android (phone + Wear OS), Windows/desktop, Apple
  platforms, browser extension, CLI and SSH/GPG agents sharing one vault core.
- **Vault providers** — Bitwarden & Vaultwarden (REST + SignalR live sync, organizations,
  collections, Sends, attachments), KeePass KDBX 3/4 files (local, Google Drive, WebDAV, S3),
  KeyVault native accounts with hosted relay (`wss://relay.keyvault.mahdiwafy.my.id`), P2P sync
  over WebRTC, and local encrypted vaults.
- **Android autofill suite** — inline autofill for usernames, passwords, TOTP and credit cards;
  dedicated autofill keyboard (IME); passkey provider via Credential Manager; FIDO2 hybrid
  (QR + BLE) passkey flows; quick-settings tile; Wear OS companion app and watch credential
  provider.
- **Browser extension** — Chromium (Chrome/Edge), Firefox and Safari builds; inline autofill
  menus, save prompts, popup, passkey (`webauthn` bridge) ceremonies and phone pairing; Noise XX
  encrypted pairing channel with the desktop host; Rust crypto compiled to WebAssembly.
- **Desktop app** — Compose Desktop JVM (Windows/Linux/macOS), MSIX packaging for Windows x64
  (sideload + store identities), adaptive title bar, native-messaging browser host, launch at
  login, Windows passkey helper, SSH agent, GPG agent and headless CLI.
- **Security tooling** — Rust zero-knowledge crypto suite (AES-CBC/HMAC, ChaCha20, Argon2id,
  PBKDF2, X25519, ECDSA P-256, age encryption, KDBX, FIDO2/WebAuthn, YubiKey), Watchtower
  (reused/weak/improved passwords), HIBP leak checks, email/website/username leak monitors,
  secrets scan, TOTP generator, passphrase & password generator with custom wordlists, password
  history/memory, duplicate resolution, URL overrides, equivalent domains and website blocks.
- **Import & export** — importers for Bitwarden (JSON/CSV), Chromium, Firefox, Safari, 1Password,
  Dashlane, Enpass, KeePass/KeePassXC, Keeper, LastPass, NordPass, Proton Pass, Pass, Google
  Authenticator, KeyVault backup, CSV/JSON/text; encrypted backup repositories; credential
  exchange export.
- **Email-alias relays** — AnonAddy, Cloudflare, DuckDuckGo, Fastmail, Firefox Relay, Forward
  Email, ImprovMX, Mailcow, Migadu, SimpleLogin, Stalwart integrations.
- **Design system** — KeyVault brand palette (Material 3 Expressive `SchemeVibrant`, seed
  `#0042E5`) with explicit light/dark token tables, brand-blue padlock logo, regenerated Android
  mipmaps, adaptive icons, Windows MSIX tile assets, Apple AppIcon set, web favicons, extension
  icons and store artwork.
- **Distribution** — single `release.yml` GitHub Actions pipeline building signed Android APK
  (`none` flavor), Windows MSIX (x64 sideload + store), Chrome/Firefox extension zips and
  publishing GitHub Release `v1.0.0`.

### Notes

- No paywall or entitlement code exists: multi-account, imports, app-link, writes and hosted
  relay pairing are unconditional on every platform; the browser extension has no gate either.
- Release artifacts: `androidApp-none-release.apk`, `KeyVault-1.0.0-x64.msix`,
  `KeyVault-1.0.0-x64-store.msix`, `keyvault-1.0.0-chrome.zip`, `keyvault-1.0.0-firefox.zip`.
