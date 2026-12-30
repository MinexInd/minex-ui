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
		int r = Math.min(2, cornerRadius());
		boolean hot = this.active && highlighted();

		if (style == Style.PRIMARY && this.active) {
			int top = hot ? t.accentHover() : UiCanvas.lerpColor(t.accentHover(), t.accent(), 0.25f);
			int bot = hot ? t.accent() : UiCanvas.lerpColor(t.accent(), 0xFF000000, 0.14f);
			canvas.fillGradientRounded(x, y, x + w, y + h, r, top, bot);
			canvas.outlineRounded(x, y, x + w, y + h, r, hot ? t.textPrimary() : t.accentHover());
			canvas.topBevel(x, y + 1, x + w, r, 0x33FFFFFF);
		} else {
			int bg = switch (style) {
				case PRIMARY -> t.cardBg();
				case DANGER -> hot ? t.dangerHover() : t.danger();
				case SUBTLE_DANGER -> UiCanvas.withAlpha(t.danger(), hot ? 0x44 : 0x24);
				case DEFAULT -> hot ? t.controlHover() : t.controlBg();
			};
			int border = !this.active ? t.cardBorder() : switch (style) {
				case SUBTLE_DANGER -> hot ? t.dangerHover() : t.danger();
				case DANGER -> hot ? t.textPrimary() : t.dangerHover();
				default -> hot ? t.textMuted() : t.controlBorder();
			};
			canvas.fillRounded(x, y, x + w, y + h, r, bg);
			canvas.outlineRounded(x, y, x + w, y + h, r, border);
			if (this.active && style == Style.DEFAULT) {
				canvas.topBevel(x, y + 1, x + w, r, t.topHighlight());
			}
		}

		int fg = !this.active ? t.textMuted() : (style == Style.PRIMARY || style == Style.DANGER ? 0xFFFFFFFF : t.textPrimary());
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
