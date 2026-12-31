#!/usr/bin/env node
// KeyVault brand color scheme generator (design-time only; Gradle does not run this).
// Source of truth for common/src/commonMain/kotlin/com/mahdiwafy/keyvault/ui/theme/BrandColorScheme.kt
//
// Usage:
//   mkdir -p /tmp/kv-scheme && cd /tmp/kv-scheme
//   npm i @material/material-color-utilities@0.2.7
//   node /path/to/scripts/keyvault/theme-scheme.mjs > /tmp/kv-scheme/schemes.json
//
// Seed: #0042E5 (KeyVault logo blue), variant: SchemeVibrant (MCU 0.2.7).

import { SchemeVibrant, argbFromHex, hexFromArgb, Hct, SchemeTonalSpot, SchemeExpressive, SchemeContent, SchemeFidelity, SchemeMonochrome, SchemeNeutral } from "@material/material-color-utilities";

const SEED = "#0042E5";
const TOKENS = [
  "primary","onPrimary","primaryContainer","onPrimaryContainer",
  "secondary","onSecondary","secondaryContainer","onSecondaryContainer",
  "tertiary","onTertiary","tertiaryContainer","onTertiaryContainer",
  "error","onError","errorContainer","onErrorContainer",
  "surface","onSurface","surfaceVariant","onSurfaceVariant",
  "surfaceTint","inverseSurface","inverseOnSurface","inversePrimary",
  "shadow","scrim","outline","outlineVariant",
  "surfaceDim","surfaceBright",
  "surfaceContainerLowest","surfaceContainerLow","surfaceContainer",
  "surfaceContainerHigh","surfaceContainerHighest",
];

function dump(cls, dark) {
  const s = new cls(Hct.fromInt(argbFromHex(SEED)), dark, 0.0);
  const out = {};
  for (const t of TOKENS) {
    const getter = "get" + t[0].toUpperCase() + t.slice(1);
    if (typeof s[getter] === "function") out[t] = hexFromArgb(s[getter]());
  }
  return out;
}

const variants = {
  vibrant: (d) => dump(SchemeVibrant, d),
  tonalSpot: (d) => dump(SchemeTonalSpot, d),
  content: (d) => dump(SchemeContent, d),
  fidelity: (d) => dump(SchemeFidelity, d),
  expressive: (d) => dump(SchemeExpressive, d),
  monochrome: (d) => dump(SchemeMonochrome, d),
  neutral: (d) => dump(SchemeNeutral, d),
};

const result = {};
for (const [name, fn] of Object.entries(variants)) result[name] = { light: fn(false), dark: fn(true) };
console.log(JSON.stringify(result, null, 2));
