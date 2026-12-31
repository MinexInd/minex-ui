# minex-ui

Lightweight vector UI primitives for Minecraft client screens (1.20.1 - 26.4.1, Mojang mappings).

Zero Mixins, zero PNG assets, zero shaders, zero networking, and zero loader API imports (no Fabric Loader or Fabric API dependency at the source level).

## Scope & Non-Goals

In scope:
- **Platform Seam (`net.minex.ui.platform`)** - `UiCanvas`, `UiInput`, `UiScreen`, and `UiWidget` isolate GUI breaks across 1.20.1 through 26.4.1 (1.20.1 arity changes, 1.21.6+ ARGB, 1.21.9+ input events, 26.1+ `GuiGraphicsExtractor`, 26.3+ SDL buttons/keycodes, 26.4+ `extractRenderState(ctx)`).
- **Vector primitives** - `fillRounded`, `outlineRounded`, `fillGradient`, `fillGradientRounded`, `softShadow`, and guarded `pushScissor` using native calls with uniform 1px borders.
- **Layout & chrome** - `UiColumn` flow-layout cursor and `UiChrome` (`modal`, `divider`, `separatorText`).
- **Widgets** - `UiButton`, `UiToggle` and `UiSlider` (static values or Live Binding suppliers), `UiScrollList<T>`, `UiSwatchPicker`, and `UiRichTextField` (per-character WYSIWYG formatting, selection, undo/redo, clipboard).
- **Per-mod UI tweaks** - `UiPreferences`, `UiThemeResolver`, and single-column `UiSettingsScreen` writing to `config/<scope>-ui.json`:
  - `themeMode`: `MOD_DEFAULT`, `DARK`, `LIGHT`
  - `opacity`: `0-100%` (scales panel and card alpha while keeping text and controls legible)
  - `cornerStyle`: `SHARP` (0px), `SOFT` (2px, default), `ROUNDED` (4px)
  - `accentOverride`: optional custom ARGB accent color
  - `showHints`: toggle helper hints

Non-goals:
- No Mixins, custom shaders, bundled textures, networking, inventory/slot containers, or HUD overlay framework.
- Not published as a standalone runtime library mod or Jar-in-Jar archive.

## Compatibility Policy

- **`config/<scope>-ui.json`**: backwards-compatible across releases (new fields get defaults; removed fields are ignored by Gson).
- **Java API**: host mods pin a tagged release as a Vendored Copy, so Java signatures may be cleaned up between tagged releases (noted in release notes).

## Integrating via Source Vendoring

Copy `src/main/java/net/minex/ui/**` into your mod's client source root under a relocated package (for example `com.example.mymod.libs.ui`) and keep the MIT `LICENSE` notice.

PowerShell:

```powershell
$src = "path\to\minex-ui\src\main\java\net\minex\ui"
$dest = "src\client\java\com\example\mymod\libs\ui"
$pkg = "com.example.mymod.libs.ui"
if (Test-Path $dest) { Remove-Item -Recurse -Force $dest }
Get-ChildItem -Recurse -File -Filter "*.java" $src | ForEach-Object {
    $out = Join-Path $dest $_.FullName.Substring($src.Length + 1)
    New-Item -ItemType Directory -Force -Path (Split-Path -Parent $out) | Out-Null
    $text = [IO.File]::ReadAllText($_.FullName, [Text.Encoding]::UTF8)
    $text = $text.Replace("package net.minex.ui", "package $pkg").Replace("import net.minex.ui.", "import $pkg.")
    [IO.File]::WriteAllText($out, $text, (New-Object Text.UTF8Encoding($false)))
}
```

bash:

```bash
SRC="path/to/minex-ui/src/main/java/net/minex/ui"
DEST="src/client/java/com/example/mymod/libs/ui"
PKG="com.example.mymod.libs.ui"
rm -rf "$DEST" && cp -r "$SRC" "$DEST"
find "$DEST" -name '*.java' -exec sed -i -e "s/package net\.minex\.ui/package $PKG/g" -e "s/import net\.minex\.ui\./import $PKG./g" {} +
```

If your project uses Stonecutter across `<26.1` and `>=26.1`, add these replacements:

```groovy
replacements.regex(sc.current.parsed.matches('<26.1')) {
    replace '\\bGuiGraphicsExtractor\\b', 'GuiGraphics', '\\bGuiGraphics\\b', 'GuiGraphicsExtractor'
    replace 'ctx\\.text\\(', 'ctx.drawString(', 'ctx\\.drawString\\(', 'ctx.text('
    replace 'ctx\\.item\\(', 'ctx.renderItem(', 'ctx\\.renderItem\\(', 'ctx.item('
}
```

Set a Base Palette and Preference Scope inside your `UiScreen` constructor:

```java
setTheme(UiTheme.OBSIDIAN_SLATE);
setPreferencesScope("your-mod-id");
```

Opt into the built-in `UiSettingsScreen` from any button or keybind:

```java
addThemed(new UiButton(x, y, 20, 16, "UI", this::openUiSettings));
```

## Docs

- [GLOSSARY.md](GLOSSARY.md) - canonical terms for the library
- [docs/adr/](docs/adr/) - architecture decisions (source vendoring, zero-asset primitives, per-mod scopes)

## Build & Verify Locally

This repository uses Fabric Loom and Stonecutter to verify compilation across Minecraft 1.20.1 through 26.4.1 (the vendored Java sources themselves remain loader-agnostic):

```powershell
.\gradlew.bat build --continue
```

## License

MIT - see [LICENSE](LICENSE).
