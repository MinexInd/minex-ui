package net.minex.ui.theme;

import net.minex.ui.config.UiPreferences;
import net.minex.ui.platform.UiCanvas;

public final class UiThemeResolver {
	private UiThemeResolver() {
	}

	public static UiTheme resolve(UiTheme modBase) {
		return resolve(modBase, UiPreferences.get());
	}

	public static UiTheme resolve(UiTheme modBase, UiPreferences prefs) {
		UiTheme fallback = modBase != null ? modBase : UiTheme.DEFAULT;
		if (prefs == null) {
			return fallback;
		}

		UiTheme base = switch (prefs.themeMode) {
			case MOD_DEFAULT -> fallback;
			case DARK -> UiTheme.OBSIDIAN_SLATE;
			case LIGHT -> UiTheme.LIGHT_FROST;
		};

		int panelAlpha = Math.max(0, Math.min(255, Math.round(255f * (prefs.opacity / 100f))));
		int cardAlpha = panelAlpha == 0 ? 0 : Math.min(255, Math.round(panelAlpha * 1.06f));
		int panelBg = UiCanvas.withAlpha(base.panelBg(), panelAlpha);
		int cardBg = UiCanvas.withAlpha(base.cardBg(), cardAlpha);

		int accent = base.accent();
		int accentHover = base.accentHover();
		int selectedFill = base.selectedFill();
		int selectedBar = base.selectedBar();
		int textLabel = base.textLabel();

		if (prefs.accentOverride != 0) {
			accent = UiCanvas.opaque(prefs.accentOverride);
			accentHover = shiftBrightness(accent, base.isLight() ? -0.14f : 0.14f);
			selectedFill = UiCanvas.withAlpha(accent, base.isLight() ? 0x28 : 0x36);
			selectedBar = accent;
			textLabel = shiftBrightness(accent, base.isLight() ? -0.18f : 0.25f);
		}

		return new UiTheme(
			panelBg,
			base.panelAccent(),
			cardBg,
			base.cardBorder(),
			base.controlBg(),
			base.controlHover(),
			base.controlBorder(),
			accent,
			accentHover,
			base.danger(),
			base.dangerHover(),
			base.textPrimary(),
			base.textMuted(),
			textLabel,
			base.scrollbarBg(),
			base.scrollbarThumb(),
			base.rowHover(),
			selectedFill,
			selectedBar,
			base.selectedText(),
			base.tooltipBg(),
			base.tooltipBorder(),
			base.pad(),
			base.gap()
		);
	}

	private static int shiftBrightness(int argb, float delta) {
		int a = (argb >>> 24) & 0xFF;
		int r = (argb >>> 16) & 0xFF;
		int g = (argb >>> 8) & 0xFF;
		int b = argb & 0xFF;
		if (delta >= 0f) {
			r = Math.min(255, Math.round(r + (255 - r) * delta));
			g = Math.min(255, Math.round(g + (255 - g) * delta));
			b = Math.min(255, Math.round(b + (255 - b) * delta));
		} else {
			float f = 1f + delta;
			r = Math.max(0, Math.round(r * f));
			g = Math.max(0, Math.round(g * f));
			b = Math.max(0, Math.round(b * f));
		}
		return (a << 24) | (r << 16) | (g << 8) | b;
	}
}
