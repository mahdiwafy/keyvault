---
title: Troubleshoot autofill and passkeys
description: "Fix missing or wrong autofill suggestions, and problems with KeyVault as a passkey provider."
section: autofill
type: troubleshooting
order: 90
platforms: [android, windows]
related: [autofill, passkey-provider, url-matching]
---

These fixes apply to autofill and to KeyVault as a passkey provider. A fix for
one platform names it.

## Chrome doesn't show KeyVault suggestions

On Android, Chrome uses its own autofill until you opt in to a third-party
service. Turn it on as in
[Turn on autofill](/docs/autofill/#turn-on-autofill).

## Autofill dialogs don't appear on a Xiaomi device

Some Xiaomi devices block the pop-up windows that autofill uses.

In Android's app settings for KeyVault, turn on **Display pop-up windows while
running in the background**. On these devices, KeyVault shows a note under
**Autofill service** with a button that opens the setting.

## A password field gets no suggestions

The website marks the field as autofill-disabled, and you turned on
**Respect Autofill disabled flag**, which is off by default.

In **Settings > Autofill**, turn off **Respect Autofill disabled flag**.

## The wrong logins are suggested

The item's URL uses a match detection mode that is too broad or too strict for
the site.

Edit the item and change **Match detection** next to the URL. The modes are in
[URL matching](/docs/url-matching/).

## KeyVault isn't offered when you create a passkey

KeyVault answers a create request only when it's registered, it can edit your
vault, and **Passkeys support** is on.

1. Check that KeyVault is registered, as in
   [Register KeyVault](/docs/passkey-provider/#register-keyvault).
2. If your build needs [Premium](/docs/premium/) to edit the vault, check that
   you have it.
3. On Android, in **Settings > Autofill**, turn on **Passkeys support**.

## A browser shows "Authorize this app" instead of your passkeys

On Android, a browser requests passkeys on behalf of websites. This browser
isn't on KeyVault's list of privileged apps.

1. Select **Authorize this app**.
2. In KeyVault, select **Grant the privilege and continue**.

KeyVault adds the browser to **Privileged apps** in **Settings > Autofill**. A
privileged app can request credentials for any service, so grant this only to
browsers you trust.

## The device doesn't support credential providers

Under **Credential provider**, KeyVault notes that the device doesn't support
credential providers. The device's Android build lacks the system support that
passkey providers need.

Only the manufacturer can add it. KeyVault can still fill passwords with the
autofill service. See [Autofill](/docs/autofill/).

## "Install KeyVault from the Microsoft Store or an MSIX package to use passkeys"

Only MSIX packages, including the Microsoft Store build, can register as a
passkey provider.

Install KeyVault from the Microsoft Store or an MSIX package, from the
[Download](/download/#windows) page.

## "Update your operating system to use KeyVault as a passkey provider"

This Windows version lacks the system support for third-party passkey
providers.

Update to a Windows 11 version that supports third-party passkey providers.
