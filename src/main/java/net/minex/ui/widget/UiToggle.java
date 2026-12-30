package net.minex.ui.widget;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;
import net.minex.ui.platform.UiCanvas;
import net.minex.ui.platform.UiWidget;
import net.minex.ui.theme.UiTheme;

import java.util.function.Consumer;

public class UiToggle extends UiWidget {
	private boolean value;
	private final Consumer<Boolean> onChange;
	private boolean showBadge = true;

	public UiToggle(int x, int y, int width, int height, String label, boolean initial, Consumer<Boolean> onChange) {
		this(x, y, width, height, Component.literal(label), initial, onChange);
	}

	public UiToggle(int x, int y, int width, int height, Component label, boolean initial, Consumer<Boolean> onChange) {
		super(x, y, width, height, label);
		this.value = initial;
		this.onChange = onChange;
	}

	public boolean value() {
		return value;
	}

	public void setValue(boolean value) {
		this.value = value;
	}

	public void setShowBadge(boolean showBadge) {
		this.showBadge = showBadge;
	}

	private void toggle() {
		this.value = !this.value;
		if (onChange != null) {
			onChange.accept(this.value);
		}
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

		canvas.fillRounded(x, y, x + w, y + h, r, hot ? t.controlHover() : t.controlBg());
		canvas.outlineRounded(x, y, x + w, y + h, r, value ? t.accent() : t.controlBorder());

		int trackW = 22;
		int trackH = Math.min(11, Math.max(8, h - 7));
		int trackX = x + w - trackW - 5;
		int trackY = y + (h - trackH) / 2;
		int pillR = cornerRadius() == 0 ? 0 : Math.min(2, cornerRadius());

		if (value) {
			canvas.fillGradientRounded(trackX, trackY, trackX + trackW, trackY + trackH, pillR, t.accentHover(), t.accent());
			canvas.outlineRounded(trackX, trackY, trackX + trackW, trackY + trackH, pillR, t.accentHover());
		} else {
			canvas.fillRounded(trackX, trackY, trackX + trackW, trackY + trackH, pillR, t.cardBg());
			canvas.outlineRounded(trackX, trackY, trackX + trackW, trackY + trackH, pillR, t.controlBorder());
		}

		int thumbSize = Math.max(4, trackH - 4);
		int thumbX = value ? trackX + trackW - thumbSize - 2 : trackX + 2;
		int thumbColor = value ? 0xFFFFFFFF : t.textPrimary();
		canvas.fillRounded(thumbX, trackY + 2, thumbX + thumbSize, trackY + 2 + thumbSize, pillR == 0 ? 0 : 1, thumbColor);

		Font font = Minecraft.getInstance().font;
		int textY = y + (h - 8) / 2;
		canvas.text(font, getMessage(), x + 6, textY, value ? t.textPrimary() : t.textMuted(), false);

		if (showBadge) {
			String badge = value ? "ON" : "OFF";
			int badgeW = font.width(badge);
			int badgeX = trackX - badgeW - 5;
			if (badgeX > x + 6 + font.width(getMessage()) + 2) {
				canvas.text(font, badge, badgeX, textY, value ? t.textLabel() : t.textMuted(), false);
			}
		}
	}

	@Override
	protected boolean handleClick(double mouseX, double mouseY, boolean left, boolean right) {
		if (!left || !isMouseOver(mouseX, mouseY)) {
			return false;
		}
		toggle();
		return true;
	}
}
