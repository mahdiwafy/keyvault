---
title: Blocked URIs
description: "Stop KeyVault from offering autofill in the apps and on the websites you list."
section: autofill
type: feature
order: 50
platforms: [android, linux, macos, windows]
related: [autofill, url-matching, security, browser-extension]
---

Blocked URIs stop KeyVault from offering autofill in the apps and on the
websites you list. Each entry is a rule: a URI and the mode that matches it.
The rules also apply to the [browser extension](/docs/browser-extension/).

## Block a website or app

1. In **Settings > Autofill**, select **Block autofill**. KeyVault opens
   **Blocked URIs**.
2. Select **Add**.
3. Fill in the fields listed in [Fields](#fields).
4. Select **OK**. The rule appears in the list.

To edit, duplicate or delete a rule, select it and choose the action.

In the browser extension, **Never for this site** adds a **Saving only** rule
for the site.

## Verify

Open the blocked website or app and select a username field. KeyVault offers
no logins. The browser extension's popup reads "This site matches a blocked
URI. KeyVault doesn’t fill here."

For a **Saving only** rule, KeyVault still offers logins. After you sign in,
it doesn't offer to save the login.

## Fields

| Field | Value |
| --- | --- |
| **Name** | The rule's label in the list |
| **Description** | Optional notes |
| **Enabled** | On by default. Turn it off to keep the rule without applying it. |
| **Expose data to the Autofill framework prior to unlocking the vault** | On by default. KeyVault stores the rule outside the vault, so the block works while the vault is locked. |
| **URI** | The website or app to block. For an app, see [App URLs](/docs/url-matching/#app-urls). |
| Match mode | Any of the [Match detection modes](/docs/url-matching/#match-detection-modes) except **Default** and **Never**. **Base domain** unless you change it. |
| **Block** | **Autofill and saving** unless you change it. **Saving only** keeps autofill and stops offers to save logins. |

Android autofill checks the scheme and host without a path. KeyVault assumes
`https://` when the browser omits the scheme. **Exact** and **Starts with**
rules for `https://example.com` don't block `http://example.com`.

The browser extension also checks the origin and full page address, so you
can block a specific path. A **Host** rule for `https://example.com:8443`
blocks only port 8443 on that host. Omit the port to block all ports.

## Locked and unlocked vault

These tables apply to autofill on Android. For an **Autofill and saving** rule:

| Rule | Vault locked | Vault unlocked |
| --- | --- | --- |
| Exposed | KeyVault offers nothing | KeyVault offers nothing |
| Not exposed | KeyVault offers to unlock the vault or shows matching logins if **Suggest logins while locked** is on. The rule stops filling after unlock. | KeyVault suggests no logins |

A **Saving only** rule changes only the offer to save a login:

| Rule | Vault locked | Vault unlocked |
| --- | --- | --- |
| Exposed | KeyVault doesn't offer to save | KeyVault doesn't offer to save |
| Not exposed | KeyVault offers to save | KeyVault doesn't offer to save |

:::note
KeyVault reads a rule that is not exposed only while the vault is unlocked. If
the vault is still locked when you save, KeyVault may save the login.
:::

The browser extension reads no rules while the vault is locked: it offers to
unlock and to save a login on any site. If you select **Save**, KeyVault asks
you to unlock, then refuses the save where a rule blocks saving. Once the vault
is unlocked, the extension suggests no logins on a blocked site and doesn't
offer to save where saving is blocked.

With the vault unlocked, a rule also covers the
[Equivalent domains](/docs/url-matching/#equivalent-domains) of a Bitwarden
account. With the vault locked, KeyVault ignores them.
