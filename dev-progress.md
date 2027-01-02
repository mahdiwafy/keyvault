# KeyVault dev progress

> Single progress log for this repo — update it with every change so anyone can continue.
> Read `docs/INDEX.md` first for the project map.

## Product direction (decided 2026-12-31)

KeyVault is refocused as a **simple, user-friendly alternative client/companion app for
Bitwarden/Vaultwarden only**. No local vault: the one supported way to add an account is
signing in to Bitwarden cloud or a self-hosted Vaultwarden server. Advanced tools
(SSH/GPG agents, CLI, YubiKey, Watchtower) stay available but are not the headline.

## Provider audit (2026-12-31)

- `provider/bitwarden` (~2.9 MB): the supported provider going forward.
- `provider/nativeaccount` (~1.7 MB, referenced by ~499 files) and `provider/keyvault`
  (~924 KB, relay/P2P): legacy, hidden from UI in phase 1, deleted in phase 2.
- KeePass KDBX references spread across ~209 files: legacy, same treatment.

## Phase 1 — product surface (done, 2026-12-31)

- [x] Add-account UI offers only Bitwarden. Central gate: `addableAccountTypes()` in
  `common/src/commonMain/kotlin/com/mahdiwafy/keyvault/feature/home/settings/accounts/model/AccountType.kt`
  now returns only `AccountType.BITWARDEN`. Every add-account list (vault empty state,
  quick search, Sends, Settings > Accounts) goes through `addableAccountOptions()`, so
  KeePass KDBX, KeyVault native (private/shared vault) and relay pairing disappear from
  the UI in one place. Provider code is untouched; accounts added by older versions keep
  working. Known leftover entry point: Android companion auth can still route to a KeePass
  login (`CompanionAuthActivity.kt`) — remove in phase 2.
- [x] Onboarding copy: empty-state title now says to sign in to a Bitwarden/Vaultwarden
  server; Bitwarden option description mentions Vaultwarden. Base `values/strings.xml`
  only — translations are stale and need a localization pass.
- [x] `AddAccountOptionsTest` updated to expect only Bitwarden on every platform.
- [x] Positioning rewritten: `README.md`, `docs/FEATURES.md` (legacy providers marked
  "legacy, not offered"), landing `server/web/src/consts.ts`.
- [ ] Advanced settings regrouping under an "Advanced" label: not done in phase 1
  (settings structure not yet audited for a low-risk regroup; do it with phase 2 UI work).
- [x] Build verification: GitHub Actions release workflow run `52949687263`
  (`publish=false`) finished **success**: Android APK, Windows MSIX and browser extension
  jobs all green, publish skipped as intended. (First attempt: extension job failed on a
  Maven Central HTTP 429 while resolving Gradle plugins — infrastructure, unrelated to
  this change; rerunning the failed job passed.)
- Commits: `a65967a4` (phase 1 changes), `1eee23bb` (progress log moved to repo root as
  `dev-progress.md`, the single progress file), plus the docs-only commit recording the
  final run status.

### Decisions and why

- Hide, do not delete, the KeePass/native/relay providers in phase 1: they are referenced
  by hundreds of files, and deleting them in one go risks breaking the just-green release
  build. Deletion is phase 2, one provider at a time, CI green after each step.
- Gate at `addableAccountTypes()` instead of editing each screen: it is the single source
  every add-account list reads, so no entry point can offer a removed provider by accident.

## First-run sign-in (2026-12-31, owner feedback)

Owner screenshot showed the first screen was still "Keyguard — Create an encrypted
vault where the local data will be stored" with an app-password field. Fixed:

- [x] First-run screen is now the Bitwarden/Vaultwarden sign-in: server chooser
  "Bitwarden (bitwarden.com)" vs "Self-hosted (Vaultwarden)" (server URL field
  shown for self-hosted), email, master password, optional biometric unlock.
  No local-vault creation step is shown.
- [x] Architecture note: accounts are stored encrypted under the local vault's
  master key, so a local vault must exist before login can store the account.
  It is now created transparently with the same master password the user typed
  for the server; `PendingFirstLogin` hands the entered sign-in to the main
  screen, which opens `BitwardenLoginRoute` prefilled with `autoSubmit=true`.
  Existing installs/accounts are untouched (unlock flow unchanged).
- [x] Brand: `keyvaultSpan()` appended "guard" — now "KeyVault" everywhere it is
  used (setup, search, two-pane, wear). Launcher app name was already KeyVault.
- [x] Verified on device (A51, 2026-12-31 22:05): it did NOT auto-bind.
  Root cause, proven from code: `ManualAppScreenOnMain` queued
  `NavigateToRoute(BitwardenLoginRoute)` on the `LocalNavigationController`
  visible at `AppScreen` level. That is the root controller from
  `BaseActivity`, whose handler only handles external intents
  (browser/phone/share/...); `NavigateToRoute` fell through to the default
  no-op controller (`NavigationController.kt`). The home router that owns
  the main back stack is installed inside `HomeScreen`, below `AppScreen`,
  so the intent never reached it and the user landed on an empty vault.
  Lesson: queue navigation only from inside the router that owns the stack.
- Owner then asked to remove the onboarding screen entirely and go straight
  to the real login. Done: `SetupScreen`/`SetupRoute` deleted; a fresh
  install (`VaultState.Create`) opens the real Bitwarden/Vaultwarden login
  form directly (`FirstRunLoginRoute`). Submitting it runs
  `FirstRunAddAccount`, which stashes the entered sign-in and creates the
  local vault transparently with the same master password (accounts are
  stored encrypted under the local master key, so the vault must exist
  before the account can be saved; the real `AddAccount` is session-scoped).
  `HomeScreen` then consumes `PendingFirstLogin` from inside the home
  router and opens the real login prefilled with `autoSubmit=true`, which
  binds the account (2FA handled there; SSO is hidden on the first-run form
  because it needs a router, and stays available in add-account).
  A failed vault creation clears the stash and the login form shows the
  error. Existing installs/accounts untouched. `SetupState`/
  `SetupStateProducer` remain only for the Wear create-vault flow.
  `FirstRunAddAccountTest` covers stash-on-submit and clear-on-failure.
- Build verification: run 52965473497 (publish=false) success — Android APK, Windows MSIX, browser extension green, publish skipped. Commits b0583e74 (first-run sign-in + brand) and 3cf78700 (combine arity fix; first run 52961815247 failed compile on that and was cancelled).

## Phase 2 — code removal (next, concrete steps)

1. Remove the Android companion KeePass entry point (`CompanionAuthActivity.kt`,
   `CompanionAuthProviderKeePass.kt`).
2. Delete the KeePass provider: `feature/auth/keepass`, KDBX account plumbing
   (`AddKeePassAccountImpl`), then `util/kdbx` if unused. Keep KeePass *import* if it is
   separate from account support. CI green, then continue.
3. Delete the native account + relay: `provider/nativeaccount`, `provider/keyvault`,
   `feature/auth/nativeaccount`, P2P sync features, `server/relay`, `server/bw`,
   landing native-account pages. CI green after each chunk.
4. Regroup advanced settings (SSH/GPG/CLI/YubiKey/Watchtower) under "Advanced".
5. Localization pass for changed strings; remove now-unused add-account strings.
6. Update `docs/INDEX.md` identity card (relay/domain rows) and `docs/ROADMAP.md`
   (P1 self-hosted relay items become obsolete) once the code is gone.

## History

- 2026-12-31: Release v1.0.0 published (run 52927213981, all jobs green) after removing
  leftover `BillingManager` DI registrations and fixing the release APK artifact path
  (commit `4f2d3de3`). APK installed on both owner phones.
- 2026-12-31: Paywall/entitlement subsystem removed (commits `8dc50e32`, `3dd8b26e`,
  `0bab4420`); every feature unconditional.

## Fast iteration build workflow (2026-12-31)

- Release run `52992880239` (publish=false, commit `a355de89`) verified
  green: Android APK 46m25s, Windows MSIX 46m15s, browser extension
  6m53s, publish skipped.
- New `.github/workflows/fast-build.yml` ("Fast build", workflow_dispatch
  only): the same Android (release none APK, same signing) and Windows
  (MSIX x64) jobs as Release, in parallel, but with Gradle caching
  enabled (`cache: write`, groups `android`/`desktop`; Release keeps
  cache disabled against cache poisoning and is untouched), and without
  the browser-extension and publish jobs. Artifacts: `android-apk`,
  `windows-msix-x64`.
