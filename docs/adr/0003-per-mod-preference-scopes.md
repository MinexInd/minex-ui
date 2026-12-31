# Per-mod preference scopes over a single shared config

Each host mod sets its own Preference Scope so saved UI tweaks live in `config/<scope>-ui.json` instead of sharing one global `config/minex-ui.json`.

With relocated source vendoring, every host mod compiles its own copy of `UiPreferences` and may pin a different Minex UI tag. Sharing a single JSON file would leave stale in-memory caches across mods, cause surprising cross-mod theme changes, and risk schema mismatches between older and newer copies.

## Consequences

- Changing theme mode, opacity, corners, accent, or hints in one mod only affects that mod.
- JSON field names in `config/<scope>-ui.json` remain backwards-compatible across tagged releases (unknown fields are ignored by Gson).
