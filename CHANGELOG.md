# Changelog

## 1.3.1

- Publish preprocessed per-version source archives on GitHub Releases.
- Track `stonecutter.gradle` so the active build version is reproducible.
- Log preference load and save failures instead of dropping them silently.
- Add a GitHub Actions build workflow and clarify Fabric-only build verification.
- Fix the vendoring snippets so they cannot overwrite an existing package, and document that raw `src/main/java` requires Stonecutter.

## 1.3.0

Breaking changes:
- Removed `UiLayout`.
- Removed `UiTheme.selectedBar`, `UiTheme.pad`, and `UiTheme.gap`.
- Removed `UiChrome.panel`, `UiChrome.sectionCard`, and `UiChrome.footerBar`.
- `UiCanvas.text(...)` no longer draws a shadow by default; pass `true` explicitly when needed.

Other changes:
- `UiTheme.DEFAULT` now aliases `UiTheme.OBSIDIAN_SLATE`.
- Removed `FabricLoader` usage from the source.
- Added `GLOSSARY.md` and architecture decision records under `docs/adr/`.
