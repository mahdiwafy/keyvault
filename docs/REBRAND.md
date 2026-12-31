# Rebrand reference — upstream Keyguard 4.0.0 → KeyVault 1.0.0

Base: `https://github.com/AChep/keyguard-app` commit `04285ae5`, imported into `/home/mahdiwafy/apps/keyvault` (no upstream git history), one initial commit "KeyVault 1.0.0 — rebrand base".

## 1. Literal mapping (applied repo-wide by scripts)

| Upstream | KeyVault |
| --- | --- |
| `com.artemchep.keyguard` (package, namespace, dirs, gradle plugin ids) | `com.mahdiwafy.keyvault` |
| `Keyguard` / `keyguard-app` (product name, window titles, labels) | `KeyVault` |
| `keyguard` (lowercase identifiers: resource prefixes `ic_keyguard*`, `keyguard-release.keystore/.properties`, `keyguard-qa.keystore`, `keyguard-release` signing name, gradle property prefix `keyguard.nativeCargo.*`, project name in settings.gradle, artifact names, wasm `keyguard_crypto.*`, npm package name) | `keyvault` (`ic_keyvault*`, `keyvault-release.*`, `keyvault-qa.keystore`, `keyvault.nativeCargo.*`, `keyvault_crypto.*`) |
| `artemchep.com` / `www.artemchep.com` | `mahdiwafy.my.id` / `www.mahdiwafy.my.id` |
| `keyguard.dev` (+ subdomains `relay.`, `licence.`, `app.`, `docs.` paths) | `keyvault.mahdiwafy.my.id` (relay: `relay.keyvault.mahdiwafy.my.id`) |
| `browser@keyguard.dev`, `keyguard@keyguard.dev`, other `*@keyguard.dev` mailboxes | `keyvault@mahdiwafy.my.id` (extension Firefox id `keyvault@mahdiwafy.my.id` in `browserExtension/wxt.config.ts:14`) |
| `Artem Chepurnyi` / `artem` author metadata, GitHub `AChep`, Mastodon `@artem`, Instagram `artem` | `Wafy` / `mahdiwafy` (`AboutTeamCatalog.kt`; GitHub `https://github.com/mahdiwafy/`, Mastodon `@mahdiwafy@mastodon.social` → `https://mastodon.social/@mahdiwafy`, Instagram `mahdiwafy`) |
| gradle property/jvm arg prefixes `keyguard.*` | `keyvault.*` (e.g. `-Pkeyguard.nativeCargo.cargoOffline=true` → `-Pkeyvault.nativeCargo.cargoOffline=true`) |
| `Keyguard`-named Kotlin classes referencing brand (e.g. `KeyguardTheme`, `getKeyguard*`, `keyguardReleaseSigning`, `configureKeyguardApplication`, `wameow`? no) | `KeyVault*`/`keyvault*` equivalents via token rewrite |
| version `4.0.0` / code `7` | `1.0.0` / `1` (logical code formula → `133650001`) |
| keystore `keyguard-release.keystore` alias `keyguard`, subject CN=Keyguard… | `keyvault-release.keystore` alias `keyvault`, subject `CN=KeyVault, OU=Personal, O=Wafy, L=Surabaya, ST=Jawa Timur, C=ID` |
| MSIX sideload identity `ArtemChepurnyi.Keyguard` (upstream defaults) + unsigned/upstream pfx | `MahdiWafy.KeyVault`, publisher `CN=KeyVault`; store identity via CI secrets (`MSSTORE_*`); self-signed PFX + public `.cer` |
| `keyguard-{version}-{browser}.zip` extension artifacts | `keyvault-1.0.0-chrome.zip` / `-firefox.zip` |
| versioned cargo crate names `keyguard-*` (util crates) | `keyvault-*` (`Cargo.toml`/`Cargo.lock`/`build.rs` links, Kotlin JNI symbols, `.so` names) |

## 2. Transform tooling (archived scripts, rerunnable)

Location: `~/projects/keyguard-unlock/rebrand_task/` — `rebrand_transform.py` (file/dir renames), `content_transform.py` (literal + domain/package replacements, skips binaries, respects the exception list below), `scrub_identity.py` / `scrub2.py` (author identity scrub), `gen_assets.py` (first-pass icons). Copies of the asset generators now live in-repo: `scripts/keyvault/gen_icons.py`, `scripts/keyvault/theme-scheme.mjs`.

Known pitfalls handled: crash on directory paths named like files (`.claude/skills/autofill-sites`), `pnpm-lock.yaml` workspace links, Kotlin package-directory moves (must move files, not only rewrite `package` lines), gradle plugin marker ids in `buildPlugins/build.gradle.kts` + consuming `libs.versions.toml`, Compose resource names (`Res.string.*`, `Res.drawable.ic_keyvault`), JNI `System.loadLibrary` names, Rust `links = "keyguard-…"` attributes, `-P` property prefixes in `.github` actions & workflows, `xcode` pbxproj generated references, `Cargo.lock` checksum-free workspace members.