- Use it for iteration: `gh workflow run fast-build.yml --ref main`, then
  download artifacts from the run. Release stays for publish and
  cross-platform verification.
- First fast run 52999981736 (commit 1a501be3) green, cold cache:
  Android 36m32s, Windows 31m50s, wall 36m39s, vs Release run
  52992880239 Android 46m25s / Windows 46m15s. This run wrote the
  Gradle caches (android/desktop groups), so later iteration runs
  should be faster still; measure again on the next iteration.

## Pill navbar + stronger Material 3 Expressive (2027-01-01)

Owner verified the no-onboarding first run on the A51, then asked for a
pill-shaped navbar and a more strongly felt Material 3 Expressive.

Audit: the theme already used MaterialExpressiveTheme, but with default
shapes/typography/motion tokens, and the bottom bar was a full-width
transparent ShortNavigationBar. The expressive setting (default on)
only gated card rows/gutters.

- [x] Floating pill bottom navigation (HomeScreen.kt): the
  ShortNavigationBar now sits in a fully rounded Surface
  (RoundedCornerShape percent=50, 16dp side margins, 12dp bottom
  margin above the gesture inset, surfaceContainerHigh, tonal 3dp +
  shadow 6dp). Same destinations/badges/labels (labels 10sp -> 11sp);
  selected destination gets a filled primaryContainer capsule
  indicator. The measured bar height includes the margins, so content
  bottom padding stays correct. Desktop rail and Wear untouched.
- [x] Expressive theme tokens (ui/theme/Theme.kt), gated by the
  existing expressive setting: shape scale 8/12/18/28/36dp (was the
  4/8/12/16/28 defaults, so cards/rows/dialogs/sheets read rounder
  everywhere), emphasized typography (display/headline bold,
  title/label semibold), explicit MotionScheme.expressive() springs
  (standard scheme when expressive is off).
- [x] Row surfaces: grouped-row inner corners 4dp -> 8dp
  (FlatSurface.kt), expressive row vertical padding 10dp -> 12dp
  (FlatItem.kt), extended FAB corner 20dp (Scaffold.kt).
- Login/onboarding flow untouched. No new tests: visual/token change,
  no logic; local unit tests still blocked on the server by the missing
  rustc (see above), so CI compile is the verification.

### Build timing analysis (run 53011121585, failed compile)

Owner: "Build nya sama aja lama". Per-step timing of this run
(Android 25m22s total, Windows 27m06s, both failed in Build on a
navbar colors() overload ambiguity, fixed positionally after):
setup+checkout+toolchains ~2m29s Android / ~2m41s Windows, Build step
22m30s Android / 23m47s Windows, cache save (post setup_gradle) 21s /
32s, everything else seconds. Cache restore hit (gradle-home,
build-cache, dependencies all restored in the 34s/42s setup_gradle
step); configuration cache, build cache and parallel execution are
already on in gradle.properties. So ~88% of the wall time is the
Kotlin Multiplatform release compile itself (common module is huge;
a commonMain change recompiles it per platform), and the first fast
run at 36m39s vs this 27m12s wall already shows the warm cache
working. Cutting compile further without a downgrade (debug variant,
no R8) is not available; the zero-downgrade lever is not building a
platform you do not need: fast-build now takes a platform input
(both/android/windows, default both), e.g.
gh workflow run fast-build.yml --ref main -f platform=android.
- Pill/expressive verification: fast-build run 53015405245
  (platform=android, commit 9eb64bf0) success, Android 41m06s,
  Windows skipped by the new input. Honest timing: setup ~2m,
  Build step 38m22s (Gradle BUILD SUCCESSFUL in 38m21s;
  compileAndroidMain starts ~20m into the build after the other
  modules, R8 minify alone ~9.5m at the end), cache save 31s.
  That is slower than the 36m39s cold-cache first fast run wall
  time (which was bounded by Windows) — runner variance plus a
  full commonMain recompile + R8. The platform input saves waiting
  for the other platform, not the compile itself; there is no
  zero-downgrade way around the KMP release compile + R8 on
  GitHub-hosted runners. Windows compile of the same common code
  was not re-run after the colors fix (Android proved it); run
  platform=both before the next publish.

### arm64-v8a only for daily fast-build (2027-01-01)

Owner decision (2027-01-01, clarified): development as a whole is
arm64-v8a-first for now (both owner phones are arm64). Universal
(multi-ABI) support is deferred and will only be developed again
after the product target is reached; do not spend effort on other
ABIs until then. Daily Android builds therefore target arm64-v8a. Universal APK was 103 MB, of which native crypto
for armeabi-v7a/x86/x86_64 was ~29 MB. Implementation is opt-in via
-Pkeyvault.androidAbis=arm64-v8a: androidApp applies it as
ndk.abiFilters and RustMultiplatformLibraryPlugin builds only the
matching Rust targets, so packaging and native compile both shrink.
fast-build passes the property, installs only the aarch64 Rust target,
and verifies with --expected-abi arm64-v8a. Expected APK ~74 MB.
Release workflow is unchanged for now and still publishes the
universal 4-ABI APK (property unset = all ABIs), but universal is a
later stage, not a current development focus. Same release signing and
artifact name, so install -r over existing installs keeps working.
- Verified: fast-build run 53111278630 (platform=android, commit
  971c3d9c) success in 20m58s wall (Build step 17m16s), vs 41m06s
  for the previous universal Android-only run. Verify step confirms
  only lib/arm64-v8a native libraries in the APK. Artifact
  android-apk zip is 54,836,558 bytes (~52 MiB, APK + mapping,
  compressed); universal APK alone was 103 MB.

### Feature audit: remove vs missing vs flow (2027-01-01)

Audit only, no code changed. Evidence: docs/FEATURES.md + module/grep
inventory. Official-Bitwarden comparison is external reference knowledge.

Remove candidates (not Bitwarden-client core), biggest first:
- KeePass/KDBX provider + util/kdbx (194 kt) + Google Drive/WebDAV/S3
  vault sources (util/googledrive, webdav, s3): already hidden from
  add-account; removal is phase 2 step 1. Medium risk: shared vault
  model/attachments code paths.
- Native account (provider/nativeaccount 98 kt) + KeyVault relay/P2P
  (provider/keyvault 78 kt, util/webrtc, server/relay, server/bw):
  hidden already; high dependency surface (~499 files referenced
  nativeaccount at phase-1 audit), remove stepwise after KeePass.
- SSH/GPG agents + CLI (feature/sshagent, gpgagent, cliagent,
  androidSshAgent/GpgAgent, desktopCli/Agents, GPG tools nav item):
  not in official mobile client; low-medium risk, keep SSH *key items*
  (official Bitwarden has them), drop agent plumbing.
- Wear OS (wearApp 171 kt), Apple (appleApp 300 kt + appleUi/autofill):
  not compiled into Android APK, only repo/CI weight; hide/defer, low
  risk to Android. Browser extension (422 files) likewise separate
  surface; keep or defer by product call, it does not slow APK builds.
- Email alias relays (218 files mention relays), age (util/age),
  planeta, justdeleteme/justgetdata, secretscan/emailleak/websiteleak:
  extras beyond official client; hide first, remove later. YubiKey
  challenge-response: keep (2FA-adjacent), it is small (13 kt).
- Keep, core: util/crypto, fido2/webauthn/fido-hybrid (passkey),
  signalr (live sync), zxcvbn, watchtower (= official vault health
  reports), HIBP, TOTP, autofill, attachments, Send, generator+history.

Missing/partial vs official Bitwarden client:
- Emergency Access: absent (0 files) — biggest official gap; needs
  server API + key wrapping, medium-large work.
- Login with device / device approval (auth requests): partial —
  authrequest feature exists (87 files) but no clear login-with-device
  entry in the Bitwarden login flow; verify against Vaultwarden.
- PIN unlock: absent as its own unlock method (only device-credential
  fallback wording); official client has PIN unlock. Small-medium.
- Account switching: multiple accounts exist, switch UX is account-list
  based (1 SwitchAccount hit) vs official quick switcher; polish item.
- Present already (grep-verified): Send text/file, generator + history,
  watchtower health reports, HIBP breach check, organizations/
  collections/folders/favorites, attachments, custom fields, password
  history, biometric unlock, autofill, passkey provider, TOTP,
  import/export (many formats), 2FA incl. Duo + FIDO2/WebAuthn, SSO,
  equivalent domains + URI match rules, clipboard clearing,
  FLAG_SECURE screen protection, SSH key items.

