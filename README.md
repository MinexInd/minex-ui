# minex-ui

Lightweight, standalone vector UI library mod for Fabric (Minecraft 1.20.1 - 26.4.1, Mojang mappings).

Zero PNG assets, zero shaders, zero Mixins, zero networking, and no Fabric API dependency.

## Features

- **Version-adapter seam (`net.minex.ui.platform`)** - `UiCanvas`, `UiInput`, `UiScreen`, and `UiWidget` isolate every Minecraft GUI break from 1.20.1 through 26.4.1 (1.20.1 arity changes, 1.21.6+ ARGB, 1.21.9+ input events, 26.1+ `GuiGraphicsExtractor`, 26.3+ SDL buttons/keycodes, 26.4+ `extractRenderState(ctx)`).
- **Vector primitives** - `fillRounded`, `outlineRounded`, `fillGradientRounded`, `topBevel`, `softShadow`, and guarded `pushScissor` using native `fill` and `fillGradient` calls.
- **Widgets (`net.minex.ui.widget`)** - `UiButton`, `UiToggle`, `UiSlider`, `UiScrollList<T>`, `UiSwatchPicker`, `UiRichTextField` (per-character WYSIWYG formatting, selection, undo/redo, clipboard), and `UiChrome`.
- **Shared user tweaks (`config/minex-ui.json`)** - `UiPreferences` and `UiThemeResolver` give players one shared `UiSettingsScreen` across every mod using `minex-ui`:
  - `themeMode`: `MOD_DEFAULT`, `DARK`, `LIGHT`
  - `preset`: `MIDNIGHT_AMETHYST`, `OBSIDIAN_SLATE`, `EMERALD_FORGE`, `LIGHT_FROST`, `VANILLA_MINIMAL`, `HIGH_CONTRAST`
  - `opacity`: `50-100%` (scales panel/card alpha while keeping text crisp)
  - `cornerStyle`: `SHARP` (0px), `SOFT` (2px, default), `ROUNDED` (4px)
  - `accentOverride`: optional custom ARGB accent color
  - `showHints`: toggle helper hints

## Developer Notes

### Using as a Standalone Dependency

Install `minex-ui` alongside your mod instead of nesting it with Jar-in-Jar (`include`).

```groovy
repositories {
    exclusiveContent {
        forRepository { mavenLocal() }
        filter { includeGroup 'net.minex.ui' }
    }
    mavenCentral()
}

dependencies {
    modImplementation "net.minex.ui:minex-ui:1.1.0+${sc.current.version}"
}
```

Declare the dependency in your mod's `fabric.mod.json`:

```json
"depends": {
    "minex-ui": "^1.1.0"
}
```

### Opting Into the Settings Screen

Call `openUiSettings()` from any button or keybind inside a `UiScreen` subclass (the gear/settings button is opt-in per mod):

```java
addThemed(new UiButton(x, y, 20, 16, "UI", this::openUiSettings));
```

### Theme Resolution

Mods pick their own default theme via `setTheme(UiTheme.OBSIDIAN_SLATE)` (or a custom `new UiTheme(...)`). `UiScreen.theme()` and `UiWidget.theme()` resolve user preferences live via `UiThemeResolver`, so changes in `UiSettingsScreen` apply immediately without restarting Minecraft.

### Stability & Contribution Rules

- Public signatures inside `1.x` are append-only (add overloads/defaults rather than removing or changing existing methods).
- Keep all Stonecutter `//? if` version branches strictly inside `net.minex.ui.platform`.
- Keep the library free of Mixins, PNG assets, custom shaders, networking, and external runtime dependencies.

## Build & Publish Locally

```powershell
.\gradlew.bat build publishToMavenLocal --no-parallel --continue
```

Note: use `--no-parallel` when publishing to `mavenLocal()` to avoid concurrent writes to `maven-metadata-local.xml`.

## License

MIT - see [LICENSE](LICENSE).
