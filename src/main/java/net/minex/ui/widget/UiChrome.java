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
		int r = UiPreferences.get().cornerRadius();
		canvas.softShadow(x, y, w, h, r);
		canvas.fillRounded(x, y, x + w, y + h, r, theme.panelBg());
		canvas.outlineRounded(x, y, x + w, y + h, r, theme.panelAccent());
		canvas.topBevel(x, y + 1, x + w, r, theme.topHighlight());
	}

	public static void sectionCard(UiCanvas canvas, Font font, String title, int x, int y, int w, int h, UiTheme theme) {
		int r = Math.min(2, UiPreferences.get().cornerRadius());
		canvas.fillRounded(x, y, x + w, y + h, r, theme.cardBg());
		canvas.outlineRounded(x, y, x + w, y + h, r, theme.cardBorder());
		if (title != null && !title.isEmpty()) {
			canvas.text(font, title, x + 6, y - 11, theme.textLabel(), false);
		}
	}

	public static void divider(UiCanvas canvas, int x1, int x2, int y, UiTheme theme) {
		canvas.hLine(x1, x2, y, theme.cardBorder());
	}

	public static void footerBar(UiCanvas canvas, Font font, String hint, int panelX, int panelW, int y, UiTheme theme) {
		canvas.hLine(panelX + theme.pad(), panelX + panelW - theme.pad(), y - 5, theme.cardBorder());
		if (hint != null && !hint.isEmpty()) {
			canvas.centeredText(font, hint, panelX + panelW / 2, y, theme.textMuted());
		}
	}
}
