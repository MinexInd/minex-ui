package net.minex.ui.widget;

import net.minecraft.network.chat.Component;
import net.minex.ui.platform.UiCanvas;
import net.minex.ui.platform.UiWidget;
import net.minex.ui.theme.UiTheme;

import java.util.List;
import java.util.function.Consumer;

public class UiScrollList<T> extends UiWidget {
	@FunctionalInterface
	public interface RowRenderer<T> {
		void render(UiCanvas canvas, T item, int x, int y, int width, int height, boolean hovered, boolean selected, UiTheme theme);
	}

	private static final int SCROLLBAR_W = 6;
	private static final int MIN_THUMB_H = 20;

	private List<T> items;
	private T selected;
	private final int itemHeight;
	private final Consumer<T> onSelect;
	private final RowRenderer<T> renderer;
	private int scrollOffset;
	private boolean scrolling;

	public UiScrollList(int x, int y, int width, int height, int itemHeight,
			List<T> items, T selected, Consumer<T> onSelect, RowRenderer<T> renderer) {
		super(x, y, width, height, Component.empty());
		this.itemHeight = Math.max(12, itemHeight);
		this.items = items != null ? items : List.of();
		this.selected = selected;
		this.onSelect = onSelect;
		this.renderer = renderer;
	}

	public List<T> items() {
		return items;
	}

	public void setItems(List<T> items, T selected) {
		this.items = items != null ? items : List.of();
		this.selected = selected;
		clampScroll();
	}

	public T selected() {
		return selected;
	}

	public void setSelected(T item) {
		this.selected = item;
		if (item == null) {
			return;
		}
		int idx = items.indexOf(item);
		if (idx < 0) {
			return;
		}
		int top = idx * itemHeight;
		int bottom = top + itemHeight;
		if (top < scrollOffset) {
			scrollOffset = top;
		} else if (bottom > scrollOffset + height - 2) {
			scrollOffset = bottom - (height - 2);
		}
		clampScroll();
	}

	public int scrollOffset() {
		return scrollOffset;
	}

	private int maxScroll() {
		return Math.max(0, items.size() * itemHeight - Math.max(0, height - 2));
	}

	private void clampScroll() {
		int max = maxScroll();
		if (scrollOffset < 0) {
			scrollOffset = 0;
		} else if (scrollOffset > max) {
			scrollOffset = max;
		}
	}

	private int thumbHeight() {
		int total = items.size() * itemHeight;
		int view = Math.max(1, height - 2);
		if (total <= 0) {
			return view;
		}
		return Math.max(MIN_THUMB_H, Math.min(view, (int) (view * ((float) view / total))));
	}

	private void scrollToThumbMouse(double mouseY) {
		int max = maxScroll();
		if (max <= 0 || items.isEmpty()) {
			return;
		}
		int thumbH = thumbHeight();
		double trackH = (height - 2) - thumbH;
		if (trackH <= 0) {
			return;
		}
		double relY = mouseY - (getY() + 1) - thumbH / 2.0;
		scrollOffset = (int) Math.max(0, Math.min(max, Math.round((relY / trackH) * max)));
	}

	@Override
	protected void draw(UiCanvas canvas, int mouseX, int mouseY) {
		clampScroll();
		UiTheme t = theme();
		int x = getX();
		int y = getY();
		int w = getWidth();
		int h = getHeight();
		int r = Math.min(2, cornerRadius());

		canvas.fillRounded(x, y, x + w, y + h, r, t.cardBg());

		int sbX = x + w - SCROLLBAR_W;
		canvas.fill(sbX, y + 3, sbX + SCROLLBAR_W - 2, y + h - 3, t.scrollbarBg());

		int max = maxScroll();
		if (max > 0 && !items.isEmpty()) {
			int thumbH = thumbHeight();
			int trackH = Math.max(1, h - 6);
			int clampedThumb = Math.min(trackH, thumbH);
			int thumbY = y + 3 + (int) ((trackH - clampedThumb) * ((float) scrollOffset / max));
			canvas.fillRounded(sbX, thumbY, sbX + SCROLLBAR_W - 2, thumbY + clampedThumb, r == 0 ? 0 : 1, t.scrollbarThumb());
		}

		int innerW = w - SCROLLBAR_W - 2;
		if (canvas.pushScissor(x + 2, y + 2, x + innerW, y + h - 2)) {
			try {
				for (int i = 0; i < items.size(); i++) {
					int entryY = y + 2 + i * itemHeight - scrollOffset;
					if (entryY + itemHeight < y + 2 || entryY > y + h - 2) {
						continue;
					}
					T item = items.get(i);
					boolean hovered = mouseX >= x + 2 && mouseX < x + innerW
						&& mouseY >= entryY && mouseY < entryY + itemHeight;
					boolean isSelected = item == selected;
					if (isSelected) {
						int topFill = UiCanvas.withAlpha(t.accent(), t.isLight() ? 0x38 : 0x52);
						int botFill = UiCanvas.withAlpha(t.accent(), t.isLight() ? 0x1E : 0x26);
						canvas.fillGradientRounded(x + 2, entryY + 1, x + innerW - 1, entryY + itemHeight - 1, r, topFill, botFill);
						canvas.outlineRounded(x + 2, entryY + 1, x + innerW - 1, entryY + itemHeight - 1, r, UiCanvas.withAlpha(t.accentHover(), 0xCC));
						canvas.topBevel(x + 2, entryY + 2, x + innerW - 1, r, t.topHighlight());
					} else if (hovered) {
						canvas.fillRounded(x + 2, entryY + 1, x + innerW - 1, entryY + itemHeight - 1, r, t.rowHover());
					}
					if (renderer != null) {
						renderer.render(canvas, item, x + 2, entryY, innerW - 3, itemHeight, hovered, isSelected, t);
					}
				}
			} finally {
				canvas.popScissor();
			}
		}

		canvas.outlineRounded(x, y, x + w, y + h, r, t.cardBorder());
	}

	@Override
	protected boolean handleClick(double mouseX, double mouseY, boolean left, boolean right) {
		if (!left || !isMouseOver(mouseX, mouseY)) {
			return false;
		}
		int innerW = getWidth() - SCROLLBAR_W - 2;
		int localX = (int) mouseX - getX();
		if (localX >= innerW) {
			if (maxScroll() > 0) {
				scrolling = true;
				scrollToThumbMouse(mouseY);
				return true;
			}
			return false;
		}
		int idx = ((int) mouseY - (getY() + 2) + scrollOffset) / itemHeight;
		if (idx >= 0 && idx < items.size()) {
			selected = items.get(idx);
			if (onSelect != null) {
				onSelect.accept(selected);
			}
			return true;
		}
		return false;
	}

	@Override
	protected boolean handleDrag(double mouseX, double mouseY, double deltaX, double deltaY, boolean left) {
		if (!scrolling || !left) {
			return false;
		}
		scrollToThumbMouse(mouseY);
		return true;
	}

	@Override
	protected boolean handleRelease(double mouseX, double mouseY, boolean left) {
		if (!scrolling) {
			return false;
		}
		scrolling = false;
		return true;
	}

	@Override
	protected boolean handleScroll(double mouseX, double mouseY, double vertical) {
		if (!isMouseOver(mouseX, mouseY) || vertical == 0.0) {
			return false;
		}
		scrollOffset -= (int) Math.signum(vertical) * itemHeight;
		clampScroll();
		return true;
	}
}
