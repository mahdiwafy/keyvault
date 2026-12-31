<p align="center">
  <img src="docs/assets/banner.png" alt="KeyVault" width="100%">
</p>

<p align="center">
  <a href="#features">Features</a> · <a href="docs/INDEX.md">Docs hub</a> · <a href="docs/BUILDING.md">Building</a> · <a href="docs/DESIGN.md">Design</a> · <a href="docs/REBRAND.md">Rebrand notes</a>
</p>

# KeyVault

KeyVault is a libre, cross-platform password manager for **Android**, **Windows** (and other desktop OSes), and **the browser** — a single vault shared with Android autofill, passkeys, a desktop app, a browser extension, GPG/SSH agents and a headless CLI, backed by Bitwarden/Vaultwarden or KeePass KDBX storage.

It is a white-label fork of [Keyguard](https://github.com/AChep/keyguard-app) (MIT, see [NOTICE](NOTICE)), fully rebranded and maintained as a standalone project by [Mahdi Wafy](https://mahdiwafy.my.id).

## Features

- **Multi-provider vaults** — Bitwarden & Vaultwarden, KeePass (KDBX), local vaults, with sync, attachments and password history.
- **Android** — inline autofill for passwords, TOTP, usernames and credit cards, passkey (Credential Manager) support, quick-settings tile, Watch (Wear OS) companion, biometric unlock.
- **Desktop (Windows/Linux/macOS)** — native Compose app, browser extension pairing over an encrypted local channel, global search, Auto-Type style shortcuts, Windows Hello / system unlock.
- **Browser extension** — Chrome, Edge, Firefox, Safari; inline autofill menus, save prompts, passkey ceremony host, pairs with the desktop app through a Noise-encrypted channel.
- **Agents & CLI** — GPG agent, SSH agent, headless `keyvault` CLI, sync server relay components.
- **Security tooling** — Watchtower (reused/weak/breached passwords), TOTP generator, passphrase generator, encrypted backup repositories.
- **Material 3 Expressive UI** — brand-blue dynamic theme (`#0042E5` seed) with light & dark palettes, plus an optional AMOLED black theme.

## Download

Grab the latest CI-built artifacts from the **Releases** page once the first `Release` workflow runs:

- `keyvault-1.0.0-none-release.apk` — universal Android APK (all ABIs)
- `KeyVault-1.0.0-x64.msix` / `KeyVault-1.0.0-arm64.msix` — Windows sideload packages, plus `*-store.msix` variants (sideload cert: [`signing/windows/keyvault-msix.cer`](signing/windows/README.md))
- `keyvault-1.0.0-chrome.zip` / `keyvault-1.0.0-firefox.zip` — unpacked browser extensions (load via "Load unpacked" / "Debug Add-ons")

## Build it yourself

```sh
# Android release APK (needs JDK 21, Android SDK 37, NDK 27.0.12077973, Rust targets for Android)
./gradlew :androidApp:assembleNoneRelease

# Windows MSIX (on Windows)
./gradlew :desktopApp:packageReleaseMsix

# Browser extension
cd browserExtension && pnpm i && pnpm zip && pnpm zip:firefox
```

Full toolchain versions, signing setup, local memory tuning and the CI secret table are in [`docs/BUILDING.md`](docs/BUILDING.md).

## Repository map

| Path | What it is |
| --- | --- |
| `common/` | Shared Kotlin Multiplatform core (UI, theme, vault logic, providers, DI) |
| `androidApp/` | Android app entry point, flavors, signing files |
| `desktopApp/` | Desktop JVM app + Compose Desktop MSIX packaging |
| `browserExtension/` | WXT browser extension (Chrome/Firefox/Safari) |
| `browserShared/` | Shared browser protocol code (Noise pairing, WASM bridge) |
| `server/` | Relay + landing site (`server/web`) |
| `util/` | Rust native crates (crypto, age, sqlite, ssh/gpg agent helpers) |
| `buildPlugins/` | Custom Gradle convention plugins (KMP, Android defaults) |
| `docs/` | Architecture, build, design and AI handoff documentation — start at [`docs/INDEX.md`](docs/INDEX.md) |

## License

MIT — see [`LICENSE`](LICENSE) and [`NOTICE`](NOTICE).
