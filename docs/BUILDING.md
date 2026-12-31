# Building KeyVault

## 1. Toolchains

| Tool | Version / source |
| --- | --- |
| JDK | 21 (JetBrains Runtime for AWT popups; CI `setup_gradle` `java-version: 21`; Windows x64 job also installs JDK 11 for older packaging tools) |
| Android SDK | `compileSdk 37` (minor 1), `targetSdk 37`, `minSdk 26`, build-tools 36.x — `gradle/libs.versions.toml` |
| Android NDK | `27.0.12077973` at `$ANDROID_HOME/ndk/27.0.12077973` |
| Rust | `rust-toolchain.toml` channel `beta-2026-07-15`, components clippy + rustfmt; Android targets `aarch64-linux-android`, `armv7-linux-androideabi`, `i686-linux-android`, `x86_64-linux-android`; Windows `x86_64-pc-windows-msvc`; wasm `wasm32-unknown-emscripten` (emsdk installed by Gradle) |
| Node / pnpm | Node `>=24.16.0` (`package.json`), pnpm `12.18.0`; extension pins Node via `browserExtension/.nvmrc` |
| Gradle | wrapper `./gradlew` (Gradle 9.9.3 daemon) |
| Python | 3.11+ for `scripts/*` verification (`pip install pillow` for icon tooling) |

Install SDK/NDK:

```sh
sdkmanager "ndk;27.0.12077973" "platforms;android-37" "build-tools;36.0.0"
```

## 2. Commands

### Android

```sh
export ANDROID_HOME=$HOME/android-sdk ANDROID_SDK_ROOT=$HOME/android-sdk
# Universal release APK (none flavor, signed with keyvault-release.*):
./gradlew :androidApp:assembleNoneRelease
# Debug:
./gradlew :androidApp:assembleNoneDebug
# Play-store flavor (needs androidApp/google-services.json):
./gradlew :androidApp:assemblePlayStoreRelease
```

Outputs: `androidApp/build/outputs/apk/<flavor>/<buildType>/*.apk`, R8 mapping under
`androidApp/build/outputs/mapping/**/mapping.txt`.

Signing: `AndroidApplicationDefaults` loads signing config name `keyvault-release` from
`androidApp/keyvault-release.properties` (`key_alias=keyvault`, `password_store`,
`password_key`) and `androidApp/keyvault-release.keystore` (PKCS12 RSA-4096, validity 10 000
days). QA keystore: `androidApp/keyvault-qa.keystore`. Password files are kept offline alongside
local copies, never committed.

### Desktop / Windows MSIX x64 (run on Windows)

```powershell
./gradlew :desktopApp:packageReleaseMsix -Pkeyvault.nativeCargo.cargoOffline=true
```

MSIX properties (`desktopApp/build.gradle.kts` msix block):

| Property | Default | Purpose |
| --- | --- | --- |
| `msix_publisher_display_name` | `KeyVault` | Display name |
| `msix_sideload_identity_name` / `msix_sideload_publisher` | `MahdiWafy.KeyVault` / `CN=KeyVault` | Sideload MSIX identity (must equal cert subject DN) |
| `msix_store_identity_name` / `msix_store_publisher` | from CI secrets | Store MSIX identity |
| `msix_sideload_pfx_path` / `msix_sideload_pfx_password` | — | Sign sideload MSIX (path must use `/` separators when written via `gradle.properties`) |
| `msixArchitecture` | `x64` | Target architecture (`x64` or `arm64` for local builds) |

Output dir: `desktopApp/build/compose/binaries/main-release/msix/*.msix` — expected names
`KeyVault-1.0.0-x64.msix`, `KeyVault-1.0.0-x64-store.msix`. Trust the public cert for sideload:

```powershell
certutil -addstore -f TrustedPeople .\signing\windows\keyvault-msix.cer
```

### Browser extension

```sh
cd browserExtension
pnpm i
pnpm generate:strings   # runs ./gradlew :common:generateBrowserExtensionStrings (JDK 21, ANDROID_HOME unset)
pnpm zip                # → .output/keyvault-1.0.0-chrome.zip
pnpm zip:firefox        # → .output/keyvault-1.0.0-firefox.zip
```

### Version bump fan-out

```sh
# 1. edit gradle/libs.versions.toml appVersionName / appVersionCode
# 2. regenerate fan-out files (Cargo.toml/Cargo.lock, xcode/Version.xcconfig, premium-version pin, extension inputs)
./gradlew generateAppVersions
# 3. commit gradle/libs.versions.toml + generated files
```

Current values: `1.0.0` / `1`; logical versionCode `((yy % 1000) * 500 + dayOfYear) * 10000 + 1`
→ `133650001` on 2026-12-31.

### Verification scripts

