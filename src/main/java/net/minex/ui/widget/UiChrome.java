package net.minex.ui.widget;

import net.minecraft.client.gui.Font;
import net.minex.ui.config.UiPreferences;
import net.minex.ui.platform.UiCanvas;
import net.minex.ui.theme.UiTheme;

public final class UiChrome {
	private UiChrome() {
	}

	public static void panel(UiCanvas canvas, int x, int y, int w, int h, UiTheme theme) {
		canvas.fill(x, y, x + w, y + h, theme.panelBg());
		canvas.vLine(x, y, y + h, theme.panelAccent());
		canvas.vLine(x + w - 1, y, y + h, theme.panelAccent());
	}

	public static void modal(UiCanvas canvas, int x, int y, int w, int h, UiTheme theme) {
		modal(canvas, x, y, w, h, theme, UiPreferences.get().cornerRadius());
	}

	public static void modal(UiCanvas canvas, int x, int y, int w, int h, UiTheme theme, int cornerRadius) {
		int panelAlpha = (theme.panelBg() >>> 24) & 0xFF;
		if (panelAlpha > 20) {
			canvas.softShadow(x, y, w, h, cornerRadius);
		}
		canvas.fillRounded(x, y, x + w, y + h, cornerRadius, theme.panelBg());
		canvas.outlineRounded(x, y, x + w, y + h, cornerRadius, theme.panelAccent());
	}

	public static void sectionCard(UiCanvas canvas, Font font, String title, int x, int y, int w, int h, UiTheme theme) {
		sectionCard(canvas, font, title, x, y, w, h, theme, UiPreferences.get().cornerRadius());
	}

	public static void sectionCard(UiCanvas canvas, Font font, String title, int x, int y, int w, int h, UiTheme theme, int cornerRadius) {
		int r = Math.min(2, cornerRadius);
		canvas.fillRounded(x, y, x + w, y + h, r, theme.cardBg());
		canvas.outlineRounded(x, y, x + w, y + h, r, theme.cardBorder());
		if (title != null && !title.isEmpty()) {
			canvas.text(font, title, x + 6, y - 11, theme.textLabel(), false);
		}
	}

	public static void divider(UiCanvas canvas, int x1, int x2, int y, UiTheme theme) {
		canvas.hLine(x1, x2, y, theme.cardBorder());
	}

	public static void separatorText(UiCanvas canvas, Font font, String label, int x, int y, int w, UiTheme theme) {
		if (label == null || label.isEmpty()) {
			canvas.hLine(x, x + w, y + 4, theme.cardBorder());
			return;
		}
		canvas.text(font, label, x, y, theme.textLabel(), false);
		int lineX = x + font.width(label) + 6;
		if (lineX < x + w) {
			canvas.hLine(lineX, x + w, y + 4, theme.cardBorder());
		}
	}

	public static void footerBar(UiCanvas canvas, Font font, String hint, int panelX, int panelW, int y, UiTheme theme) {
		canvas.hLine(panelX + theme.pad(), panelX + panelW - theme.pad(), y - 5, theme.cardBorder());
		if (hint != null && !hint.isEmpty()) {
			canvas.centeredText(font, hint, panelX + panelW / 2, y, theme.textMuted());
		}
	}
}
