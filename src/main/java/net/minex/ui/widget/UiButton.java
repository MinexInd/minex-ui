package net.minex.ui.widget;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;
import net.minex.ui.platform.UiCanvas;
import net.minex.ui.platform.UiWidget;
import net.minex.ui.theme.UiTheme;

public class UiButton extends UiWidget {
	public enum Style {
		DEFAULT,
		PRIMARY,
		DANGER,
		SUBTLE_DANGER
	}

	private final Style style;
	private final Runnable onPress;

	public UiButton(int x, int y, int width, int height, Component label, Style style, Runnable onPress) {
		super(x, y, width, height, label);
		this.style = style != null ? style : Style.DEFAULT;
		this.onPress = onPress;
	}

	public UiButton(int x, int y, int width, int height, Component label, Runnable onPress) {
		this(x, y, width, height, label, Style.DEFAULT, onPress);
	}

	public UiButton(int x, int y, int width, int height, String label, Style style, Runnable onPress) {
		this(x, y, width, height, Component.literal(label), style, onPress);
	}

	public UiButton(int x, int y, int width, int height, String label, Runnable onPress) {
		this(x, y, width, height, Component.literal(label), Style.DEFAULT, onPress);
	}

	@Override
	protected void draw(UiCanvas canvas, int mouseX, int mouseY) {
		UiTheme t = theme();
		int x = getX();
		int y = getY();
		int w = getWidth();
		int h = getHeight();
		boolean hot = this.active && highlighted();

		int bg = switch (style) {
			case PRIMARY -> hot ? t.accentHover() : t.accent();
			case DANGER -> hot ? t.dangerHover() : t.danger();
			case SUBTLE_DANGER -> (t.danger() & 0x00FFFFFF) | (hot ? 0x44000000 : 0x26000000);
			case DEFAULT -> hot ? t.controlHover() : t.controlBg();
		};
		int border = !this.active ? t.cardBorder() : switch (style) {
			case PRIMARY -> hot ? t.textPrimary() : t.accentHover();
			case SUBTLE_DANGER -> hot ? t.dangerHover() : t.danger();
			case DANGER -> hot ? t.textPrimary() : t.dangerHover();
			case DEFAULT -> hot ? t.textPrimary() : t.controlBorder();
		};
		int fg = this.active ? t.textPrimary() : t.textMuted();

		canvas.fill(x, y, x + w, y + h, bg);
		canvas.outline(x, y, x + w, y + h, border);

		Font font = Minecraft.getInstance().font;
		canvas.centeredText(font, getMessage(), x + w / 2, y + (h - 8) / 2, fg);
	}

	@Override
	protected boolean handleClick(double mouseX, double mouseY, boolean left, boolean right) {
		if (!left || !isMouseOver(mouseX, mouseY)) {
			return false;
		}
		if (onPress != null) {
			onPress.run();
		}
		return true;
	}
}
