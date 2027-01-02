# minex-ui

[![Build](https://github.com/MinexInd/minex-ui/actions/workflows/build.yml/badge.svg)](https://github.com/MinexInd/minex-ui/actions/workflows/build.yml)

Lightweight vector UI primitives for Minecraft client screens (1.20.1 - 26.4.1, Mojang mappings).

Zero Mixins, zero PNG assets, zero shaders, zero networking, and zero loader API imports (no Fabric Loader or Fabric API dependency at the source level).

Build-verified with Fabric Loom across every listed Minecraft version. Quilt, Forge, and NeoForge host projects are not yet verified; the source only references vanilla Minecraft classes and Gson.

## Examples

Built with vendored `minex-ui` (shown here in Dark mode, 65% opacity, Sharp corners):

**[AcousticKey](https://github.com/MinexInd/AcousticKey)**
![AcousticKey settings screen](docs/screenshots/acoustickey.jpg)

**[Item Name Changer](https://github.com/MinexInd/Item-Name-Changer)**
![Item Name Changer editor](docs/screenshots/item-name-changer.png)

**Built-in `UiSettingsScreen`**
![UI Settings modal](docs/screenshots/ui-settings.png)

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
- **Java API**: host mods pin a tagged release as a Vendored Copy, so Java signatures may be cleaned up between tagged releases (noted in [CHANGELOG.md](CHANGELOG.md)). `1.3.0` removed API members that existed in `1.2.0`.

## Integrating via Source Vendoring

Each GitHub Release attaches preprocessed source archives per Minecraft version, named `minex-ui-<version>-mc<minecraft>-src.zip` (for example `minex-ui-1.3.1-mc1.20.1-src.zip`). The archive contains `net/minex/ui/**` already resolved for that Minecraft version plus `LICENSE`; no Stonecutter setup is needed in your host mod.

Copy the sources into your mod's client source root under a relocated package (for example `com.example.mymod.libs.ui`) and keep the MIT `LICENSE` notice. The snippets below refuse to overwrite an existing destination.

PowerShell:

```powershell
$src = (Resolve-Path "path\to\extracted\minex-ui\net\minex\ui").Path
$dest = "src\client\java\com\example\mymod\libs\ui"
$pkg = "com.example.mymod.libs.ui"
if (Test-Path $dest) { throw "Destination $dest already exists. Move it aside or pick another package." }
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
SRC="path/to/extracted/minex-ui/net/minex/ui"
DEST="src/client/java/com/example/mymod/libs/ui"
PKG="com.example.mymod.libs.ui"
if [ -e "$DEST" ]; then
    echo "Destination $DEST already exists. Move it aside or pick another package." >&2
    exit 1
fi
mkdir -p "$DEST"
cp -r "$SRC/." "$DEST/"
find "$DEST" -name '*.java' -exec sed -i -e "s/package net\.minex\.ui/package $PKG/g" -e "s/import net\.minex\.ui\./import $PKG./g" {} +
```

### Vendoring the tracked master source

Do not copy `src/main/java` from the repository unless you run Stonecutter with the matching target versions. That directory is the multi-version master source (currently targeting 26.4); the `//?` version branches are plain comments to `javac`, and the live code uses 26.x names.

If your project already uses Stonecutter and vendors the master source, add these replacements:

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
- [CHANGELOG.md](CHANGELOG.md) - release notes, including breaking changes
- [docs/adr/](docs/adr/) - architecture decisions (source vendoring, zero-asset primitives, per-mod scopes)

## Build & Verify Locally

This repository uses Fabric Loom and Stonecutter to verify compilation across Minecraft 1.20.1 through 26.4.1 (the vendored Java sources themselves remain loader-agnostic). GitHub Actions runs the same build on pushes and pull requests.

```powershell
.\gradlew.bat build --continue
```

To generate the per-version source archives used for releases:

```powershell
.\gradlew.bat vendoredSources
```

Output: `build/vendored-sources/minex-ui-<version>-mc<minecraft>-src.zip`.

## License

MIT - see [LICENSE](LICENSE).
