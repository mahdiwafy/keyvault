# Roadmap — concrete vertical slices

Ordered by impact × effort; each names its entry points so an agent can start without exploring.

## P0 — verify & ship 1.0.0 (immediately after first CI run)
1. **First `release.yml` run on `mahdiwafy/keyvault`** — confirm signed APK installs, matches package `com.mahdiwafy.keyvault`, version 1.0.0 (code 133650001), premium UI shows purchased state, autofill still offered, hosted-relay pairing allowed. Entry: `gh run watch`.
2. **MSIX verification on Windows** — sideload x64/arm64 after importing `signing/windows/keyvault-msix.cer`; confirm identity `MahdiWafy.KeyVault`, tile art, adaptive title bar; store-identity msix present. Entry: `.github/workflows/release.yml` job `windows`, `desktopApp/build.gradle.kts` ~L700-830.
3. **Extension e2e** — load `keyvault-1.0.0-chrome.zip` unpacked and Firefox zip via `about:debugging`; pair with desktop; verify popup/crypto wasm names (`keyvault_crypto.wasm`). Entry: `browserExtension/wxt.config.ts`, `browserExtension/scripts/test-*.ts`.
4. **Unit tests in CI** — add a fast `tests` job (or step): `:common:jvmTest --tests "*GetPurchasedImplTest*" --tests "*RelayEligibilityTest*"`. Entry: `.github/workflows/release.yml`.

## P1 — self-host surface (make the identity real)
5. **Deploy `server/web` + `server/relay` to `keyvault.mahdiwafy.my.id` / `wss://relay.keyvault.mahdiwafy.my.id`** — DNS + reverse proxy + TLS; landing pages referenced in `common/.../Urls.kt` (privacy, purchase, native-accounts, docs) must exist or links 404. Entry: `server/web`, `server/relay`, `KeyVaultRelayDefaults.kt`.
6. **Real screenshots** — capture KeyVault UI (light+dark) into `server/web/src/assets/screenshots` (replace placeholder cards; ADR D9) and `docs/assets`. Entry: files listed in `docs/REBRAND.md` §3.
7. **LICENCE/privacy content** — KeyVault privacy policy + licence page on the site (currently dead paths under `keyvault.mahdiwafy.my.id`). Entry: `server/web/src/pages` / routes.

## P2 — product polish
8. **Theme fine-tuning** — verify brand scheme contrast in real screens (settings, unlock), tune `MaterialExpressiveTheme` shapes, add AMOLED-black override on top of `brandDarkColorScheme()`. Entry: `ui/theme/BrandColorScheme.kt`, `Theme.kt`, `Expressive.kt`.
9. **App identity details** — splash screen / adaptive icon (foreground vector + monochrome layer), Windows installer icon, installer metadata (`listing/`). Entry: `androidApp/src/main/res`, `common/src/androidMain/res/mipmap-anydpi-v26`.
10. **Docs site** — publish `docs/*.md` as static site (or keep in-repo only); add feature deep-dives under `docs/features/` and link from `docs/INDEX.md` §2 table (currently empty index).
11. **Real captures for README/Releases** — banner screenshot of running app; release notes template with checksums.

## P3 — engineering hygiene
12. **Golden test for identity** — script `scripts/keyvault/check_identity.sh` failing on `grep -RInE 'artem|chepurnyi|keyguard'` outside allowlist (`docs/REBRAND.md` §4), wired into `release.yml` as job `identity-guard`. Entry: the grep in `docs/REBRAND.md` end.
13. **Fast PR workflow** — `pull_request` workflow: detekt + ktlint (`./gradlew detekt`? check modules), `:common:jvmTest` subset, extension `pnpm test:*` + `pnpm build`. Entry: `.github/workflows/`.
14. **Upstream sync playbook** — document how to cherry-pick Keyguard releases onto the token-rewritten tree (`docs/REBRAND.md` mapping scripts are archived in `~/projects/keyguard-unlock/rebrand_task/`; move copies into `scripts/keyvault/rebrand/`).
15. **Version bump automation** — `./gradlew generateAppVersions` output diff check in CI + release notes appended to `CHANGELOG.md`.

## P4 — features (domain verticals, start here once P0-P1 done)
16. **Watchtower improvements** — breach check polish, duplicate merge UX. Entry: `common/.../feature/watchtower*`, `provider` breach APIs.
17. **Passkey hygiene** — WebAuthn asset-link verification helpers, hybrid transport diagnostics. Entry: `util/webauthn`, `feature/passkey-hybrid-android`.
18. **P2P sync UX** — relay-less sync via WebRTC for native accounts. Entry: `feature/p2p-sync`, `feature/p2p-webrtc`, `util/webrtc`, `util/fido-hybrid`.
19. **Server-side premium parity** — if hosted relay should enforce anything, implement in `server/relay` (client currently always sends `PURCHASED` from the app; extension inherits host). Entry: `RelayEligibility.kt`, `server/relay`.

## Known gaps / gotchas
- `wiki/` and `localization/*.json` contain token-rewritten upstream prose (cosmetic).
- `crowdin.yml` now points at `keyvault` project slug — replace with own Crowdin project or drop the file.
- Generated `xcode/` project files reference `Version.xcconfig` (`MARKETING_VERSION = 1.0.0`); if you bump version run `./gradlew generateAppVersions` instead of hand-editing.
- `google-services.json` in repo is a `keyvault-local` stub; real Play flavor needs a real Firebase project file in the `GOOGLE_SERVICES` secret.
