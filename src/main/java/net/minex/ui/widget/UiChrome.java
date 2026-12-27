package net.minex.ui.widget;

import net.minecraft.client.gui.Font;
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
		canvas.fill(x + 2, y + 2, x + w + 2, y + h + 2, 0x44000000);
		canvas.fill(x, y, x + w, y + h, theme.panelBg());
		canvas.outline(x, y, x + w, y + h, theme.panelAccent());
	}

	public static void sectionCard(UiCanvas canvas, Font font, String title, int x, int y, int w, int h, UiTheme theme) {
		canvas.fill(x, y, x + w, y + h, theme.cardBg());
		canvas.outline(x, y, x + w, y + h, theme.cardBorder());
		if (title != null && !title.isEmpty()) {
			canvas.text(font, title, x + 6, y - 11, theme.textLabel(), false);
		}
	}

	public static void divider(UiCanvas canvas, int x1, int x2, int y, UiTheme theme) {
		canvas.hLine(x1, x2, y, theme.cardBorder());
	}

	public static void footerBar(UiCanvas canvas, Font font, String hint, int panelX, int panelW, int y, UiTheme theme) {
		canvas.hLine(panelX + theme.pad(), panelX + panelW - theme.pad(), y - 5, 0x33FFFFFF);
		if (hint != null && !hint.isEmpty()) {
			canvas.centeredText(font, hint, panelX + panelW / 2, y, theme.textMuted());
		}
	}
}
