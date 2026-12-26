package net.minex.ui.platform;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

public final class UiCanvas {
	private final GuiGraphicsExtractor ctx;
	private final int mouseX;
	private final int mouseY;

	public UiCanvas(GuiGraphicsExtractor ctx, int mouseX, int mouseY) {
		this.ctx = ctx;
		this.mouseX = mouseX;
		this.mouseY = mouseY;
	}

	public GuiGraphicsExtractor raw() {
		return ctx;
	}

	public int mouseX() {
		return mouseX;
	}

	public int mouseY() {
		return mouseY;
	}

	public static int opaque(int color) {
		return (color & 0xFF000000) == 0 ? (color | 0xFF000000) : color;
	}

	public void fill(int x1, int y1, int x2, int y2, int argb) {
		if (x2 <= x1 || y2 <= y1) {
			return;
		}
		ctx.fill(x1, y1, x2, y2, argb);
	}

	public void outline(int x1, int y1, int x2, int y2, int argb) {
		if (x2 <= x1 || y2 <= y1) {
			return;
		}
		ctx.fill(x1, y1, x2, y1 + 1, argb);
		ctx.fill(x1, y2 - 1, x2, y2, argb);
		ctx.fill(x1, y1, x1 + 1, y2, argb);
		ctx.fill(x2 - 1, y1, x2, y2, argb);
	}

	public void hLine(int x1, int x2, int y, int argb) {
		if (x2 <= x1) {
			return;
		}
		ctx.fill(x1, y, x2, y + 1, argb);
	}

	public void vLine(int x, int y1, int y2, int argb) {
		if (y2 <= y1) {
			return;
		}
		ctx.fill(x, y1, x + 1, y2, argb);
	}

	public void text(Font font, String text, int x, int y, int color) {
		ctx.text(font, text, x, y, opaque(color), true);
	}

	public void text(Font font, String text, int x, int y, int color, boolean shadow) {
		ctx.text(font, text, x, y, opaque(color), shadow);
	}

	public void text(Font font, Component text, int x, int y, int color) {
		ctx.text(font, text, x, y, opaque(color), true);
	}

	public void text(Font font, Component text, int x, int y, int color, boolean shadow) {
		ctx.text(font, text, x, y, opaque(color), shadow);
	}

	public void centeredText(Font font, String text, int centerX, int y, int color) {
		ctx.centeredText(font, text, centerX, y, opaque(color));
	}

	public void centeredText(Font font, Component text, int centerX, int y, int color) {
		ctx.centeredText(font, text, centerX, y, opaque(color));
	}

	public void item(ItemStack stack, int x, int y) {
		ctx.item(stack, x, y);
	}

	public boolean pushScissor(int x1, int y1, int x2, int y2) {
		if (x2 <= x1 || y2 <= y1) {
			return false;
		}
		ctx.enableScissor(x1, y1, x2, y2);
		return true;
	}

	public void popScissor() {
		ctx.disableScissor();
	}

	public void tooltip(Font font, String text, int x, int y, int bgArgb, int borderArgb, int textArgb) {
		int w = font.width(text) + 8;
		int h = 14;
		int tx = x + 8;
		int ty = y - h - 2;
		if (ty < 2) {
			ty = y + 12;
		}
		fill(tx, ty, tx + w, ty + h, bgArgb);
		outline(tx, ty, tx + w, ty + h, borderArgb);
		text(font, text, tx + 4, ty + 3, textArgb, false);
	}
}
