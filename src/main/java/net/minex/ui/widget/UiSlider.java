package net.minex.ui.widget;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;
import net.minex.ui.platform.UiCanvas;
import net.minex.ui.platform.UiInput;
import net.minex.ui.platform.UiWidget;
import net.minex.ui.theme.UiTheme;

import java.util.function.DoubleConsumer;
import java.util.function.DoubleFunction;

public class UiSlider extends UiWidget {
	private static final long DOUBLE_CLICK_MS = 320L;

	private double normalized;
	private final double defaultNormalized;
	private final DoubleFunction<String> formatter;
	private final DoubleConsumer onChange;
	private boolean dragging;
	private long lastClickMs;

	public UiSlider(int x, int y, int width, int height, String label,
			double initial, double defaultValue, DoubleFunction<String> formatter, DoubleConsumer onChange) {
		this(x, y, width, height, Component.literal(label), initial, defaultValue, formatter, onChange);
	}

	public UiSlider(int x, int y, int width, int height, Component label,
			double initial, double defaultValue, DoubleFunction<String> formatter, DoubleConsumer onChange) {
		super(x, y, width, height, label);
		this.normalized = clamp01(initial);
		this.defaultNormalized = clamp01(defaultValue);
		this.formatter = formatter != null ? formatter : v -> Math.round(v * 100.0) + "%";
		this.onChange = onChange;
	}

	public double value() {
		return normalized;
	}

	public void setValue(double value, boolean notify) {
		double next = clamp01(value);
		if (next != this.normalized) {
			this.normalized = next;
			if (notify && onChange != null) {
				onChange.accept(next);
			}
		}
	}

	private static double clamp01(double v) {
		return Math.max(0.0, Math.min(1.0, v));
	}

	private void setFromMouse(double mouseX) {
		double ratio = (mouseX - (getX() + 2)) / Math.max(1.0, getWidth() - 4.0);
		if (UiInput.isShiftDown()) {
			ratio = Math.round(ratio * 100.0) / 100.0;
		}
		setValue(ratio, true);
	}

	@Override
	protected void draw(UiCanvas canvas, int mouseX, int mouseY) {
		UiTheme t = theme();
		int x = getX();
		int y = getY();
		int w = getWidth();
		int h = getHeight();
		boolean hot = this.active && (highlighted() || dragging);

		canvas.fill(x, y, x + w, y + h, t.cardBg());
		canvas.outline(x, y, x + w, y + h, hot ? t.accent() : t.controlBorder());

		int fillW = (int) Math.round((w - 4) * normalized);
		if (fillW > 0) {
			canvas.fill(x + 2, y + 2, x + 2 + fillW, y + h - 2, hot ? t.accentHover() : t.accent());
		}

		int thumbX = x + 2 + fillW - 2;
		thumbX = Math.max(x + 2, Math.min(x + w - 6, thumbX));
		canvas.fill(thumbX, y + 1, thumbX + 4, y + h - 1, t.textPrimary());

		Font font = Minecraft.getInstance().font;
		int textY = y + (h - 8) / 2;
		String readout = formatter.apply(normalized);
		int readoutW = font.width(readout);

		canvas.text(font, getMessage(), x + 6, textY, t.textPrimary(), true);
		canvas.text(font, readout, x + w - readoutW - 6, textY, t.textPrimary(), true);
	}

	@Override
	protected boolean handleClick(double mouseX, double mouseY, boolean left, boolean right) {
		if (!isMouseOver(mouseX, mouseY)) {
			return false;
		}
		if (right) {
			setValue(defaultNormalized, true);
			return true;
		}
		if (!left) {
			return false;
		}
		long now = System.currentTimeMillis();
		if (now - lastClickMs <= DOUBLE_CLICK_MS) {
			lastClickMs = 0L;
			setValue(defaultNormalized, true);
			return true;
		}
		lastClickMs = now;
		dragging = true;
		setFromMouse(mouseX);
		return true;
	}

	@Override
	protected boolean handleDrag(double mouseX, double mouseY, double deltaX, double deltaY, boolean left) {
		if (!dragging || !left) {
			return false;
		}
		if (UiInput.isShiftDown()) {
			setValue(normalized + (deltaX / Math.max(1.0, getWidth())) * 0.25, true);
		} else {
			setFromMouse(mouseX);
		}
		return true;
	}

	@Override
	protected boolean handleRelease(double mouseX, double mouseY, boolean left) {
		if (!dragging) {
			return false;
		}
		dragging = false;
		return true;
	}

	@Override
	protected boolean handleScroll(double mouseX, double mouseY, double vertical) {
		if (!isMouseOver(mouseX, mouseY) || vertical == 0.0) {
			return false;
		}
		double step = UiInput.isShiftDown() ? 0.01 : 0.05;
		setValue(normalized + Math.signum(vertical) * step, true);
		return true;
	}
}