## 3. Hand-authored changes (not mechanical)

| File | What changed |
| --- | --- |
| `common/src/{androidMain,desktopMain}/.../core/session/PlatformApplicationModule.kt` | `withoutPurchase = Premium.PURCHASED` (unlock, rebrand-independent — see DECISIONS D3) |
| `common/src/commonMain/.../ui/theme/BrandColorScheme.kt` (new) + `ui/theme/Theme.kt` + `common/src/{androidMain,desktopMain}/.../ui/theme/Theme.kt` | brand colour scheme replaces system-dynamic default (DESIGN.md §2-3) |
| `common/.../feature/team/AboutTeamCatalog.kt` | single team member Wafy + socials |
| `common/src/androidMain/res/values{,-v31}/colors.xml` | adaptive launcher background brand blue |
| `gradle/libs.versions.toml` | version 1.0.0 / code 1 |
| `Cargo.toml`, `Cargo.lock` (workspace members), `xcode/Version.xcconfig` | version fan-out 1.0.0 |
| `androidApp/keyvault-release.{keystore,properties}` (new), `androidApp/keyvault-qa.keystore` (renamed), `androidApp/google-services.json` (stub, project `keyvault-local`) | signing + play flavor stub |
| `signing/windows/keyvault-msix.cer` + `README.md` (new) | MSIX self-signed cert |
| all raster icons + website screenshots + promo art | regenerated from logo (`scripts/keyvault/gen_icons.py`) |
| `.github/workflows/release.yml` (new, only workflow) | unified release pipeline; `.github/workflows/*` upstream files removed, `.github/actions/*` kept and re-pointed by the token rewrite |
| `README.md`, `AGENTS.md`, `CLAUDE.md`, `SECURITY.md`, `CHANGELOG.md`, `NOTICE`, `docs/*` | rewritten for KeyVault |
| `screenshots/` | removed (upstream-branded captures) |
| `server/web/src/assets/screenshots/*.png` | replaced with branded placeholder cards (replace with real captures later) |
| `localization/` JSON, `wiki/`, `listing/` text | passed through token rewrite (upstream wording may remain in descriptive prose — acceptable; fix opportunistically) |

## 4. Deliberately preserved upstream references (do not "fix" blindly)

- `LICENSE` — MIT copyright line of Artem Chepurnyi (required notice; KeyVault copyright added in `NOTICE`).
- `localization_contributors.json` — translator names/credits (factual attribution).
- `common/.../util/…/public_suffix_list.txt` (generated data; comment header).
- `thirdParty/` third-party licence files, `listing/` F-Droid anti-feature ids, `crowdin.yml` project slug if it must keep pointing at the upstream Crowdin project (currently rewritten — replace with own project when localisation is set up).
- Any third-party brand logos (`ic_logo_bitwarden.png`, `ic_logo_keepass.png`, email-relay provider logos, `ic_logo_chromium/firefox/...`) — these are other products' marks, not Keyguard's.
- `browserExtension/public/toolbar/*.png` state glyphs (generic glyph shapes).
- `gradle/libs.versions.toml` dependency versions.
- Android framework symbols: `android.app.KeyguardManager`, `isKeyguardLocked` (file `feature/autofill-keyboard-android/.../AutofillKeyboardWindow.kt`). Never rewrite SDK class/property names.
- Kotlin import `com.artemchep.bindin.bindBlock` (from the bindin jar; files `common/src/androidMain/.../android/BaseApp.kt`, `androidApp/src/main/java/com/mahdiwafy/keyvault/Main.kt`) — the jar's own package is not rebranded.
- External JitPack artifact `com.github.AChep:bindin:1.4.0` (alias `achep-bindin`, `settings.gradle` `includeGroup 'com.github.AChep'`) — upstream author's published library; the token rewrite must NOT change these coordinates (only the comment URL may say `AChep/bindin`). Same rule for any future `com.github.AChep:*` or JitPack coordinate that actually exists upstream.

Verify nothing else is left:

```sh
cd ~/apps/keyvault && grep -rInE 'artem|chepurnyi|keyguard' --exclude-dir=.git --exclude-dir=build --exclude-dir=node_modules . | grep -viE 'LICENSE|localization_contributors|public_suffix|NOTICE|docs/(REBRAND|DECISIONS|INDEX|ARCHITECTURE|BUILDING)|AGENTS|CHANGELOG|wiki/|thirdParty/' | head -50
```

(Expect only the intentionally listed files; anything else is a regression.)