Flow audit vs official client:
- First run: now direct Bitwarden login (verified on device). Official
  also offers create-account + login-with-device on first screen;
  KeyVault login form still carries region/server-discovery/certificate/
  custom-header options (self-hosted power options) — collapse under
  one "self-hosted / advanced" expander.
- Unlock: master password + biometric present; PIN unlock missing;
  lock timeout/screen-off present (VaultSessionLocker). Official parity
  needs PIN + clearer lock-vs-logout distinction.
- Main nav: vault/sends/generator/watchtower/settings + GPG tools —
  GPG tools in primary nav is Keyguard heritage; official is
  vault/generator/send/settings. Drop GPG from nav (or with agents).
- Add/edit item, autofill, passkey create/get, TOTP: present and core;
  autofill/passkey flows are Credential Manager based like official.
- Sync: SignalR live + REST fallback, sync status model with pending
  count (DSyncStatus), offline queue via sync engine; surface pending/
  conflict state more visibly like official sync indicator.
- Settings: 20+ categories incl. cli/ssh/gpg/browser/developer/debug/
  experimental/subscriptions — Keyguard multi-provider heritage;
  regroup to official-like account/security/autofill/appearance/about,
  advanced collapsed. Subscriptions category is dead weight post-paywall.
- Import/export present (more formats than official); emergency access
  flow absent entirely (see above).

Priority: (1) remove KeePass stack, (2) nav/settings simplification
(GPG tools out, settings regroup), (3) PIN unlock + login-with-device
verification, (4) native/relay stepwise removal, (5) Emergency Access.

## Phase 2 step 1 done: KeePass/KDBX stack removed (2027-01-01)

- KeePass/KDBX provider, util/kdbx, Google Drive/WebDAV/S3 vault sources,
  companion entry points and related UI/settings/import paths removed in
  staged commits cea0f813..bb784715 plus final cleanup. Old persisted
  KeePass account records are dropped gracefully (unknown token
  discriminator skipped) instead of crashing.
- Verified: fast-build run 53125776296 (platform=android) success in
  24m39s, artifact android-apk 54,836,326 bytes — practically the same
  size as before removal (54,836,558); R8 was already stripping most of
  the dead KeePass code from the release APK. The win is source/build
  surface, not APK size.
- Honest note: this removal was initially delegated by the previous
  worker to a remote Claude process on the home server for ~3 hours.
  The user objected; that process was killed and the remaining cleanup
  and verification were finished directly. Do not delegate KeyVault work
  to Claude/Hermes/external agents again.
- Remaining phase 2: native account + relay stepwise removal, nav/
  settings simplification (GPG tools + email-alias items pending user
  clarification — do not touch yet), PIN unlock, login-with-device
  verification, Emergency Access.
- Correction: run 53125776296 above was actually the pre-removal commit
  4b2d57ab, not proof of removal. The removal initially did not compile;
  compile errors were fixed directly (icon rename KeePassIcon ->
  VaultEntryIcon, companion/export/import/account cleanup, small
  WebDAV/S3/remote-picker KeePass-mode helpers retained for backup
  locations). Final verification: fast-build run 53143409893
  (platform=android) success in 19m15s.

## Phase 2 step 2 (partial): native account + relay removal, safe point (2027-01-01)

Branch `kv2-native`, staged commits on top of `5f1c1d36`:

- `de0fc194` Remove native relay and bw servers: `server/relay/` and
  `server/bw/` deleted (84 files), relay dropped from the Cargo
  workspace `exclude` list.
- `20946355` Remove WebRTC P2P transport stack: `util/webrtc/`,
  `feature/p2p-webrtc/`, `integration/p2pE2eTest/` deleted; settings,
  Cargo workspace member + `webrtc` workspace dependency, Android/
  Apple/Desktop Gradle deps and native-bundle smoke probes removed.
  App roots now bind `KeyVaultTransportFactory.RelayOnly` (the same
  binding Wear OS already used), so the remaining relay transport
  still compiles against the same factory interface.
- `d7097b56` Remove native vaults from add-account options:
  `AddAccountOption` now has only `BITWARDEN` (private/shared vault
  entries, `nativeType`, and the vaults-sync note under the list are
  gone; `groups()` returns the single group). This also fixes
  `AddAccountOptionsTest`, which still referenced the removed
  KeePass option and did not compile.
- `a239517f` Drop accounts of removed providers gracefully on load:
  new `UnknownServiceToken` sentinel + `defaultDeserializer` in
  `ApplicationJson`, so a persisted account whose discriminator is
  not registered (e.g. `"keepass"` from before the KeePass removal,
  and `"native"` once the native token is deleted) decodes as
  unknown and is skipped (`TokenMapping` returns null, `GetAccounts`
  already `mapNotNull`s, sync/notifications/settings are no-ops)
  instead of throwing during the SQLDelight column decode and
  crashing the vault load. Note: the previous KeePass removal
  claimed this behaviour in a comment, but no default deserializer
  was registered, so an old KeePass row would still have thrown;
  that is fixed now and covered in `ApplicationJsonTest` (its
  KeePass-token tests, which referenced the deleted `KeePassToken`
  class, were replaced with the unknown-drop test).
- `e8365739` Remove relay compose download endpoint:
  `server/web/src/pages/relay/compose.yaml.ts` imported the deleted
  `server/relay/docker-compose.yml`, so the web build would break.
- `6978368b` Keep Vaultwarden E2E env with the Bitwarden E2E tests:
  `server/bw/vaultwarden/vaultwarden.env` was the single source for
  the Bitwarden E2E Testcontainers settings; it now lives at
  `integration/bitwardenE2eTest/vaultwarden.env` and
  `VaultwardenContainer` reads it from there. Bitwarden/Vaultwarden
  E2E is core and must not lose its server settings.

Diff vs `5f1c1d36` at this point: 168 files changed, 76 insertions,
35,989 deletions.

### Why stop here (safe point)

The remaining native/relay code is not separable chunk-by-chunk
without a compiler in the loop, and this VM cannot compile:
Gradle 9.9.3 + JBR 21 were fetched with curl, but Java TCP from
this VM is blocked by the sandbox egress policy (direct socket
test returns the sandbox "other TCP connections" message; the
proxy CONNECT response cannot be consumed by Java), so Gradle
cannot resolve plugins/dependencies from Maven. No Android SDK,
no cargo/rustc either. Local verification is therefore grep-based
only (see below); CI must be the compile check, and a blind
187-file cascade with no typechecker would very likely land a
broken build. Everything above is self-contained or
interface-preserving, so this is the last point that is safe
without CI feedback between chunks.

### Exact remainder (not yet deleted)

Owned native/relay code still in tree:

- `feature/native-account/` (421 files, incl. reference model/traces)
  and `feature/p2p-sync/` (108 files); both are `api` deps of
  `:common` in `common/build.gradle.kts`, and entries in
  `settings.gradle`.
- In `common`: `provider/nativeaccount/`, `provider/keyvault/`
  (incl. `applink/`, `enroll/`, `session/`, `sync/`, `transport/`),
  `feature/auth/nativeaccount/`, `feature/auth/keyvault/`,
  `feature/applink/`, `feature/keyvaultsync/`, SQLDelight
  `data/nativeaccount/` (21 `.sq`) and `data/keyvault/` (4 `.sq`),
  `NativeAccountToken.kt`, `P2pMembership.kt`,
  `di/ApplicationKeyVaultSyncModule.kt` — 717 files under
  `common/src` match those paths.
- 187 files outside those directories reference the owned packages
  (`provider.nativeaccount|keyvault`, `feature.nativeaccount|p2psync`,
  `feature.auth.nativeaccount|keyvault`, `feature.applink`,
  `feature.keyvaultsync`, `NativeAccountToken`, `AccountType.NATIVE`),
  biggest clusters: `provider/bitwarden/usecase` (26, native branches
  in add/copy/remove cipher, import writer, sync, profiles),
  `common/service/browser` (10, browser companion over relay
  transport + Noise), `feature/auth` (7), `common/usecase/impl` (6),
  `feature/sync` (5, `SyncStatusNativeAccounts`), vault screen (5,
  phone/web share), `di` (4: `GlobalModuleCommon`,
  `VaultOperationsModule`, `VaultSyncModule`, `VaultTransfersModule`),
  plus Apple (`apple/applink`, `apple/auth`, keyvaultsync bridge +
  Swift in `appleUi`), Wear (`WearApp` transport binding, auth),
  desktop/Android app roots (transport factory binding),
  `integration/bitwardenE2eTest` `KeyVaultSyncEngine*`, baseline
  profiles (generated; regenerate), and tests mirroring all of the
  above.
