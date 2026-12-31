# KeyVault progress log

> Living log so any person/agent can continue the work. Newest entry on top.
> Read `docs/INDEX.md` first for the project map.

## Product direction (decided 2026-12-31)

KeyVault is refocused as a **simple, user-friendly alternative client/companion app for
Bitwarden/Vaultwarden only**. No local vault: the one supported way to add an account is
signing in to Bitwarden cloud or a self-hosted Vaultwarden server. Advanced tools
(SSH/GPG agents, CLI, YubiKey, Watchtower) stay available but are not the headline.

## Phase 1 — product surface (in progress, 2026-12-31)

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
- [ ] Build verification: GitHub Actions release workflow with `publish=false`.
  Run ID / status: _pending — filled in after the run_.
- Commit: _pending — filled in after push_.

### Decisions and why

- Hide, do not delete, the KeePass/native/relay providers in phase 1: they are referenced
  by hundreds of files, and deleting them in one go risks breaking the just-green release
  build. Deletion is phase 2, one provider at a time, CI green after each step.
- Gate at `addableAccountTypes()` instead of editing each screen: it is the single source
  every add-account list reads, so no entry point can offer a removed provider by accident.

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
