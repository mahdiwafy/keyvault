<p align="center">
  <img src="docs/assets/banner.png" alt="KeyVault" width="100%">
</p>

<p align="center">
  <a href="FEATURES.md">Features</a> · <a href="docs/INDEX.md">Docs hub</a> · <a href="docs/BUILDING.md">Building</a> · <a href="docs/DESIGN.md">Design</a> · <a href="CHANGELOG.md">Changelog</a>
</p>

# KeyVault

**KeyVault** is a free, open-source, cross-platform password manager for **Android**, **Windows**
(plus Linux and macOS desktops), **Apple platforms** and **the browser**. One end-to-end
encrypted vault powers inline autofill, passkeys, a native desktop app, a browser extension,
SSH/GPG agents, a headless CLI and a self-hostable relay — backed by Bitwarden/Vaultwarden,
KeePass KDBX files or KeyVault native accounts.

Built with Kotlin Multiplatform + Compose Multiplatform, Rust, and a Manifest V3 WXT browser
extension. Licensed under MIT.

## Why KeyVault

- **One vault, every surface** — Android phone and Wear OS watch, desktop (Windows/Linux/macOS),
  Apple devices, browser extension, CLI and agents all share the same encrypted data model.
- **Works with your existing vault** — sign in to Bitwarden/Vaultwarden, open KeePass KDBX files
  from disk or cloud drives (Google Drive, WebDAV, S3), or create a KeyVault native account with
  peer-to-peer sync and an optional self-hosted relay.
- **Complete autofill** — Android inline autofill service plus a dedicated autofill keyboard,
  passkey provider (Credential Manager + FIDO2 hybrid), browser inline menus and save prompts,
  desktop-to-browser native messaging and passkey bridge.
- **Security without compromises** — Rust crypto core, Argon2id/PBKDF2 key derivation, age and
  KDBX support, HIBP leak monitoring, Watchtower audits, TOTP, passkey storage and hardware-key
  (YubiKey) support.
- **Every feature unlocked** — all KeyVault capabilities (including hosted relay pairing) are
  active by default on Android and desktop; no account or purchase is required.

The full feature inventory per platform is in [`FEATURES.md`](FEATURES.md).

## Download

Pre-built artifacts are attached to the latest **GitHub Release**:

| Artifact | Platform | Notes |
| --- | --- | --- |
| `androidApp-none-release.apk` | Android 8.0+ (API 26+) | Universal signed APK, all ABIs |
| `KeyVault-1.0.0-x64.msix` | Windows x64 | Sideload package, signed; trust [`signing/windows/keyvault-msix.cer`](signing/windows/README.md) first |
| `KeyVault-1.0.0-x64-store.msix` | Windows x64 | Store-identity package (unsigned; for partner-center submission) |
| `keyvault-1.0.0-chrome.zip` | Chrome / Edge / Chromium | Load unpacked / developer mode (`chrome://extensions`) |
| `keyvault-1.0.0-firefox.zip` | Firefox | Install via `about:debugging` → Load Temporary Add-on |
| `mapping.txt` | Android | R8/ProGuard mapping shipped inside the `android-apk` CI artifact |

## Build it yourself

```sh
# Android release APK
# needs JDK 21, Android SDK 37, NDK 27.0.12077973, Rust targets for Android
./gradlew :androidApp:assembleNoneRelease

# Windows MSIX x64 (run on Windows, JDK 21)
./gradlew :desktopApp:packageReleaseMsix -Pkeyvault.nativeCargo.cargoOffline=true

# Browser extension (Chrome + Firefox zips)
cd browserExtension && pnpm i && pnpm zip && pnpm zip:firefox
```

Exact tool versions, signing keys, CI secrets and local memory tuning live in
[`docs/BUILDING.md`](docs/BUILDING.md). The release pipeline is
[`.github/workflows/release.yml`](.github/workflows/release.yml) (manual `workflow_dispatch`).

## Repository map

| Path | What it is |
| --- | --- |
| `common/` | Kotlin Multiplatform core: UI, theme, vault logic, providers, DI, compose resources |
| `androidApp/`, `wearApp/` | Android app entry point, flavors, signing files; Wear OS companion |
| `androidSshAgent/`, `androidGpgAgent/`, `androidLibAutofill/` | Android SSH/GPG agents and autofill library |
| `desktopApp/`, `desktopLib*`, `desktopBrowserHost/` | Compose Desktop app, MSIX packaging, native-messaging host |
| `desktopCli/`, `desktopCliAgent/`, `desktopSshAgent/`, `desktopGpgAgent/` | Desktop CLI and agents |
| `appleApp/`, `appleUi/`, `appleAutofill/`, `xcode/` | Apple platforms (iOS, macOS) |
| `browserExtension/` | WXT browser extension (Chrome/Edge/Firefox/Safari) |
| `browserShared/` | Noise XX pairing protocol and WASM bridge shared with extension/web |
| `feature/*`, `util/*` | Decomposed feature modules and utility/Rust crates |
| `server/relay` | WebSocket relay server (`wss://relay.keyvault.mahdiwafy.my.id`) |
| `server/web` | Landing/docs site (Vite + Vue) |
| `server/bw` | Bitwarden-compatible backend shim for native accounts |
| `buildPlugins/`, `scripts/keyvault/` | Gradle convention plugins; brand/icon/theme generators |
| `docs/` | Architecture, build, design, decisions, features, roadmap — start at [`docs/INDEX.md`](docs/INDEX.md) |

## Documentation

- [`docs/INDEX.md`](docs/INDEX.md) — master hub: identity card, file→concern map, progress log.
- [`docs/ARCHITECTURE.md`](docs/ARCHITECTURE.md) — module topology, Koin DI, providers, native bridge.
- [`docs/BUILDING.md`](docs/BUILDING.md) — toolchains, commands, signing, CI, secrets.
- [`docs/DESIGN.md`](docs/DESIGN.md) — logo pipeline, full brand token table, theme wiring.
- [`docs/FEATURES.md`](docs/FEATURES.md) — complete feature inventory.
- [`docs/DECISIONS.md`](docs/DECISIONS.md) — accepted architecture decision records.
- [`docs/ROADMAP.md`](docs/ROADMAP.md) — open vertical slices with entry points.

## License

MIT — see [`LICENSE`](LICENSE) and [`NOTICE`](NOTICE).
