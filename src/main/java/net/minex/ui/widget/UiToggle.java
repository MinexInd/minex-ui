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
		boolean hot = this.active && highlighted();

		canvas.fill(x, y, x + w, y + h, hot ? t.controlHover() : t.controlBg());
		canvas.outline(x, y, x + w, y + h, value ? t.accent() : t.controlBorder());

		int trackW = 24;
		int trackH = Math.min(12, Math.max(8, h - 6));
		int trackX = x + w - trackW - 5;
		int trackY = y + (h - trackH) / 2;

		canvas.fill(trackX, trackY, trackX + trackW, trackY + trackH, value ? t.accent() : t.cardBg());
		canvas.outline(trackX, trackY, trackX + trackW, trackY + trackH, value ? t.accentHover() : t.controlBorder());

		int thumbSize = trackH - 4;
		int thumbX = value ? trackX + trackW - thumbSize - 2 : trackX + 2;
		canvas.fill(thumbX, trackY + 2, thumbX + thumbSize, trackY + 2 + thumbSize, t.textPrimary());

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
