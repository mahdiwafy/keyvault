---
title: Appearance settings
description: "Language, theme, color, font, navigation, icon and layout settings that change how KeyVault looks."
section: reference
type: reference
order: 50
platforms: all
related: [search, items, url-matching, behavior, security-settings]
---

This page lists the settings in **Settings > Appearance**, in the order the
app shows them.

## Language

### Language

**Follow system settings** uses your system language. KeyVault supports 32
languages.

:::details[Supported languages]
- [Afrikaans](https://crowdin.com/project/keyvault/af)
- [Arabic](https://crowdin.com/project/keyvault/ar)
- [Bengali](https://crowdin.com/project/keyvault/bn)
- [Catalan](https://crowdin.com/project/keyvault/ca)
- [Chinese (Simplified)](https://crowdin.com/project/keyvault/zh-CN)
- [Chinese (Traditional)](https://crowdin.com/project/keyvault/zh-TW)
- [Czech](https://crowdin.com/project/keyvault/cs)
- [Danish](https://crowdin.com/project/keyvault/da)
- [Dutch](https://crowdin.com/project/keyvault/nl)
- [English (United Kingdom)](https://crowdin.com/project/keyvault/en-GB)
- English (United States)
- [Finnish](https://crowdin.com/project/keyvault/fi)
- [French](https://crowdin.com/project/keyvault/fr)
- [German](https://crowdin.com/project/keyvault/de)
- [Greek](https://crowdin.com/project/keyvault/el)
- [Hebrew](https://crowdin.com/project/keyvault/he)
- [Hungarian](https://crowdin.com/project/keyvault/hu)
- [Italian](https://crowdin.com/project/keyvault/it)
- [Japanese](https://crowdin.com/project/keyvault/ja)
- [Korean](https://crowdin.com/project/keyvault/ko)
- [Norwegian](https://crowdin.com/project/keyvault/no)
- [Polish](https://crowdin.com/project/keyvault/pl)
- [Portuguese (Brazil)](https://crowdin.com/project/keyvault/pt-BR)
- [Portuguese (Portugal)](https://crowdin.com/project/keyvault/pt-PT)
- [Romanian](https://crowdin.com/project/keyvault/ro)
- [Russian](https://crowdin.com/project/keyvault/ru)
- [Serbian](https://crowdin.com/project/keyvault/sr)
- [Spanish](https://crowdin.com/project/keyvault/es-ES)
- [Swedish](https://crowdin.com/project/keyvault/sv-SE)
- [Turkish](https://crowdin.com/project/keyvault/tr)
- [Ukrainian](https://crowdin.com/project/keyvault/uk)
- [Vietnamese](https://crowdin.com/project/keyvault/vi)
:::

The community translates the app on
[Crowdin](https://crowdin.com/project/keyvault). Coverage varies by language.
The [translator glossary](/glossary/) lists preferred terms and explains how
KeyVault uses them.

## Theme and color

### Theme

**Follow system settings** switches with your system's light and dark mode.
The other options are **Light** and **Dark**.

### Use contrast black theme

Uses pure black backgrounds while a dark theme is active.

### Use expressive theme

Uses the expressive layout, with wider padding around content.

### Tint color

Sets the accent color across the app. **Follow system settings** uses the
system's accent or wallpaper color, where the system has one. The other options
are built-in colors, such as Red, Blue, Teal and Amber.

## Text and motion

### Font

**Follow system settings**, **Roboto**, **Noto** or **Atkinson Hyperlegible**.
Atkinson Hyperlegible is a typeface designed for readers with low vision.

### Rich text formatting

Renders Markdown in notes instead of the raw text.

### Transition animation

Sets the animation between screens: **Disabled**, **Crossfade** or
**Dynamic**. On Android 14 or later, the back gesture previews the previous
screen with this animation.

## Navigation

### Navigation items

Sets the order and visibility of navigation items. You can add custom filters
as items.

### Show labels on navigation buttons

Shows a text label on each navigation button.

## Icons

### Load App icons

Shows app icons for items with an Android app URI. For an app that isn't
installed, the icon downloads from Google Play if **Load Website icons** is on.

### Load Website icons

Downloads the icon of each item's website.

### Load Gravatar icons

Shows a Gravatar avatar for items with an email address.

:::caution
Website icons download over the network, which can reveal the websites in
your vault to your internet provider. App icons download from Google Play, and
Gravatar avatars send a hash of each email address to Gravatar.
:::

## Layout

KeyVault can show the list and the open item side by side. Each setting applies
only when the window is wide enough for two panels, so it mostly affects
tablets and desktop windows.

### Allow two panel layout in portrait mode

Allows two panels in portrait orientation.

### Allow two panel layout in landscape mode

Allows two panels in landscape orientation.