- Product surfaces that ride on the relay and need an explicit
  keep/drop call before deletion: AppLink linked-device settings
  sync (`feature/applink`, `common/usecase/*AppLink*`,
  `DAppLink`), browser-extension companion pairing over relay
  (`common/service/browser`, `feature/browser-extension`,
  `desktopBrowserHost`, `browserExtension/`, `browserShared/`),
  phone/web item sharing (`feature/vault-sharing`,
  `PhoneShare*`/`WebShare*`, `server/web/src/pages/receive/`),
  Watchtower read-status sync (`WatchtowerSyncToken`). Email-alias
  relays (`common/service/relays`, `feature/generator/emailrelay`)
  are a different feature and were not touched, per instruction;
  GPG navbar also untouched.
- Landing/docs still describe native accounts and relay:
  `server/web/src/pages/native-accounts.astro`, AccountComparison
  "peers" card on the index, `content/docs/peer-to-peer/*`,
  `self-host-relay.md`, `linked-devices.md`, protocol docs;
  `docs/INDEX.md`/`FEATURES.md`/`ROADMAP.md`/`ARCHITECTURE.md`
  relay rows; `Urls.kt` relay defaults; `.github/native-p2p-deny.toml`
  + `scripts/classify_native_changes.py` path rules;
  `buildPlugins` `VerifyE2eEnvironmentTask` P2P checks and
  `WearDependencyCheckPlugin` `:util:webrtc` entry; `Cargo.lock`
  still contains the webrtc crates (no cargo here to regenerate).
- `AccountType.NATIVE` and the native branches in account
  overview/settings/sync-status remain until the provider goes;
  existing native accounts still load and sync over relay
  forwarding only (WebRTC transport is gone, so peer connections
  that required WebRTC now use relay forwarding).

### Suggested next chunks (CI green between each)

1. Detach UI/DI: remove AppLink/keyvaultsync/native-auth routes,
   settings entries and `ApplicationKeyVaultSyncModule`
   registration; decide browser-companion/share fate (keep local
   transport by moving Noise/relay primitives, or delete with
   relay).
2. Delete `feature/auth/nativeaccount`, `feature/auth/keyvault`,
   `feature/applink`, `feature/keyvaultsync` + their tests.
3. Delete `provider/nativeaccount`, `provider/keyvault`,
   `feature/native-account`, `feature/p2p-sync`, SQLDelight
   native/keyvault tables (migration: drop tables; old native
   account rows already decode as `UnknownServiceToken` once
   `NativeAccountToken` and its serializer registration are
   removed), `AccountType.NATIVE`, and simplify the 187 outside
   references to Bitwarden-only.
4. Docs/landing cleanup, baseline-profile regeneration,
   `Cargo.lock` regeneration, deny-policy/classifier cleanup.

### Local verification done

- Grep: no remaining references to `:util:webrtc`,
  `:feature:p2p-webrtc`, `:integration:p2pE2eTest`,
  `WebRtcTransportFactory` or `util.webrtc` in Kotlin/Gradle
  sources (only comments in `NativePeerConnector` and its test,
  plus the deny-policy/classifier entries listed above).
- Grep: `server/web` no longer imports anything under the deleted
  `server/relay`/`server/bw` (only a docs link to the old README).
- Compile: NOT verified locally — Gradle cannot download
  plugins/dependencies from this VM (Java TCP blocked by sandbox
  egress; see above), and there is no Android SDK or cargo.
  Do not treat this as CI-green; run fast-build (android) next.

## PIN unlock (2027-01-01, kv2-pin)

- [x] PIN unlock as its own unlock method, following the existing
  protector pattern (biometric/YubiKey/FIDO2): `Fingerprint.pin`
  (`FingerprintPin`, persisted as a JSON element in the fingerprint
  store like `fido2`; invalid protectors are ignored on read, master
  password recovery preserved). The PIN is never stored: the master
  key is wrapped with AES-CBC-256+HMAC-SHA256 (`CipherEncryptor`
  type `2.`) under a key derived from the PIN with Argon2id
  (t=3, m=64 MiB, p=4 — same cost class as the master password,
  32-byte random salt) expanded via HKDF-SHA256 (info
  `keyvault-pin-unlock-v1`, 32-byte salt, 64-byte key). Parameters
  are stored per protector and bounds-validated on read so a tampered
  store cannot force an oversized derivation.
- [x] Settings → Security → PIN unlock: set/change/remove, each gated
  by a fresh master-password/biometric confirmation (elevated-access
  dialog) plus a live unlocked session in `PinUnlockService`; PIN is
  4–8 digits, entered twice.
- [x] Unlock screen: PIN field is the initial mode when a PIN is set,
  "Use master password instead" / "Use PIN instead" toggle keeps the
  master password fallback always available; biometric/YubiKey/FIDO2
  buttons unchanged. PIN text is form-local and cleared on submit and
  on form teardown. Wear OS and Apple autofill unlock do not pass the
  PIN option yet (password/biometric there, unchanged).
- [x] Attempt limit: wrong PINs increment a persisted counter; at 5
  failures the protector is deleted (PIN unlock off until re-set
  after a master-password/biometric unlock). A correct PIN resets
  the counter. Remaining attempts are shown in the error.
- [x] Lifecycle: changing the master password deletes the PIN (it
  wraps the same master key under a weaker secret); a
  key-derivation-only change keeps it. Clear-data/logout wipes the
  fingerprint store, PIN included. An older build rewriting the
  fingerprint drops the unknown `pin` JSON key (same as `fido2`) —
  PIN silently off, password unaffected.
- [x] Strings: base `values/strings.xml` only (`pin_unlock_*`);
  translations stale, need a localization pass.
- [x] Tests: `PinUnlockServiceTest` (desktopTest) — round-trip, PIN
  not in stored protector, countdown + lockout deletes protector,
  counter reset, disable/invalid PINs, live-session requirement.
- Verification: local compile NOT possible in this VM — no Android
  SDK and the Gradle wrapper cannot download its distribution
  (SSL failure through the egress proxy), so `./gradlew
  :common:compileKotlinDesktop` never started. Static checks only:
  strings.xml parses, all new string references exist, wiring greps
  (DI, hub, security pane, unlock route/screen/producer) consistent.
  Needs CI (fast-build) + on-device test before release.
- Known limits/risks: a 4-digit PIN has ~13 bits of entropy; offline
  guessing against an extracted fingerprint store is bounded only by
  the Argon2id cost (~10k guesses for 4 digits), so PIN unlock is a
  convenience lock, not a substitute for a strong master password —
  longer PINs (up to 8) are supported. The persisted attempt counter
  only stops online guessing through the app; anyone who can write
  the store can reset it (but then they already have the ciphertext
  for offline attack). PIN unlock latency is similar to master
  password unlock by design.

## Login with device (2027-01-01, item 5)

Audit: the approving side already existed end to end
(`feature/authrequest` screens, `RespondToAuthRequestImpl`,
`GET /api/auth-requests[/pending]`, `PUT /api/auth-requests/{id}`
with the user key RSA-OAEP-SHA1-encrypted to the request public
key, fingerprint phrase with the email as info). Missing was the
requesting side: no entry in the login flow, no create/poll calls.

Implemented (requesting side, `BitwardenDeviceLoginService`):
- "Log in with device" button on the Bitwarden login screen
  (add-account / re-login; not first run — see bounds). Needs only
  email + server, like SSO. Shows the fingerprint phrase and a
  cancel button while waiting; polls every 2 s for up to 15 min.
- Endpoints (official protocol; note they live under `/api`, not
  `/identity/accounts`): `POST /api/auth-requests`
  {email, publicKey (ephemeral RSA-2048 SPKI), deviceIdentifier,
  accessCode}, poll `GET /api/auth-requests/{id}/response?accessCode=`,
  then `POST /identity/connect/token` with `grant_type=password`,
  `username=email`, `password=<accessCode>`, `authRequest=<id>`.
  Two-step login still applies: a TwoFaRequired answer routes to
  the existing 2FA screen with a device-login continuation
  (email resend sends no master-password hash — none is known).
