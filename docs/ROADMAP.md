# Roadmap — concrete vertical slices

Ordered by impact × effort; each item names its entry points.

## P0 — verify and ship 1.0.0

1. **Green release run** — confirm signed APK installs (package `com.mahdiwafy.keyvault`, version
   1.0.0 / code 133650001), premium UI shows purchased state, autofill offered, hosted-relay
   pairing allowed. Entry: `gh run watch <id> --repo mahdiwafy/keyvault`.
2. **Windows MSIX x64 smoke test** — import `signing/windows/keyvault-msix.cer` into Trusted
   People, install `KeyVault-1.0.0-x64.msix`, verify identity `MahdiWafy.KeyVault`, tile art,
   adaptive title bar, browser host pairing. Entry: `.github/workflows/release.yml` job
   `windows`; `desktopApp/build.gradle.kts` msix block.
3. **Extension e2e** — load `keyvault-1.0.0-chrome.zip` unpacked and Firefox zip via
   `about:debugging`; pair with desktop; verify popup/crypto wasm names. Entry:
   `browserExtension/wxt.config.ts`, `browserExtension/scripts/test-*.ts`.
4. **Unit tests in CI** — add a `tests` job/step:
   `:common:jvmTest --tests "*GetPurchasedImplTest*" --tests "*RelayEligibilityTest*"`. Entry:
   `.github/workflows/release.yml`.

## P1 — self-hosted surface live

5. **Deploy `server/web` + `server/relay`** to `keyvault.mahdiwafy.my.id` and
   `wss://relay.keyvault.mahdiwafy.my.id` (DNS, reverse proxy, TLS) so `/privacy/`, `/purchase/`,
   `/native-accounts/`, `/docs/…` resolve. Entry: `server/web`, `server/relay`,
   `KeyVaultRelayDefaults.kt`.
6. **Real screenshots** — capture KeyVault UI light+dark into
   `server/web/src/assets/screenshots` (replace placeholders, ADR D12) and `docs/assets`. Entry:
   `scripts/keyvault/gen_icons.py` placeholder list.
7. **Site legal pages** — publish privacy policy and licence page content under
   `server/web/src/pages`.

## P2 — product polish

8. **Theme tuning** — verify contrast on real screens; tune shapes in `MaterialExpressiveTheme`;
   add AMOLED-black override on `brandDarkColorScheme()`. Entry:
   `ui/theme/BrandColorScheme.kt`, `Theme.kt`, `Expressive.kt`.
9. **Launcher/installer metadata** — verify adaptive icon foreground/monochrome layers, Windows
   installer metadata, listing copy. Entry: `androidApp/src/main/res`,
   `common/src/androidMain/res/mipmap-anydpi-v26`, `listing/`.
10. **Docs site** — publish `docs/*.md` as a static site or keep in-repo only; add feature
    deep-dives under `docs/features/` and link them from `docs/INDEX.md` §2.
11. **README/Release captures** — banner screenshot of running app; release notes with checksums.

## P3 — engineering hygiene

12. **Identity guard check** — script `scripts/keyvault/check_identity.sh` scanning for
    non-allowlisted legacy-namespace tokens (outside Android SDK symbols, external URLs,
    old emails), wired into `release.yml` as job `identity-guard`. Entry: allowlist in
    `docs/DECISIONS.md` D9.
13. **Pull-request workflow** — `pull_request` workflow: detekt + ktlint, `:common:jvmTest`
    subset, extension `pnpm test:*` + `pnpm build`. Entry: `.github/workflows/`.
14. **Version bump automation** — `./gradlew generateAppVersions` diff check in CI; release
    notes appended to `CHANGELOG.md`.
15. **Golden release notes script** — extend `scripts/get_release_changelog_summary.py` tests to
    KeyVault's own PR/commit prefixes.

## P4 — feature verticals

16. **Watchtower improvements** — breach check polish, duplicate merge UX. Entry:
    `common/.../feature/watchtower*`, provider breach APIs.
17. **Passkey hygiene** — WebAuthn asset-link verification helpers, hybrid transport
    diagnostics. Entry: `util/webauthn`, `feature/passkey-hybrid-android`.
18. **P2P sync UX** — relay-less sync via WebRTC for native accounts. Entry: `feature/p2p-sync`,
    `feature/p2p-webrtc`, `util/webrtc`, `util/fido-hybrid`.
19. **Server-side relay policy** — optional enforcement in `server/relay` if hosted relay should
    gate device count; client currently always reports `PURCHASED` (ADR D2). Entry:
    `RelayEligibility.kt`, `server/relay`.

## Known gaps / gotchas

- `wiki/` and `localization/*.json` prose is generic product text and may be polished; JSON
  strings are generated from `localization/*.json` sources.
- `google-services.json` in the repo is a local stub (`keyvault-local`); the Play flavor needs a
  real Firebase project file in the `GOOGLE_SERVICES` secret.
- `localization_contributors.json` is an empty list until KeyVault Crowdin translators exist;
  set `CROWDIN_PROJECT_ID`/API key and run `.github/update_localization_contributors.py`.
- Xcode project files read `xcode/Version.xcconfig` (`MARKETING_VERSION = 1.0.0`); bump via
  `./gradlew generateAppVersions`.
- `desktopApp` can still build other MSIX architectures locally (`-PmsixArchitecture=arm64`);
  CI publishes x64 only (ADR D7).
