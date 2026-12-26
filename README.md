# minex-ui

Lightweight, zero-asset, zero-Mixin vector UI primitives for MinexInd Fabric client mods (Minecraft 1.21 - 26.4.1, Mojang mappings).

Designed to be bundled via Fabric Loom `include` (Jar-in-Jar) without adding external downloads or heavy dependencies.

## Structure

- `net.minex.ui.platform` - Version-adapter seam (`UiCanvas`, `UiInput`, `UiScreen`, `UiWidget`). All Stonecutter version branches stay here.
- `net.minex.ui.theme` - Immutable `UiTheme` token record with `DEFAULT`, `VANILLA_MINIMAL`, and `HIGH_CONTRAST` presets.
- `net.minex.ui.layout` - Three-tier responsive layout (`STANDARD`, `COMPACT`, `SCROLL_ROOT`) with safe clamping for high GUI scales.
- `net.minex.ui.widget` - Version-agnostic widgets: `UiButton`, `UiToggle`, `UiSlider`, `UiScrollList`, `UiSwatchPicker`, and `UiChrome`.

## Build and Publish Locally

```powershell
.\gradlew.bat publishToMavenLocal --no-parallel --continue
```

Artifacts publish to `mavenLocal()` as `net.minex.ui:minex-ui:<version>+<mc>`.

## Consuming via Jar-in-Jar

```groovy
repositories {
    mavenLocal()
}

dependencies {
    modImplementation "net.minex.ui:minex-ui:1.0.0+${sc.current.version}"
    include "net.minex.ui:minex-ui:1.0.0+${sc.current.version}"
}
```

Declare `"minex-ui": "^1.0.0"` in the host mod's `fabric.mod.json`.

## License

MIT
