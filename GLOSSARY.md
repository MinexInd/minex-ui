# Minex UI

Vector UI primitives and per-mod user styling for Minecraft client screens across versions.

## Language

**Platform Seam**:
The boundary isolating Minecraft version-specific rendering, screen lifecycle, and input differences behind stable Minex UI types.
_Avoid_: wrapper, compat layer, bridge

**Base Palette**:
The immutable color set a host mod supplies as its starting visual identity before user tweaks apply.
_Avoid_: mod theme, default theme, preset

**Resolved Theme**:
The live color set produced by applying user preference overrides (mode, opacity, accent) on top of a Base Palette.
_Avoid_: active theme, current palette

**Preference Scope**:
A per-mod identifier that isolates saved UI tweaks into its own `config/<scope>-ui.json` file.
_Avoid_: profile, namespace, mod config

**Vendored Copy**:
A relocated copy of Minex UI source files maintained inside a host mod's own Java package.
_Avoid_: shaded jar, bundled jar, fork

**Live Binding**:
A control backed by a value supplier so it reads host state directly on draw instead of caching a copy.
_Avoid_: sync, two-way state