- Approved key: EncString type 4 (RSA-OAEP-SHA1; type 3 accepted)
  decrypted with the ephemeral private key, validated as a user
  key. No master password is entered, so the account is saved
  with the user key itself: new nullable
  `BitwardenToken.Key.userKeyBase64` (old records decode as null);
  `BitwardenKeyring.unwrap` takes a user-key override used by both
  unwrap sites (sync `buildCrypto`, `accountCrypto` for login
  verification). Master-key fields stay empty for such accounts.
- Tests: `BitwardenDeviceLoginServiceTest` (key decrypt roundtrip
  with a real generated RSA pair, unsupported type refused,
  create/response entity parsing both casings).

Vaultwarden bounds (honest):
- Supported server-side: create/response/approve + token exchange
  exist in Vaultwarden. Since 1.32.5 the create call only accepts
  a `deviceIdentifier` the server already knows for the account,
  so this device must have signed in once before (password/SSO);
  a brand-new device cannot use login-with-device first. Same
  requirement as official Bitwarden ("log in normally at least
  once so the device is recognized").
- Vaultwarden honours approvals for ~5 minutes (official: 15);
  the poll loop runs 15 and surfaces expiry when the server drops
  the request.
- Not offered on first run: creating the local vault needs a
  password and this flow enters none. Add-account/re-login only.
- A device-login account has no master key locally: flows that
  need the master password hash (e.g. companion export of the
  account, email-2FA resend with hash) cannot work for it until
  the user re-logs in with the master password.
- Apple native login UI does not show the button yet (producer
  parameter defaults to null there); Compose login does.

Verification: no Android SDK and the Gradle distribution could
not be downloaded in this VM (SSL failure fetching
gradle-9.9.3-bin.zip), so no local compile/test run. Verified by
grep/diff review only; CI build still required.

## CI verification final (2027-01-01)

Push dari VM (gh login mahdiwafy) berhasil: a69ab5a4.
- Run 53147793104 gagal 1m49s di prefetch_native: Cargo.lock basi
  setelah penghapusan WebRTC (`--locked` menolak update).
  Fix c59d8bc1: regenerasi Cargo.lock (-1.233 baris, crate
  webrtc/rtc hilang), hapus .github/native-p2p-deny.toml tak
  terpakai, komentar libc usang dibersihkan.
- Run 53148404419: Build sukses, Verify native bundle gagal —
  scripts/verify_native_bundle.py masih mewajibkan modul webrtc
  di Android/desktop/Apple. Fix 67f26e6f: webrtc dikeluarkan
  dari MODULES dan daftar modul platform.
- Run 53151416669 (platform=android): **success 23m07s**,
  artifact android-apk 51.462.602 bytes (~49,1 MiB, turun dari
  53.981.271 sebelum fase ini). Native/relay removal titik aman
  + PIN unlock + login with device terverifikasi compile CI.
  Siap test ke HP oleh parent.

## Inline interaction flow (2027-01-01, keluhan user)

Penyebab redirect penuh: activity eksternal (passkey get/create,
password get, credential unlock, autofill fill/save/verify) memakai
tema opaque full-screen dan ExtensionScaffold fillMaxSize, jadi
unlock/save terasa membuka app KeyVault penuh. Save autofill membuka
AppRoute (daftar vault); form save terisi baru muncul setelah user
tap manual.

Perbaikan:
- Activity eksternal kini tema Theme.KeyVault.Dialog (translucent);
  ExtensionScaffold menjadi bottom sheet (scrim + sheet 92% di bawah)
  di atas app peminta. Unlock dirender gaya DIALOG (LocalAuthScreen),
  bukan full-screen. Setelah unlock, request asal dilanjutkan
  otomatis oleh activity yang sama (passkey assertion/creation,
  autofill) tanpa tap ulang di app peminta — alur lanjutan otomatis
  itu sudah ada di kode, yang berubah presentasinya.
- Save autofill: VaultListScreen dalam AppMode.Save langsung
  menavigasi ke form Add terisi (username/password/URL dari save
  request), satu tap Save; edit hanya bila user mengubah field.
- Autentikasi sekali per sesi: tidak diubah keamanannya; sesi unlock
  yang sama dipakai interaksi berikutnya selama jendela lock timeout
  setting yang ada. User verification passkey (UV) tetap diminta
  bila RP memintanya — itu batas platform/WebAuthn, bukan pilihan app:
  assertion dengan userVerification=required wajib verifikasi lokal.
  Batas platform lain: Credential Manager/autofill selalu menampilkan
  UI provider di activity provider (tidak bisa benar-benar tanpa
  activity), dan app peminta bisa meminta tap ulang bila request-nya
  kedaluwarsa selama unlock.

## Konfigurasi terbawa akun (usulan user, desain)

Layak dan aman dengan batas tegas:
- Settings non-rahasia (tema, lock timeout, kebijakan PIN on/off,
  autofill/passkey toggles, dsb) disinkronkan sebagai item khusus
  terenkripsi di vault Bitwarden/Vaultwarden user (cipher tersembunyi
  bertanda KeyVault settings, last-write-wins per kunci + timestamp).
  Server hanya melihat ciphertext seperti item lain.
- PIN TIDAK pernah disinkronkan, plaintext maupun hash lemah: PIN
  protector membungkus master key per perangkat (Argon2id) dan tetap
  lokal. Yang sinkron hanya kebijakannya (PIN diaktifkan, panjang
  minimum); perangkat baru tetap set PIN sendiri sekali. Menyinkronkan
  PIN antar perangkat akan membuat satu PIN bocor membuka semua
  perangkat dan melemahkan model per-perangkat.
- Implementasi ditunda ke chunk tersendiri: butuh skema item settings,
  migrasi, konflik antar perangkat, dan UI opt-in. Fondasi yang sudah
  ada: settings repository lokal + sync cipher Bitwarden. Jangan
  simpan rahasia ke server dalam bentuk lemah.

## Compact sheet untuk unlock/verifikasi eksternal (2027-01-02)

- Bukti user: sheet fingerprint di atas layar verifikasi yang memenuhi hampir seluruh layar — terasa membuka full app. Penyebab: `ExtensionScaffold` selalu `fillMaxHeight(0.92f)` untuk semua permukaan eksternal; MainActivity sebenarnya tidak diluncurkan di jalur credential mana pun.
- Perbaikan: `ExtensionScaffold`/`CredentialScaffold` dapat mode `compact` (58% tinggi, animasi, tap scrim = cancel). Compact untuk passkey get, password get, autofill verify, credential unlock, dan passkey create selama belum memilih cipher (picker save tetap tinggi). Autofill picker/save tetap tinggi karena daftar/form. CompanionAuthActivity sekalian dapat tema Dialog translucent yang tertinggal.

## Navbar pill floating full-screen + animasi (2027-01-02)

- Keluhan user: background navbar lama masih tampil di belakang pill, konten tidak full-screen, animasi aneh. Penyebab: layout Column — konten berhenti di atas strip navbar tersendiri, pill duduk di strip opaque itu.
- Perbaikan: konten Box full-screen, pill overlay melayang di atas konten (transparan di sekitar pill, hanya pill yang punya surface/shadow), inset bawah tetap dikonsumsi agar item terakhir tidak tertutup. Pill masuk/keluar slide+fade spring expressive; ikon destinasi aktif scale spring 1.12. Destinasi/badge/label tidak berubah.
- Highlight navbar pilihan user: kapsul geser mengikuti tab aktif — kapsul primaryContainer meluncur antar destinasi dengan spring M3 Expressive (medium bouncy), indikator bawaan item dimatikan agar tidak dobel.

## Fix kapsul navbar raksasa + face unlock Class 2 (2027-01-02)

- Bug kapsul navbar (screenshot user): oval raksasa memenuhi layar.
  Penyebab persis: `BoxWithConstraints` kapsul di dalam Surface pill
  tidak dibatasi tinggi; kapsul `fillMaxHeight()` mengambil tinggi
  parent full-screen, BoxWithConstraints ikut membesar, Surface pill
  mengembang jadi oval selayar. Fix: `Modifier.height(IntrinsicSize.Min)`
  pada BoxWithConstraints sehingga kapsul setinggi bar, lebar satu slot
  tab, di dalam pill.
- Face unlock Class 2 (keputusan user "Izinkan face Class 2 sebagai
  opsi unlock"): Keystore/CryptoObject ternyata hanya mendukung
  Class 3 (`AUTH_BIOMETRIC_WEAK` tidak ada; run 53232179150 gagal
  compile membuktikannya), jadi pola PIN: protector
  `FingerprintWeakBiometric`, master key dibungkus HKDF+AES-CBC/HMAC
  di bawah wrapping key acak di secure store, dibuka setelah prompt
  simple `BIOMETRIC_WEAK` sukses (face+fingerprint satu prompt); bila
  terdaftar menjadi opsi biometric di unlock/sheet inline, master
  password/PIN tetap fallback. Settings → Security toggle "Face
  unlock (weak biometric)" opt-in default OFF dengan peringatan,
  gerbang elevated access, tersembunyi bila perangkat tidak punya
  weak biometric terdaftar. 5x prompt gagal / ganti master password
  menghapus protector. Batas jujur: Class 2 lebih mudah ditipu dari
  fingerprint dan ekstraksi secure store bisa unwrap offline — vault
  sekuat face unlock perangkat.
- Keputusan desain sheet eksternal (user, 2027-01-02 09:33 WIB, render
  disetujui): bottom sheet nempel kanan-kiri-bawah, sudut atas
  membulat, scrim menggelapkan aplikasi peminta — bukan card melayang
  bermargin. `ExtensionScaffold`/`CredentialScaffold` sudah persis
  begitu (fillMaxWidth + BottomCenter, clip extraLarge dengan sudut
  bawah 0, scrim hitam 45%); tidak ada perubahan kode untuk ini.
- Build hijau gabungan kapsul navbar + face Class 2: run 53235512275
  success (02:24:44–02:47:05 UTC, 22m21s), artifact android-apk
  51.495.791 bytes (ID 18441516203). Run gagal sebelumnya:
  53232179150 (AUTH_BIOMETRIC_WEAK tidak ada), 53233385291 +
  53234641433 (tipe lambda WeakBiometricImpl).

## Fix crash setelah unlock — kapsul navbar (2027-01-02)

- User: selalu force close setelah autentikasi vault (fingerprint
  maupun PIN), build run 53235512275. Log A51: IllegalStateException
  intrinsic measurements of SubcomposeLayout.
- Penyebab: fix kapsul raksasa sebelumnya memakai
  `Modifier.height(IntrinsicSize.Min)` pada `BoxWithConstraints`
  (SubcomposeLayout) — intrinsic measurement di sana dilarang,
  crash saat HomeScreen pertama dirender setelah unlock.
- Fix: kapsul kini diukur dari ukuran bar terukur (`onSizeChanged`
  pada ShortNavigationBar), Box pembungkus wrap bar + clip bentuk
  pill. Tanpa intrinsic measurement, tanpa BoxWithConstraints;
  kapsul tidak bisa melebihi pill. Audit: IntrinsicSize lain di
  HomeScreen (rail SyncStatusRailBadge, upstream) tidak membungkus
  SubcomposeLayout, aman.
- Build hijau: run 53239563455 success 26m3s, artifact android-apk
  51.494.792 bytes (ID 18442569394), commit 64da331f.

## DRAFT (belum push/build) — konten bawah tertutup pill (2027-01-02)

- User terverifikasi di HP: menu/item ujung bawah masih tertutup
  floating pill. Penyebab: HomeScreen `consumeWindowInsets(
  bottomInsets + pillHeight)` menolkan bottom padding semua layar
  (warisan layout lama saat konten berhenti di atas bar).
- Draft fix lokal (3 file, belum commit): HomeScreen menyediakan
  `LocalFloatingBottomBarInset` = tinggi pill terukur - system
  bottom + 16dp; wrapper `ScaffoldLazyColumn`/`ScaffoldColumn`
  menambahkannya ke bottom content padding dan mengangkat FAB,
  bottomBar, snackbar via offset (tanpa phantom space); Watchtower
  (Scaffold mentah) menambahkannya ke contentPadding. Konten tetap
  full-screen mengalir di belakang pill saat scroll.
- Menunggu fiksasi tambahan user; jalankan sekaligus satu build.

## DRAFT (belum push/build) — passkey sheet full-screen + opsi PIN/face (2027-01-02)

- User login Photos via Authelia passkey: prompt sistem Credential
  Manager (bukan KeyVault), lalu layar verifikasi KeyVault tampil
  full-screen hitam, aplikasi peminta tidak terlihat; opsi hanya
  password + fingerprint, PIN dan face unlock tidak muncul.
- Penyebab full-screen: sheet-nya sendiri sudah compact
  (CredentialScaffold compact=true, ExtensionScaffold 58% + scrim),
  tapi root `Surface` di BaseActivity selalu opaque
  (`activityContainerColor` = colorHighest) sehingga menutupi
  aplikasi peminta di belakang scrim. Hanya AgentRequestActivity
  yang override transparan.
- Draft fix: `BaseActivity.isSheetSurface` (root transparan +
  content color onSurface), diaktifkan di 9 activity sheet:
  Autofill, AutofillSave, AutofillVerify, CompanionAuth,
  CredentialGetUnlock, PasskeyCreate, PasskeyGet, PasswordGet,
  CredentialExport. Semua state (unlock, user verification,
  loading, error) jadi bottom sheet nempel tepi bawah + scrim,
  aplikasi peminta terlihat, sesuai keputusan 09:33 WIB.
- Draft opsi verifikasi lengkap di UserVerification (dipakai
  passkey get, password get, autofill verify, credential export):
  face unlock ikut prompt biometric bila protector weak biometric
  aktif dan perangkat punya weak biometric (ikon Face), PIN
  muncul sebagai toggle "Use PIN instead" bila PIN terpasang
  (verifikasi = decrypt protector PIN, attempt limit berlaku),
  fingerprint dan master password tetap. Urutan: biometric,
  PIN, master password.
- Draft inset bawah sebelumnya tetap utuh (4 file). Semua draft
  menunggu fiksasi tambahan user; jalankan sekaligus satu build.

## Eksekusi draft: floating card + inset navbar + verifikasi lengkap (2027-01-02)

- Keputusan desain final user 10:50 WIB menggantikan sheet nempel
  tiga sisi (09:33): interaksi di luar aplikasi memakai card
  melayang ala prompt permission Android — margin semua sisi,
  sudut membulat penuh, scrim menggelapkan aplikasi peminta.
  ExtensionScaffold: padding 14dp horizontal/16dp vertikal,
  clip extraLarge penuh, animasi masuk slide-up + fade spring,
  tinggi compact 58% / tall 88% dengan scroll internal.
- Prompt biometric (face/fingerprint) otomatis muncul saat card
  verifikasi tampil (onStart emit yang sudah ada), tanpa tap.
- Draft lain dijalankan sekalian: inset bawah floating navbar,
  root activity sheet transparan, opsi verifikasi
  face+PIN+fingerprint+master password.
- Build hijau: run 53245344731 success 22m57s (run pertama
  53244426726 gagal: import calculateBottomPadding tak terpakai
  di HomeScreen, diperbaiki 5e1a88a0).

## Prompt native ganda dalam satu login (2027-01-02)

- Gejala: prompt native Credential Manager muncul dua kali dalam
  satu login Authelia; trace server hanya satu ceremony.
- Penyebab: vault terkunci membuat KeyVault menerbitkan
  AuthenticationAction ("Open KeyVault"). Sistem menampilkan
  selector native, user unlock di card KeyVault, entri passkey
  dikembalikan ke sistem, lalu selector native tampil lagi untuk
  memilih entri itu. Dua prompt dari satu ceremony.
- Audit: KeyVault tidak menerbitkan entri ganda per passkey
  (satu PublicKeyCredentialEntry per credential yang cocok) dan
  activity passkey tidak memicu prompt ulang. Samsung Pass sebagai
  provider kedua di S22+ tidak membuat prompt berurutan — sistem
  menggabungkan entri semua provider dalam satu selector — tapi
  entri Samsung Pass membuat total entri >1 sehingga auto-select
  tidak berlaku; mematikannya opsi pengaturan perangkat user.
- Perbaikan sisi KeyVault: entri passkey selalu
  setAutoSelectAllowed(true) (sistem hanya auto-select bila entri
  tunggal lintas provider, melewati selector kedua setelah
  unlock), dan dedupe credentialId yang sama dari item/akun
  berbeda agar tidak jadi entri duplikat.

## Verifikasi extension pasca-refokus (2027-01-02)

- Extension (WXT MV3) build hijau di VM: `pnpm zip` menghasilkan
  `browserExtension/.output/keyvault-1.0.0-chrome.zip` (1,07 MB,
  unpacked di `.output/chrome-mv3/`). Artifact tidak di-commit.
  Install test: ekstrak zip, Chrome/Edge `chrome://extensions`
  (Edge: `edge://extensions`) → Developer mode → Load unpacked →
  folder hasil ekstrak. Extension tidak login Vaultwarden langsung:
  pairing ke desktop app, atau "Use phone" (QR dari app Android).
- Referensi KeePass tersisa di extension dibersihkan (test
  entryIcons menunjuk `KeePassIcon.kt` yang sudah diganti
  `VaultEntryIcon.kt`; wording protokol). Tidak ada UI KeePass.
- Vektor protokol basi sejak rebrand keyguard→keyvault
  diregenerasi (`write_browser_vectors` + identity transcript/
  signature); sisi app dan extension sudah sama-sama memakai
  domain `keyvault-browser-*`, jadi pairing produksi tidak berubah.
  Test amo diperbaiki ke gecko ID `keyvault@mahdiwafy.my.id`.
- Hasil: 4452 test extension lulus (1 skipped), typecheck bersih.
  Belum terverifikasi di browser user: load unpacked, pairing
  desktop/HP, autofill, save, passkey.

## Verifikasi compile Windows (2027-01-02)

- fast-build platform=windows run 53256200770: compile + packaging
  MSIX sukses, gagal di verify — smoke script masih mewajibkan
  marker `webrtc=PASS` padahal stack WebRTC sudah dihapus
  (20946355) dan probe/marker Kotlin sudah dibuang; script Python
  tertinggal. Diperbaiki 014c2f30 (marker + test), tanpa perubahan
  perilaku Android/desktop.
- Run ulang 53259273676 hijau 40m56s, smoke lulus kedua flavor
  MSIX. Artifact `windows-msix-x64` (383 MB, kedaluwarsa
  2027-01-16): `KeyVault-1.0.0-x64.msix` (sideload, untuk test
  laptop) + `KeyVault-1.0.0-x64-store.msix` (Store, bukan untuk
  install langsung). Test runtime di laptop WAFY-PC menyusul.

## Perbaikan pairing/passkey/use-phone laptop (2027-01-02)

- Akar: extension unpacked ID acak tidak di allowlist native host;
  desktop portable/extracted MSIX tanpa package identity (passkey
  mustahil); relay use-phone tidak ada (NXDOMAIN, server terhapus).
- Pairing: build sideload extension ber-ID tetap
  `cbegilmcjphnfhimadheojoihlhdcjha` via
  `KEYVAULT_EXTENSION_SIDELOAD=1` (SIDELOAD_KEY di wxt.config.ts),
  origin ditambahkan ke allowlist `commonCli/src/browser.rs`.
  ID terverifikasi dari manifest zip sideload.
- Windows: artifact CI hanya sideload MSIX + `keyvault-msix.cer` +
  `scripts/install_windows.ps1`; release tidak lagi publish
  `-store.msix`. Install beneran (elevated) wajib untuk passkey.
- Use phone: relay minimal baru `server/relay/` (Node+ws,
  room-forward, /healthz), test round-trip lulus. Deploy VPS +
  DNS `relay.keyvault.mahdiwafy.my.id` menyusul di sesi ini.

## Extension standalone — login server langsung (2027-01-02)

Keputusan user: "kalo ga work, yaudah kyk bitwarden gitu loh bisa standalone
extension" + "itu lebih memudahkan, jadi gaperlu desktop app lagi". Jalur
utama sekarang standalone; pairing desktop + use-phone tetap pelengkap.

- Baru `browserExtension/src/lib/standalone/`:
  - `crypto.ts` — EncString type 0/2 (AES-256-CBC+HMAC, MAC dicek dulu),
    RSA-OAEP SHA1/SHA256 (type 4/3) untuk org key, PBKDF2-SHA256 +
    Argon2id (hash-wasm, salt SHA-256), stretch HKDF-expand enc/mac,
    master password hash, TOTP RFC 6238, generator password. Semua primitif
    WebCrypto/hash-wasm, tidak ada crypto tulisan sendiri.
  - `api.ts` — server URL bebas (default vault.bitwarden.com, .eu,
    self-hosted mis. https://vault.mahdiwafy.my.id, path prefix didukung):
    POST identity/accounts/prelogin/password (fallback /prelogin),
    POST identity/connect/token grant password (client_id browser,
    device, Auth-Email) + 2FA TOTP/email (provider dari
    TwoFactorProviders/2), refresh_token, GET api/sync, POST/PUT ciphers.
    KDF downgrade ditolak (PBKDF2 <600k, Argon2 di luar batas).
  - `vault.ts` — dekripsi sync: user key dari profile, org key via RSA
    private key akun, per-cipher key; login/card/identity/SSH key/passkey;
    URI match Bitwarden 0–5; suggest/search/links/cards/identities/keys;
    save login (create + update, raw cipher di-clone agar field lain utuh);
    passkey assertion (ECDSA P-256, counter naik + persist best-effort) dan
    create (attestation none, COSE, attach ke login lama / cipher baru,
    excludeCredentials → invalid_state).
  - `service.ts` — sesi standalone menjawab protocol request yang sama
    (`suggest/fill/totp/save/passkey_*` dll) sehingga popup, inline menu,
    save-bar, shortcut, conditional passkey yang ada langsung bekerja.
    Handle acak per sesi. Vault terenkripsi + token + wrapped user key di
    IndexedDB origin extension (bukan storage.local: content script bisa
    membaca storage.local, IndexedDB tidak — penyimpangan sadar dari brief
    demi keamanan, setara pairing store). User key hanya memory +
    storage.session; master password tidak pernah disimpan. Lock timeout
    (default 30 mnt, bisa Never–4 jam di options), unlock master password
    atau PIN (PIN wrap user key PBKDF2 600k, 5x salah PIN dihapus).
    Unlock dari inline menu/passkey membuka popup dan menunggu.
- Integrasi: `CombinedApp` facade memilih standalone bila akun ada, selain
  itu sesi desktop persis seperti sebelumnya. Login standalone
  mensuspend transport desktop; logout me-resume pairing. Popup:
  tombol "Sign in to a server directly" di StatusView, form login + 2FA,
  layar unlock password/PIN (`StandaloneView.svelte`). Options: sync now,
  lock, logout, set/remove PIN, lock timeout. CSP connect-src += https:
  + loopback http untuk server pilihan user.
- Belum: email-alias (not_supported), PRF extension passkey, picker bila
  banyak passkey cocok untuk modal get (ambil yang pertama; conditional
  menu tetap bisa memilih), SSO/device-login, captcha Bitwarden cloud,
  2FA WebAuthn/YubiKey (TOTP + email code saja), sync periodik background
  (sync saat login/unlock/save + manual), ikon situs per item dari server.
- Verifikasi: 13 test baru `tests/standalone.test.ts` (vektor PBKDF2,
  EncString fused AES/HMAC dari smoke util/crypto, TOTP RFC 6238, alur
  login→sync→fill→save→lock→unlock PIN/password, 2FA, passkey
  create/get/exclude, restore sesi) melawan fake Vaultwarden; total
  4465 test extension lulus (1 skipped), typecheck + svelte-check bersih,
  eslint bersih, build sideload `KEYVAULT_EXTENSION_SIDELOAD=1` hijau
  (zip 1,10 MB, ID tetap, CSP benar) + zip Firefox hijau. Belum teruji
  melawan Vaultwarden asli di laptop — itu langkah user berikutnya:
  load unpacked, sign in ke vault.mahdiwafy.my.id.
- Relay terdeploy VPS: container `keyvault-relay` 127.0.0.1:7400,
  vhost jetgate `relay.keyvault.mahdiwafy.my.id` -> 7400 (watch),
  healthz + WebSocket welcome terverifikasi lewat jetgate lokal.
  DNS + tunnel ingress Cloudflare belum: connector Cloudflare
  belum terhubung, tidak ada cert.pem/API token di VPS.
- Extension standalone (f11fd25d): login Vaultwarden langsung,
  sync, unlock PIN/master password, autofill/save/TOTP/passkey
  tanpa desktop. 4465 test lulus. Belum teruji Vaultwarden asli.
- fast-build windows run 53282530573 hijau.
- Fix lokalisasi standalone (2027-01-02 17:42 WIB, screenshot user):
  string standalone tampil kunci mentah karena 22 kunci
  `browser_extension_standalone_*` belum masuk
  `browserExtension/strings.allowlist`, jadi generator tidak
  menyebarkannya; hanya `_locales/en` yang terisi manual.
  Kunci didaftarkan ke allowlist dan disebar ke semua locale
  (basis Inggris, pola withBaseFallback). Zip sideload standalone
  dibangun ulang, semua locale memuat string-nya.
- Relay use-phone DIHAPUS total atas keputusan user 2027-01-02
  17:43 WIB "hapus aja relay use phone": container
  `keyvault-relay` + vhost jetgate relay.keyvault.mahdiwafy.my.id
  dihapus dari VPS (pegboard tetap 200, port 7400 bebas),
  `server/relay/` dihapus dari repo, UI use-phone di popup
  dimatikan (port phone tidak lagi dibuka), entrypoint phone +
  test-phone dihapus, relay dicabut dari CSP extension.
  Sisa kode protokol phone di background tidak lagi terjangkau
  dari UI. Extension standalone jalur utama, pairing desktop
  pelengkap.
- Fix login standalone akun encryption v2 (2027-01-02, laporan user:
  prelogin/token/sync 200 lalu "Something went wrong. Try again."):
  akar masalah user key akun v2 adalah COSE key XAES-256-GCM
  ter-padding 69 byte, sedangkan standalone mewajibkan tepat 64 byte
  di `symmetricKey()` sehingga unwrap gagal diam-diam jadi error
  generik. Standalone sekarang mendukung v2 end-to-end meniru Rust
  core (`bitwarden/{key,aead,cose,enc_string,data_envelope}`):
  parse COSE_Key ter-padding, EncString type 7 (XAES-256-GCM,
  XChaCha20-Poly1305, profil AES-256-CBC-HMAC-SHA256 untuk kunci
  legacy; seal hanya XAES seperti native), content type
  utf8-padded/legacy-key/spki/pkcs8/cose-key/octet-stream/cbor,
  private key type 7 PKCS#8 raw, org key RSA + type 2/7 wrapped
  user key, cipher key type 7, folder/field type 7, sealed cipher
  document (baca semua tipe; tulis save/passkey/counter dengan
  re-seal dokumen + carry-over member tak dikenal; item baru di
  akun COSE dibuat sealed), unlock password/PIN/session restore
  untuk kunci COSE. Error login/unlock sekarang per tahap terbaca
  di UI (`standalone_unwrap_failed`, `standalone_sync_decrypt_failed`,
  `standalone_store_failed`, `standalone_no_user_key`,
  `standalone_write_failed`, server error) dengan detail aman
  (tipe EncString/panjang kunci) + console.error di background;
  6 string baru masuk strings.xml + allowlist + semua locale.
  Verifikasi: 10 test baru `tests/standalone.test.ts` (vektor asli
  BitwardenV2TestVectors: folder type 7, private key type 7, sealed
  login/note; XAES vektor C2SP, XChaCha draft, profil CBC-HMAC;
  alur login Argon2id fake server v2 + org + save sealed + item
  baru sealed + PIN/session; payload legacy PascalCase/null/org
  type 2; org RSA) — total 4475 test extension lulus (1 skipped),
  typecheck + svelte-check + eslint bersih, zip sideload
  `KEYVAULT_EXTENSION_SIDELOAD=1` dibangun ulang (1,11 MB, string
  baru di 32 locale, ID tetap) ke
  `~/workspace/your_files/keyvault-extension-standalone/`.
  Batas jujur: verifikasi signed accountKeys (ML-DSA) BELUM
  diimplementasikan di standalone — kunci dari server diterima
  tanpa verifikasi tanda tangan (native menolak bila tidak cocok);
  seal di bawah kunci COSE non-XAES gagal eksplisit (seperti
  native); salt prelogin fixture v2 tidak tertangkap di vektor
  (salt akun v2 bukan email), jadi ACCOUNT_PROTECTED_USER_KEY
  tidak bisa di-unwrap dari password+email — test membungkus user
  key fixture yang sama dengan salt sendiri; test Kotlin
  `EncStringCodecTest` yang mengasumsikan salt=email untuk vektor
  itu patut dicek ulang. Belum teruji ulang melawan
  vault.mahdiwafy.my.id asli — langkah user: load zip baru, login.
- Fix autofill standalone tidak berfungsi (2027-01-02, laporan user:
  login berhasil, inline menu tampil di form Proton, klik item tidak
  mengisi): akar masalah handle item standalone hanya hidup di memori
  service worker — SW MV3 mati saat idle (menu dibiarkan terbuka
  selagi user menghapus password Chrome), session restore membuka
  vault lagi tapi handle yang ditampilkan menu sudah mati
  (`invalid_request`), dan klik pada menu yang port-nya terputus
  hilang diam-diam. Handle kini dipersist ke storage.session
  bersama user key dan di-rebind ke item/passkey yang sama setelah
  restart; klik pada menu terputus menampilkan instruksi toolbar,
  bukan diam; TOTP rusak/tidak didukung tidak lagi memblokir fill
  username/password. Test baru: fill dengan handle dari sebelum
  restart service worker. Zip sideload standalone dibangun ulang ke
  `~/workspace/your_files/keyvault-extension-standalone/`.
- Verifikasi signed accountKeys + sync periodik standalone
  (2027-01-02, keputusan user: dua sisa dikerjakan, masuk store
  dikesampingkan untuk pemakaian pribadi):
  - Akun encryption v2 (user key COSE): standalone sekarang
    memverifikasi signed accountKeys SEBELUM kunci akun apa pun
    dipakai, meniru app (`BitwardenKeyring.verifyAccountKeys`):
    wrapped signing key dibuka user key, tanda tangan ML-DSA-44/
    Ed25519 atas signed public key + signed security state
    diverifikasi native Rust `bitwarden_account_state_verify`.
    Signed keys hilang/tidak verify → login/unlock/sync ditolak
    fail-closed dengan error terbaca di popup
    (`standalone_untrusted_account_keys`, string baru 32 locale,
    peringatan kemungkinan MITM). Akun legacy tidak punya signed
    state, tidak ada yang diverifikasi. Kopi unsigned `publicKey`
    tidak dipakai/dipercaya (sama seperti app; vektor fixture
    menunjukkan kopi unsigned tidak selalu sama byte dengan yang
    ditandatangani, jadi tidak dibandingkan).
  - Wasm noise extension kini dibangun dengan feature Rust baru
    `bitwarden-account-state` (forwarding di `keyvault-crypto-c`,
    varian `noise` di `util/crypto/build.gradle.kts`); sebelumnya
    operasi account-state menjawab UNSUPPORTED_OPERATION di wasm.
    `cargo check` hijau untuk feature itu dan build full.
  - Sync periodik: alarm service worker tiap 5 menit
    (`keyvault-standalone-sync`, permission `alarms`), hanya saat
    vault standalone unlocked (terkunci tidak bisa
    verifikasi/dekripsi; unlock sendiri sudah sync). Item baru
    dari HP muncul tanpa lock-unlock. Tombol sync manual (ikon
    refresh) di header popup vault standalone dengan snackbar
    sukses/gagal. `syncNow()` dedupe/queue; payload sync baru
    diverifikasi+ didekripsi sebelum mengganti yang tersimpan,
    jadi payload rusak/MITM tidak menimpa vault bagus.
  - Sisa UI phone mati di popup (`App.svelte`) dibersihkan
    (lint error warisan penghapusan relay).
  - Verifikasi: 4479 test extension lulus (1 skipped; 3 baru:
    tolak signed public key yang tanda tangannya tidak verify,
    tolak v2 tanpa signed keys, sync mengambil item dari device
    lain tanpa re-unlock — login v2 asli lulus verifikasi
    ML-DSA melawan vektor BitwardenV2TestVectors), 72 test
    browserShared lulus (2 skipped), typecheck + svelte-check +
    eslint bersih di kedua paket. Wasm noise dibangun ulang
    manual (cargo emscripten + emcc, sama seperti task Gradle)
    karena Gradle di VM tidak bisa resolve plugin (jaringan);
    CI akan membangunnya lewat task yang sama.
  - Batas jujur: belum teruji melawan vault.mahdiwafy.my.id
    asli — langkah user: reload extension dari zip baru, login,
    tambah item di HP, tunggu ≤5 menit (vault unlocked) atau
    tekan tombol sync. Sync periodik tidak jalan saat vault
    terkunci (by design). Store tetap dikesampingkan.
