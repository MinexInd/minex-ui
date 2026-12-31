# Zero-Mixin, zero-asset, loader-agnostic vanilla primitives

Minex UI draws exclusively with vanilla fill, text, and scissor calls and forbids Mixins, PNG assets, custom shaders, networking, and loader APIs (including Fabric Loader and Fabric API). Its scope covers modal controls plus vanilla text-formatting widgets (`UiRichTextField` and `UiSwatchPicker`), explicitly excluding HUD overlays and inventory or slot containers.

This trades glossy effects, blur shaders, and complex layout engines for small source size (~70 KB compiled), clean relocation across loaders (Fabric, NeoForge, Forge, Architectury), and predictable portability from Minecraft 1.20.1 through 26.4.1.

## Consequences

- Preference paths resolve through `Minecraft.getInstance().gameDirectory` instead of loader config helpers.
- Visual styling relies on flat stepped surfaces, uniform 1px outlines, and subtle shadows rather than textures or shaders.
- Mods needing native widgets, full immediate-mode tooling, or custom rendering pipelines should use another library (such as Dear ImGui or a loader-specific screen framework).
