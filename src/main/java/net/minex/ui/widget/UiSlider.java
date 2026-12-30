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
import java.util.function.DoubleSupplier;

public class UiSlider extends UiWidget {
	private static final long DOUBLE_CLICK_MS = 320L;

	private double normalized;
	private final DoubleSupplier getter;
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
		this.getter = null;
		this.defaultNormalized = clamp01(defaultValue);
		this.formatter = formatter != null ? formatter : v -> Math.round(v * 100.0) + "%";
		this.onChange = onChange;
	}

	public UiSlider(int x, int y, int width, int height, String label,
			DoubleSupplier getter, double defaultValue, DoubleFunction<String> formatter, DoubleConsumer onChange) {
		this(x, y, width, height, Component.literal(label), getter, defaultValue, formatter, onChange);
	}

	public UiSlider(int x, int y, int width, int height, Component label,
			DoubleSupplier getter, double defaultValue, DoubleFunction<String> formatter, DoubleConsumer onChange) {
		super(x, y, width, height, label);
		this.getter = getter;
		this.normalized = getter != null ? clamp01(getter.getAsDouble()) : clamp01(defaultValue);
		this.defaultNormalized = clamp01(defaultValue);
		this.formatter = formatter != null ? formatter : v -> Math.round(v * 100.0) + "%";
		this.onChange = onChange;
	}

	public double value() {
		return getter != null ? clamp01(getter.getAsDouble()) : normalized;
	}

	public void setValue(double value, boolean notify) {
		double next = clamp01(value);
		if (next != value()) {
			this.normalized = next;
			if (notify && onChange != null) {
				onChange.accept(next);
			}
		}
	}

	private static double clamp01(double v) {
		return Math.max(0.0, Math.min(1.0, v));
	}

	private int trackLeft() {
		Font font = Minecraft.getInstance().font;
		String label = getMessage().getString();
		int labelW = label.isEmpty() ? 0 : Math.min(getWidth() / 2 - 8, font.width(label) + 8);
		return getX() + labelW;
	}

	private int trackRight() {
		return getX() + getWidth() - 32;
	}

	private void setFromMouse(double mouseX) {
		int left = trackLeft();
		int right = Math.max(left + 10, trackRight());
		double ratio = (mouseX - left) / (double) (right - left);
		if (UiInput.isShiftDown()) {
			ratio = Math.round(ratio * 100.0) / 100.0;
		}
		setValue(ratio, true);
	}

	@Override
	protected void draw(UiCanvas canvas, int mouseX, int mouseY) {
		UiTheme t = theme();
		Font font = Minecraft.getInstance().font;
		int x = getX();
		int y = getY();
		int w = getWidth();
		int h = getHeight();
		int r = cornerRadius() == 0 ? 0 : 1;
		boolean hot = this.active && (highlighted() || dragging);
		double cur = value();

		int textY = y + (h - 8) / 2;
		canvas.text(font, getMessage(), x, textY, hot ? t.textPrimary() : t.textMuted(), false);

		String readout = formatter.apply(cur);
		int readoutW = font.width(readout);
		canvas.text(font, readout, x + w - readoutW, textY, t.textPrimary(), false);

		int tLeft = trackLeft();
		int tRight = Math.max(tLeft + 10, trackRight());
		int tW = tRight - tLeft;
		int trackH = 4;
		int trackY = y + (h - trackH) / 2;

		canvas.fillRounded(tLeft, trackY, tRight, trackY + trackH, r, t.scrollbarBg());
		canvas.outlineRounded(tLeft, trackY, tRight, trackY + trackH, r, t.controlBorder());

		int fillW = (int) Math.round(tW * cur);
		if (fillW > 0) {
			canvas.fillRounded(tLeft, trackY, tLeft + fillW, trackY + trackH, r, t.accent());
		}

		int knobSize = hot ? 10 : 8;
		int knobX = Math.max(tLeft, Math.min(tRight - knobSize, tLeft + fillW - knobSize / 2));
		int knobY = y + (h - knobSize) / 2;
		canvas.fillRounded(knobX, knobY, knobX + knobSize, knobY + knobSize, r, t.isLight() ? t.textPrimary() : 0xFFFFFFFF);
		canvas.outlineRounded(knobX, knobY, knobX + knobSize, knobY + knobSize, r, hot ? t.accentHover() : t.accent());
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
			int span = Math.max(10, trackRight() - trackLeft());
			setValue(value() + (deltaX / span) * 0.25, true);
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
		setValue(value() + Math.signum(vertical) * step, true);
		return true;
	}
}
