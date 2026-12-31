# Design system — KeyVault brand kit

## 1. Logo & raster assets

- Logo master: square blue tile with white padlock (`#002CB4 → #0142E6` gradient). Regenerate
  every derived asset with `scripts/keyvault/gen_icons.py` (Pillow): Android mipmaps
  (48/72/96/144/192), `composeResources/drawable-*/ic_keyvault.png` +
  `ic_logo_keyvault.png`, `desktopApp/icon.{png,ico,icns}`,
  `desktopApp/src/jvmMain/resources/{icon.png,tray-windows.png}`, `desktopApp/msix/Assets/*`
  (square = icon, Wide310x150 = banner), iOS `AppIcon.appiconset/*`, web favicons +
  `apple-touch-icon`, extension `public/icon/{16,32,48,128}.png`,
  `artwork/{Promo,promote,thumbnail}.png`, `server/web/src/assets/logo.png`, and placeholder
  cards for `server/web/src/assets/screenshots/*.png`.
- Docs illustrations: `docs/assets/{icon.png,banner.png,palette-light.png,palette-dark.png}`.
- Android adaptive icon background colours: `common/src/androidMain/res/values/colors.xml` +
  `values-v31/colors.xml` set to the brand blue family.

## 2. Colour palette — Material 3 `SchemeVibrant`, seed `#0042E5`

Generated with `@material/material-color-utilities@0.2.7` (`scripts/keyvault/theme-scheme.mjs`).
The full token set lives in
`common/src/commonMain/kotlin/com/mahdiwafy/keyvault/ui/theme/BrandColorScheme.kt`. Key tokens:

| Token | Light | Dark |
| --- | --- | --- |
| primary | `#0048F6` | `#B8C3FF` |
| onPrimary | `#FFFFFF` | `#002387` |
| primaryContainer | `#DDE1FF` | `#0035BD` |
| onPrimaryContainer | `#001355` | `#DDE1FF` |
| secondary | `#5F5A7D` | `#C8C2EA` |
| secondaryContainer | `#E5DEFF` | `#474364` |
| tertiary | `#6A5586` | `#D5BCF4` |
| tertiaryContainer | `#EDDCFF` | `#513D6C` |
| error | `#BA1A1A` | `#FFB4AB` |
| surface | `#FBF8FF` | `#11131C` |
| onSurface | `#191B25` | `#E2E1EF` |
| surfaceVariant | `#E1E1F3` | `#444654` |
| onSurfaceVariant | `#444654` | `#C4C5D6` |
| outline | `#747685` | `#8E909F` |
| outlineVariant | `#C4C5D6` | `#444654` |
| surfaceContainerLowest | `#FFFFFF` | `#0C0E17` |
| surfaceContainerLow | `#F3F2FF` | `#191B25` |
| surfaceContainer | `#EDEDFB` | `#1D1F29` |
| surfaceContainerHigh | `#E7E7F5` | `#282934` |
| surfaceContainerHighest | `#E2E1EF` | `#33343F` |
| inverseSurface | `#2E303A` | `#E2E1EF` |

Scheme variants evaluated with the same seed: TonalSpot (`primary #4F5B92`), Expressive
(`#236B41`), Content/Fidelity, **Vibrant (`#0048F6`, chosen)**, Monochrome, Neutral. JSON dump:
`node scripts/keyvault/theme-scheme.mjs > schemes.json`.

## 3. Theme wiring

| File | Role |
| --- | --- |
| `common/src/commonMain/kotlin/com/mahdiwafy/keyvault/ui/theme/BrandColorScheme.kt` | `brandLightColorScheme()` / `brandDarkColorScheme()` — every Material 3 role listed explicitly (no baseline-purple fallback). |
| `…/ui/theme/Theme.kt` | `appColorScheme()` fallback → brand schemes; `plainDarkColorScheme()`/`plainLightColorScheme()` → delegate to brand. User-picked seed colour path (`AppColors` → `dynamicColorScheme(keyColor…)`) remains functional. |
| `common/src/androidMain/.../ui/theme/Theme.kt` | `appDynamicDark/LightColorScheme()` return brand schemes; wallpaper-derived Material You colours are not used as the default (ADR D3). |
| `common/src/desktopMain/.../ui/theme/Theme.kt` | Same scheme return; `SystemUiThemeEffect` keeps `setWindowsAdaptiveTitleBar(dark)`. |

`MaterialExpressiveTheme` in `ui/theme/Expressive.kt` / `Theme.kt` is the top-level wrapper for
shapes, typography and motion.

## 4. Typography & iconography

Material 3 Expressive type scale. Compose resource naming: `ic_<concept>.png` under
`common/src/commonMain/composeResources/drawable-xhdpi/` and `drawable-xxxhdpi/`; monochrome
Material Symbols for UI chrome.

## 5. Store / OS surfaces

| Surface | Assets |
| --- | --- |
| Android launcher | `common/src/androidMain/res/mipmap-*/ic_launcher.png` + adaptive background colours in `values/colors.xml` |
| Windows MSIX tile | `desktopApp/msix/Assets/Square*Logo*.png`, `Wide310x150Logo*.png`, `StoreLogo*.png` |
| macOS/iOS | `scripts/keyvault/gen_icons.py` output into `AppIcon.appiconset` sizes |
| Web/landing | `server/web/public/{favicon-16x16,favicon-32x32,favicon.ico,apple-touch-icon}.png`, `server/web/src/assets/logo.png` |
| Extension | `browserExtension/public/icon/{16,32,48,128}.png`; monochrome state glyphs under `public/toolbar/` |