```sh
python scripts/verify_native_bundle.py android androidApp/build/outputs/apk/none/release/*.apk
python scripts/verify_native_bundle.py windows <msix-or-exe>   # or scripts/verify_windows_msix.ps1 on Windows
python -m unittest scripts.test_verify_native_bundle scripts.test_run_native_package_smoke
./gradlew :common:jvmTest --tests "*GetPurchasedImplTest*" --tests "*RelayEligibilityTest*"
```

## 3. Local-build tuning (4 vCPU / 7.3 GB RAM host)

Default `-Xmx8g` OOMs `:common:compileAndroidMain`. Use:

```sh
export ANDROID_HOME=$HOME/android-sdk ANDROID_SDK_ROOT=$HOME/android-sdk
./gradlew -Pkotlin.compiler.execution.strategy=in-process \
  "-Dorg.gradle.jvmargs=-Xmx5600m -XX:MaxMetaspaceSize=1024m -Dfile.encoding=UTF-8" \
  --max-workers=1 :androidApp:assembleNoneDebug --console=plain
```

Local pitfalls: `aws-lc-sys` bindgen needs libclang headers (`libclang-common-21-dev`, `clang`)
— missing `stddef.h` breaks `:util:crypto:cargoBuildNativeCryptoAndroid*`; install clang and
build-essential or build in CI. Clean local build ≈ 18 min; CI ubuntu runner ≈ 12–18 min.

## 4. CI — `.github/workflows/release.yml` (only workflow)

Trigger: `workflow_dispatch` on `main` (input `publish`, default `true`). Jobs:

1. `android` (ubuntu-latest) — `setup_gradle` (cache disabled) → `setup_android_ndk` →
   `setup_rust` (4 Android targets) → `prefetch_native(profile android)` → decode signing
   secrets → `build_android_licenses(None)` →
   `:androidApp:assembleNoneRelease -Pkeyvault.nativeCargo.cargoOffline=true` → verify native
   bundle → upload `android-apk` (`*.apk`, `mapping.txt`).
2. `windows` — single `windows-latest` **x64** job (ADR D7): `setup_gradle` (JDK 11 + 21) →
   `setup_rust` (`x86_64-pc-windows-msvc`) → `prefetch_native(desktop)` → `setup_protobuf` →
   `build_desktop_licenses` → write MSIX store + sideload pfX props (forward-slash path) →
   `:desktopApp:packageReleaseMsix -Pkeyvault.nativeCargo.cargoOffline=true` →
   `verify_windows_msix.ps1 -Architecture x86_64` → upload `windows-msix-x64`.
3. `extension` (ubuntu-24.04) — `setup_browser_extension` (gradle → rust → emsdk → crypto wasm →
   pnpm → `generate:strings`) → `pnpm zip` + `pnpm zip:firefox` → upload `browser-extension`
   (hidden files included).
4. `publish` (needs android, windows, extension) — downloads artifacts, reads `appVersionName`
   from `gradle/libs.versions.toml`, creates/updates GitHub Release tag `v1.0.0` titled
   `KeyVault 1.0.0`, uploads `*.apk`, both `*.msix`, both `*.zip` (`gh release upload --clobber`).

### Secrets (repository → Actions)

| Secret | Content |
| --- | --- |
| `KEYSTORE_B64` | `gzip -c androidApp/keyvault-release.keystore \| base64 -w0` |
| `KEYSTORE_PROPS_B64` | same for `keyvault-release.properties` |
| `GOOGLE_SERVICES` | gzip+base64 of `androidApp/google-services.json` (play stub, project `keyvault-local`) |
| `MSSTORE_IDENTITY_NAME` | `MahdiWafy.KeyVault` |
| `MSSTORE_PUBLISHER` | `CN=KeyVault` |
| `MSSTORE_PUBLISHER_DISPLAY_NAME` | `KeyVault` |
| `MSIX_PFX_B64` | raw base64 of `signing/windows/keyvault-msix.pfx` (`FromBase64String`, no gzip) |
| `MSIX_PFX_PASSWORD` | PFX password |
| `GOOGLE_DRIVE_DESKTOP_CLIENT_ID` / `_SECRET`, `GOOGLE_DRIVE_PICKER_API_KEY` / `_APP_ID` | optional desktop Google Drive/Picker OAuth values injected as Gradle project properties |

### Manual run

```sh
gh workflow run release.yml --repo mahdiwafy/keyvault --ref main
gh run list --repo mahdiwafy/keyvault --limit 3
gh run watch <run-id> --repo mahdiwafy/keyvault
gh release download v1.0.0 --repo mahdiwafy/keyvault
```

Release artifacts: `androidApp-none-release.apk`, `KeyVault-1.0.0-x64.msix`,
`KeyVault-1.0.0-x64-store.msix`, `keyvault-1.0.0-chrome.zip`, `keyvault-1.0.0-firefox.zip`.
