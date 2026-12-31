# minex-ui

Lightweight vector UI library for Fabric (Minecraft 1.20.1 - 26.4.1, Mojang mappings).

Zero PNG assets, zero shaders, zero Mixins, zero networking, and no Fabric API dependency.

## Features

- **Version-adapter seam (`net.minex.ui.platform`)** - `UiCanvas`, `UiInput`, `UiScreen`, and `UiWidget` isolate Minecraft GUI breaks from 1.20.1 through 26.4.1 (1.20.1 arity changes, 1.21.6+ ARGB, 1.21.9+ input events, 26.1+ `GuiGraphicsExtractor`, 26.3+ SDL buttons/keycodes, 26.4+ `extractRenderState(ctx)`).
- **Vector primitives** - `fillRounded`, `outlineRounded`, `softShadow`, and guarded `pushScissor` using native `fill` calls with uniform 1px borders.
- **Flow layout & headers** - `UiColumn` for cursor-based column layout and `UiChrome.separatorText` for inline section dividers.
- **Widgets (`net.minex.ui.widget`)** - `UiButton`, `UiToggle` (static or `BooleanSupplier`), `UiSlider` (static or `DoubleSupplier`), `UiScrollList<T>`, `UiSwatchPicker`, `UiRichTextField` (per-character WYSIWYG formatting, selection, undo/redo, clipboard), and `UiChrome`.
- **Per-mod UI tweaks** - `UiPreferences` and `UiThemeResolver` give each mod its own `config/<modid>-ui.json` and `UiSettingsScreen`:
  - `themeMode`: `MOD_DEFAULT`, `DARK`, `LIGHT`
  - `opacity`: `0-100%` (scales panel and card alpha while keeping controls and text legible)
  - `cornerStyle`: `SHARP` (0px), `SOFT` (2px, default), `ROUNDED` (4px)
  - `accentOverride`: optional custom ARGB accent color
  - `showHints`: toggle helper hints

## Integrating via Source Vendoring (Recommended)

Because `minex-ui` has no Mixins, assets, or external dependencies, copy its source directly into your mod under a relocated package so players get a single JAR with zero extra downloads and zero classpath conflicts.

1. Copy `src/main/java/net/minex/ui/**` into your mod's client source root under `<your.mod>.libs.ui`.
2. Rewrite `package net.minex.ui` and `import net.minex.ui.` to your relocated package prefix.
3. Keep the MIT copyright notice (`LICENSE`) with your mod.
4. If your mod uses Stonecutter across `<26.1` and `>=26.1`, add these replacements inside `stonecutter`:

```groovy
replacements.regex(sc.current.parsed.matches('<26.1')) {
    replace '\\bGuiGraphicsExtractor\\b', 'GuiGraphics', '\\bGuiGraphics\\b', 'GuiGraphicsExtractor'
    replace 'ctx\\.text\\(', 'ctx.drawString(', 'ctx\\.drawString\\(', 'ctx.text('
    replace 'ctx\\.item\\(', 'ctx.renderItem(', 'ctx\\.renderItem\\(', 'ctx.item('
}
```

5. Scope preferences per mod inside your `UiScreen` constructor so each mod writes `config/<modid>-ui.json`:

```java
setTheme(UiTheme.OBSIDIAN_SLATE);
setPreferencesScope("your-mod-id");
```

6. Opt into `UiSettingsScreen` by calling `openUiSettings()` from any button or keybind inside a `UiScreen` subclass:

```java
addThemed(new UiButton(x, y, 20, 16, "UI", this::openUiSettings));
```

## Build Locally

```powershell
.\gradlew.bat build --continue
```

To also publish locally to `mavenLocal()`, pass `--no-parallel` to avoid concurrent writes to `maven-metadata-local.xml`.

## License

MIT - see [LICENSE](LICENSE).
