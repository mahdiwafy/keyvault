# Security policy

## Supported versions

| Version | Supported |
| --- | --- |
| 1.0.x | ✅ |

## Reporting a vulnerability

Email **keyvault@mahdiwafy.my.id** with a description, reproduction steps and affected platform
(Android, Windows/desktop, browser extension, relay, CLI/agents). Please do not open a public
issue before a fix is available.

## Scope

In scope: vault encryption and key derivation (Rust crypto crates), Bitwarden/Vaultwarden and
KeePass KDBX protocol handling, autofill and passkey (WebAuthn/FIDO2) flows, browser-extension
pairing and content scripts, desktop browser host, SSH/GPG agents, relay transport, update
channel and packaging/signing pipeline.

Out of scope: defects in third-party vault servers (Vaultwarden, KeePass files written by other
clients), third-party identity/email providers, and the intentionally always-active local
entitlement state (`Premium.PURCHASED` default — see `docs/DECISIONS.md` D2).
