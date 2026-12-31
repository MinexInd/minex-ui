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

	public static int withAlpha(int color, int alpha) {
		int a = Math.max(0, Math.min(255, alpha));
		return (a << 24) | (color & 0x00FFFFFF);
	}

	public static int lerpColor(int top, int bottom, float t) {
		float f = Math.max(0f, Math.min(1f, t));
		int a = Math.round(((top >>> 24) & 0xFF) * (1f - f) + ((bottom >>> 24) & 0xFF) * f);
		int r = Math.round(((top >>> 16) & 0xFF) * (1f - f) + ((bottom >>> 16) & 0xFF) * f);
		int g = Math.round(((top >>> 8) & 0xFF) * (1f - f) + ((bottom >>> 8) & 0xFF) * f);
		int b = Math.round((top & 0xFF) * (1f - f) + (bottom & 0xFF) * f);
		return (a << 24) | (r << 16) | (g << 8) | b;
	}

	public static int[] cornerInsets(int radius, int width, int height) {
		int maxR = Math.min(width / 2, height / 2);
		int r = Math.min(Math.max(0, radius), Math.min(4, maxR));
		if (r <= 0) {
			return new int[0];
		}
		if (r == 1) {
			return new int[]{1};
		}
		if (r == 2) {
			return new int[]{2, 1};
		}
		return new int[]{3, 1, 1};
	}

	public void fill(int x1, int y1, int x2, int y2, int argb) {
		if (x2 <= x1 || y2 <= y1) {
			return;
		}
		ctx.fill(x1, y1, x2, y2, argb);
	}

	public void fillGradient(int x1, int y1, int x2, int y2, int topArgb, int bottomArgb) {
		if (x2 <= x1 || y2 <= y1) {
			return;
		}
		ctx.fillGradient(x1, y1, x2, y2, topArgb, bottomArgb);
	}

	public void fillRounded(int x1, int y1, int x2, int y2, int radius, int argb) {
		int w = x2 - x1;
		int h = y2 - y1;
		if (w <= 0 || h <= 0) {
			return;
		}
		int[] insets = cornerInsets(radius, w, h);
		if (insets.length == 0) {
			ctx.fill(x1, y1, x2, y2, argb);
			return;
		}
		for (int i = 0; i < insets.length; i++) {
			int in = insets[i];
			ctx.fill(x1 + in, y1 + i, x2 - in, y1 + i + 1, argb);
			ctx.fill(x1 + in, y2 - i - 1, x2 - in, y2 - i, argb);
		}
		if (y2 - insets.length > y1 + insets.length) {
			ctx.fill(x1, y1 + insets.length, x2, y2 - insets.length, argb);
		}
	}

	public void fillGradientRounded(int x1, int y1, int x2, int y2, int radius, int topArgb, int bottomArgb) {
		int w = x2 - x1;
		int h = y2 - y1;
		if (w <= 0 || h <= 0) {
			return;
		}
		int[] insets = cornerInsets(radius, w, h);
		if (insets.length == 0) {
			ctx.fillGradient(x1, y1, x2, y2, topArgb, bottomArgb);
			return;
		}
		for (int i = 0; i < insets.length; i++) {
			int in = insets[i];
			float tTop = i / (float) Math.max(1, h - 1);
			float tBot = (h - 1 - i) / (float) Math.max(1, h - 1);
			ctx.fill(x1 + in, y1 + i, x2 - in, y1 + i + 1, lerpColor(topArgb, bottomArgb, tTop));
			ctx.fill(x1 + in, y2 - i - 1, x2 - in, y2 - i, lerpColor(topArgb, bottomArgb, tBot));
		}
		int midTop = y1 + insets.length;
		int midBot = y2 - insets.length;
		if (midBot > midTop) {
			float tStart = insets.length / (float) Math.max(1, h - 1);
			float tEnd = (h - insets.length) / (float) Math.max(1, h - 1);
			ctx.fillGradient(x1, midTop, x2, midBot,
				lerpColor(topArgb, bottomArgb, tStart),
				lerpColor(topArgb, bottomArgb, tEnd));
		}
	}

	public void outline(int x1, int y1, int x2, int y2, int argb) {
		if (x2 <= x1 || y2 <= y1) {
			return;
		}
		ctx.fill(x1, y1, x2, y1 + 1, argb);
		ctx.fill(x1, y2 - 1, x2, y2, argb);
		ctx.fill(x1, y1 + 1, x1 + 1, y2 - 1, argb);
		ctx.fill(x2 - 1, y1 + 1, x2, y2 - 1, argb);
	}

	public void outlineRounded(int x1, int y1, int x2, int y2, int radius, int argb) {
		int w = x2 - x1;
		int h = y2 - y1;
		if (w <= 0 || h <= 0) {
			return;
		}
		int[] insets = cornerInsets(radius, w, h);
		if (insets.length == 0) {
			outline(x1, y1, x2, y2, argb);
			return;
		}
		int topIn = insets[0];
		ctx.fill(x1 + topIn, y1, x2 - topIn, y1 + 1, argb);
		ctx.fill(x1 + topIn, y2 - 1, x2 - topIn, y2, argb);
		for (int i = 1; i < insets.length; i++) {
			int cur = insets[i];
			int prev = insets[i - 1];
			int seg = Math.max(1, prev - cur);
			ctx.fill(x1 + cur, y1 + i, x1 + cur + seg, y1 + i + 1, argb);
			ctx.fill(x2 - cur - seg, y1 + i, x2 - cur, y1 + i + 1, argb);
			ctx.fill(x1 + cur, y2 - i - 1, x1 + cur + seg, y2 - i, argb);
			ctx.fill(x2 - cur - seg, y2 - i - 1, x2 - cur, y2 - i, argb);
		}
		int sideTop = y1 + insets.length;
		int sideBot = y2 - insets.length;
		if (sideBot > sideTop) {
			ctx.fill(x1, sideTop, x1 + 1, sideBot, argb);
			ctx.fill(x2 - 1, sideTop, x2, sideBot, argb);
		}
	}

	public void softShadow(int x, int y, int w, int h, int radius) {
		fillRounded(x + 2, y + 3, x + w + 2, y + h + 3, radius, 0x16000000);
		fillRounded(x + 1, y + 2, x + w + 1, y + h + 2, radius, 0x22000000);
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
		ctx.text(font, text, x, y, opaque(color), false);
	}

	public void text(Font font, String text, int x, int y, int color, boolean shadow) {
		ctx.text(font, text, x, y, opaque(color), shadow);
	}

	public void text(Font font, Component text, int x, int y, int color) {
		ctx.text(font, text, x, y, opaque(color), false);
	}

	public void text(Font font, Component text, int x, int y, int color, boolean shadow) {
		ctx.text(font, text, x, y, opaque(color), shadow);
	}

	public void centeredText(Font font, String text, int centerX, int y, int color) {
		centeredText(font, text, centerX, y, color, false);
	}

	public void centeredText(Font font, String text, int centerX, int y, int color, boolean shadow) {
		text(font, text, centerX - font.width(text) / 2, y, color, shadow);
	}

	public void centeredText(Font font, Component text, int centerX, int y, int color) {
		centeredText(font, text, centerX, y, color, false);
	}

	public void centeredText(Font font, Component text, int centerX, int y, int color, boolean shadow) {
		text(font, text, centerX - font.width(text) / 2, y, color, shadow);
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
		fillRounded(tx, ty, tx + w, ty + h, 1, bgArgb);
		outlineRounded(tx, ty, tx + w, ty + h, 1, borderArgb);
		text(font, text, tx + 4, ty + 3, textArgb, false);
	}
}
