# Design system — KeyVault brand kit

## 1. Logo & raster assets

- Logo master: supplied square raster (blue tile, white padlock, `#002CB4→#0142E6` gradient). Regenerate every derived asset with `scripts/keyvault/gen_icons.py` (Pillow): Android mipmaps (48/72/96/144/192), `composeResources/drawable-*/ic_keyvault.png` + `ic_logo_keyvault.png`, `desktopApp/icon.{png,ico,icns}`, `desktopApp/src/jvmMain/resources/{icon.png,tray-windows.png}`, `desktopApp/msix/Assets/*` (square = icon, Wide310x150 = banner), iOS `AppIcon.appiconset/*`, web favicons + `apple-touch-icon`, extension `public/icon/{16,32,48,128}.png`, `artwork/{Promo,promote,thumbnail}.png`, `server/web/src/assets/logo.png`, and placeholder cards for `server/web/src/assets/screenshots/*.png`.
- Docs illustrations: `docs/assets/{icon.png,banner.png,palette-light.png,palette-dark.png}`.
- Android adaptive icon background colours: `common/src/androidMain/res/values/colors.xml` + `values-v31/colors.xml` set to brand blue.

## 2. Colour palette — Material 3 `SchemeVibrant`, seed `#0042E5`

Generated with `@material/material-color-utilities@0.2.7` (`scripts/keyvault/theme-scheme.mjs`). Full token set lives in `common/src/commonMain/kotlin/com/mahdiwafy/keyvault/ui/theme/BrandColorScheme.kt`. Key tokens:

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

Variants evaluated with the same seed: TonalSpot (`primary #4F5B92`), Expressive (`#236B41`), Content/Fidelity, Vibrant (`#0048F6` ← chosen), Monochrome, Neutral. JSON dump: `node scripts/keyvault/theme-scheme.mjs > schemes.json`.

## 3. Theme wiring (where the palette is applied)

| File | Change |
| --- | --- |
| `common/src/commonMain/kotlin/com/mahdiwafy/keyvault/ui/theme/BrandColorScheme.kt` | **New**. `brandLightColorScheme()` / `brandDarkColorScheme()` — every M3 role listed explicitly (no `ColorScheme` fallback to baseline purple). |
| `.../ui/theme/Theme.kt` | `appColorScheme()` fallback (`:452-457`) → brand schemes; `plainDarkColorScheme()/plainLightColorScheme()` (`:468-470`) → delegate to brand. The user-picked seed colour mechanism (`AppColors` → `dynamicColorScheme(keyColor…)`) still works when a user selects a custom colour. |
| `common/src/androidMain/.../ui/theme/Theme.kt` | `appDynamicDark/LightColorScheme()` return brand schemes (Material You wallpaper colours intentionally disabled — default stays brand; ADR D4). |
| `common/src/desktopMain/.../ui/theme/Theme.kt` | Same; `SystemUiThemeEffect` keeps `setWindowsAdaptiveTitleBar(dark)`. |

`MaterialExpressiveTheme` (in `ui/theme/Expressive.kt` / `Theme.kt`) remains the top-level wrapper; shapes/motion unchanged from upstream.

## 4. Typography & iconography

Inherited Material 3 Expressive type scale (unchanged). Icon contribution guidance: use the existing Compose resource naming `ic_<concept>.png` in `common/src/commonMain/composeResources/drawable-xhdpi/` + `drawable-xxxhdpi/` (KMP composeResources); monochrome Material Symbols for UI chrome.

## 5. Store / OS surfaces

| Surface | Assets |
| --- | --- |
| Android launcher | `common/src/androidMain/res/mipmap-*/ic_launcher.png` + adaptive bg `#0042E5`-family colour values |
| Windows MSIX tile | `desktopApp/msix/Assets/Square*Logo*.png`, `Wide310x150Logo*.png`, `StoreLogo*.png` |
| macOS/iOS | generated via `scripts/keyvault/gen_icons.py` (AppIcon set sizes from existing Contents.json) |
| Web/landing | `server/web/public/{favicon-16x16,favicon-32x32,favicon.ico,apple-touch-icon}.png`, `server/web/src/assets/logo.png` |
| Extension | `browserExtension/public/icon/{16,32,48,128}.png`, toolbar state glyphs under `public/toolbar/` left as upstream glyph style |
