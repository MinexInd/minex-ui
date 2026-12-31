package net.minex.ui.widget;

import net.minecraft.client.gui.Font;
import net.minex.ui.config.UiPreferences;
import net.minex.ui.platform.UiCanvas;
import net.minex.ui.theme.UiTheme;

public final class UiChrome {
	private UiChrome() {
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
}
