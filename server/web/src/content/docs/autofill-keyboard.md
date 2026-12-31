---
title: Fill logins with the KeyVault keyboard on Android
description: Type usernames, passwords and one-time passwords from your vault into any field with KeyVault's own keyboard, without the clipboard.
section: autofill
type: how-to
order: 80
platforms: [android]
related: [autofill, url-matching, totp, item-extras, blocked-uris, troubleshoot-autofill]
---

To fill a field that autofill misses, switch to the KeyVault keyboard. It types
values from your vault into the field and never uses the clipboard.

### Before you begin

- [Turn on autofill](/docs/autofill/#turn-on-autofill). In a browser, the
  keyboard learns the website from it.

## Turn on the keyboard

1. In KeyVault, open **Settings > Autofill**.
2. Turn on **KeyVault keyboard**. Android opens its list of keyboards.
3. Turn on **KeyVault**. Android warns that a keyboard can read what you type.
4. Confirm the warning. Back in KeyVault, the **KeyVault keyboard** switch is on.

## Fill a login

1. In another app or a browser, select a field.
2. Switch to **KeyVault** with your device's keyboard switcher. The keyboard
   shows the app or website and its matching logins.
3. Select a login.
4. Select **Username**, **Password** or **Code**. KeyVault replaces the text in
   the field with the value.

The key that fits the selected field is highlighted. After a fill, the keyboard
can move to the next field and switch back to your keyboard. To change this, see
[Options](/docs/autofill/#options).

If KeyVault is locked, select **Unlock KeyVault**. KeyVault switches to your
keyboard so you can enter the app password. After you unlock, switch back to the
KeyVault keyboard.

:::note
The keyboard learns the website from KeyVault autofill. On Android 16 and
later, it can also recognize the browser's own sign-in fields and suggest
logins linked to the browser. See [App URLs](/docs/url-matching/#app-urls).
If the keyboard reads "Can't tell which website is open", select **Open
KeyVault** to choose a login.
:::

## Pick a different item

1. Select the search icon. KeyVault opens your vault.
2. Select an item.
3. Select **Autofill**. KeyVault returns to the app.
4. Select the field again. The keyboard shows the item you picked.

**Autofill and save app or website info** also adds the app or website to the
item.

## Fill other fields

1. Select **Fields**. The keyboard lists the fields of the item, such as custom
   fields and card details.
2. Select a field. KeyVault types it and returns to the logins.

For a one-time password with one box per digit, select **One-time password,
digit by digit**.

## Switch back to your keyboard

Select the keyboard icon. To choose another keyboard, touch and hold the icon.

In KeyVault and on the lock screen, the KeyVault keyboard switches to your
previous keyboard by itself.
