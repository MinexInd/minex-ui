package net.minex.ui.widget;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;
import net.minex.ui.platform.UiCanvas;
import net.minex.ui.platform.UiWidget;
import net.minex.ui.theme.UiTheme;

import java.util.function.Consumer;

public class UiSwatchPicker extends UiWidget {
	private static final int SWATCH_SIZE = 16;
	private static final int SWATCH_GAP = 2;
	private static final int COLS = 8;
	private static final int STYLE_BTN_SIZE = 18;
	private static final int STYLE_GAP = 2;
	private static final int SECTION_GAP = 6;
	private static final int DOCK_PAD = 6;
	private static final int DOCK_HEADER_H = 12;
	private static final int DOCK_STYLE_H = 16;

	private static final ChatFormatting[] COLORS = {
		ChatFormatting.BLACK, ChatFormatting.DARK_BLUE, ChatFormatting.DARK_GREEN, ChatFormatting.DARK_AQUA,
		ChatFormatting.DARK_RED, ChatFormatting.DARK_PURPLE, ChatFormatting.GOLD, ChatFormatting.GRAY,
		ChatFormatting.DARK_GRAY, ChatFormatting.BLUE, ChatFormatting.GREEN, ChatFormatting.AQUA,
		ChatFormatting.RED, ChatFormatting.LIGHT_PURPLE, ChatFormatting.YELLOW, ChatFormatting.WHITE
	};

	private static final String[] STYLE_CODES = {"&l", "&o", "&n", "&m", "&k", "&r"};
	private static final String[] STYLE_LABELS = {"\u00A7lB", "\u00A7oI", "\u00A7nU", "\u00A7mS", "\u00A7kO", "r"};
	private static final String[] STYLE_NAMES = {"Bold", "Italic", "Underline", "Strike", "Obfuscated", "Reset"};

	private final boolean showStyles;
	private final boolean docked;
	private final Consumer<String> onPick;
	private String hoveredTip;
	private int hoveredX;
	private int hoveredY;

	private ChatFormatting activeColor;
	private boolean activeBold;
	private boolean activeItalic;
	private boolean activeUnderline;
	private boolean activeStrike;
	private boolean activeObfuscated;

	public UiSwatchPicker(int x, int y, boolean showStyles, Consumer<String> onPick) {
		super(x, y, computeWidth(showStyles), 2 * SWATCH_SIZE + SWATCH_GAP, Component.empty());
		this.showStyles = showStyles;
		this.docked = false;
		this.onPick = onPick;
	}

	private UiSwatchPicker(int x, int y, int width, Consumer<String> onPick) {
		super(x, y, width, dockedHeight(width), Component.empty());
		this.showStyles = true;
		this.docked = true;
		this.onPick = onPick;
	}

	public static UiSwatchPicker docked(int x, int y, int width, Consumer<String> onPick) {
		return new UiSwatchPicker(x, y, width, onPick);
	}

	public static int dockedHeight(int width) {
		int cell = dockedCellSize(width);
		return DOCK_PAD + DOCK_HEADER_H + 2 * cell + SWATCH_GAP + 4 + DOCK_STYLE_H + DOCK_PAD;
	}

	private static int dockedCellSize(int width) {
		int innerW = Math.max(80, width - DOCK_PAD * 2);
		return Math.max(10, Math.min(20, (innerW - (COLS - 1) * SWATCH_GAP) / COLS));
	}

	public static int computeWidth(boolean showStyles) {
		int palW = COLS * (SWATCH_SIZE + SWATCH_GAP) - SWATCH_GAP;
		if (!showStyles) {
			return palW;
		}
		int styleW = STYLE_CODES.length * (STYLE_BTN_SIZE + STYLE_GAP) - STYLE_GAP;
		return palW + SECTION_GAP + styleW;
	}

	public int styleStartX() {
		if (docked) {
			return getX() + DOCK_PAD;
		}
		int palW = COLS * (SWATCH_SIZE + SWATCH_GAP) - SWATCH_GAP;
		return getX() + palW + SECTION_GAP;
	}

	public void setActiveState(ChatFormatting color, boolean bold, boolean italic,
			boolean underline, boolean strike, boolean obfuscated) {
		this.activeColor = color;
		this.activeBold = bold;
		this.activeItalic = italic;
		this.activeUnderline = underline;
		this.activeStrike = strike;
		this.activeObfuscated = obfuscated;
	}

	public void drawTooltip(UiCanvas canvas) {
		if (hoveredTip != null) {
			UiTheme t = theme();
			canvas.tooltip(Minecraft.getInstance().font, hoveredTip, hoveredX, hoveredY,
				t.tooltipBg(), t.tooltipBorder(), t.textPrimary());
		}
	}

	@Override
	protected void draw(UiCanvas canvas, int mouseX, int mouseY) {
		hoveredTip = null;
		if (docked) {
			drawDocked(canvas, mouseX, mouseY);
		} else {
			drawInline(canvas, mouseX, mouseY);
		}
	}

	private void drawInline(UiCanvas canvas, int mouseX, int mouseY) {
		UiTheme t = theme();
		int sx = getX();
		int sy = getY();

		for (int i = 0; i < COLORS.length; i++) {
			int col = i % COLS;
			int row = i / COLS;
			int cx = sx + col * (SWATCH_SIZE + SWATCH_GAP);
			int cy = sy + row * (SWATCH_SIZE + SWATCH_GAP);
			boolean hot = mouseX >= cx && mouseX < cx + SWATCH_SIZE && mouseY >= cy && mouseY < cy + SWATCH_SIZE;
			boolean active = COLORS[i] == activeColor;
			if (hot) {
				hoveredTip = colorName(COLORS[i]) + " (&" + colorCode(COLORS[i]) + ")";
				hoveredX = mouseX;
				hoveredY = mouseY;
			}
			canvas.fill(cx, cy, cx + SWATCH_SIZE, cy + SWATCH_SIZE,
				(hot || active) ? t.textPrimary() : t.controlBg());
			int argb = UiCanvas.opaque(colorRgb(COLORS[i]));
			canvas.fill(cx + 2, cy + 2, cx + SWATCH_SIZE - 2, cy + SWATCH_SIZE - 2, argb);
		}

		if (showStyles) {
			Font font = Minecraft.getInstance().font;
			int bxStart = styleStartX();
			for (int i = 0; i < STYLE_CODES.length; i++) {
				int bx = bxStart + i * (STYLE_BTN_SIZE + STYLE_GAP);
				boolean hot = mouseX >= bx && mouseX < bx + STYLE_BTN_SIZE
					&& mouseY >= sy && mouseY < sy + STYLE_BTN_SIZE;
				boolean active = isStyleActive(i);
				if (hot) {
					hoveredTip = STYLE_NAMES[i] + " (" + STYLE_CODES[i] + ")";
					hoveredX = mouseX;
					hoveredY = mouseY;
				}
				canvas.fill(bx, sy, bx + STYLE_BTN_SIZE, sy + STYLE_BTN_SIZE,
					active ? t.selectedFill() : (hot ? t.controlHover() : t.controlBg()));
				canvas.outline(bx, sy, bx + STYLE_BTN_SIZE, sy + STYLE_BTN_SIZE,
					active ? t.accent() : (hot ? t.textPrimary() : t.controlBorder()));
				canvas.centeredText(font, STYLE_LABELS[i], bx + STYLE_BTN_SIZE / 2, sy + 5, t.textPrimary());
			}
		}
	}

	private void drawDocked(UiCanvas canvas, int mouseX, int mouseY) {
		UiTheme t = theme();
		Font font = Minecraft.getInstance().font;
		int x = getX();
		int y = getY();
		int w = getWidth();
		int h = getHeight();
		int innerX = x + DOCK_PAD;
		int innerW = Math.max(80, w - DOCK_PAD * 2);

		canvas.fill(x, y, x + w, y + h, t.cardBg());
		canvas.outline(x, y, x + w, y + h, t.cardBorder());
		canvas.text(font, "COLORS & STYLES", innerX, y + DOCK_PAD, t.textLabel(), false);

		int cell = dockedCellSize(w);
		int gridW = COLS * cell + (COLS - 1) * SWATCH_GAP;
		int gridX = innerX + Math.max(0, (innerW - gridW) / 2);
		int gridY = y + DOCK_PAD + DOCK_HEADER_H;

		for (int i = 0; i < COLORS.length; i++) {
			int col = i % COLS;
			int row = i / COLS;
			int cx = gridX + col * (cell + SWATCH_GAP);
			int cy = gridY + row * (cell + SWATCH_GAP);
			boolean hot = mouseX >= cx && mouseX < cx + cell && mouseY >= cy && mouseY < cy + cell;
			boolean active = COLORS[i] == activeColor;
			if (hot) {
				hoveredTip = colorName(COLORS[i]) + " (&" + colorCode(COLORS[i]) + ")";
				hoveredX = mouseX;
				hoveredY = mouseY;
			}
			canvas.fill(cx, cy, cx + cell, cy + cell,
				active ? t.textPrimary() : (hot ? t.textMuted() : t.controlBorder()));
			canvas.fill(cx + 1, cy + 1, cx + cell - 1, cy + cell - 1, UiCanvas.opaque(colorRgb(COLORS[i])));
		}

		int styleY = gridY + 2 * cell + SWATCH_GAP + 4;
		int count = STYLE_CODES.length;
		int btnW = (innerW - (count - 1) * STYLE_GAP) / count;
		for (int i = 0; i < count; i++) {
			int bx = innerX + i * (btnW + STYLE_GAP);
			int bw = (i == count - 1) ? (innerX + innerW - bx) : btnW;
			boolean hot = mouseX >= bx && mouseX < bx + bw && mouseY >= styleY && mouseY < styleY + DOCK_STYLE_H;
			boolean active = isStyleActive(i);
			if (hot) {
				hoveredTip = STYLE_NAMES[i] + " (" + STYLE_CODES[i] + ")";
				hoveredX = mouseX;
				hoveredY = mouseY;
			}
			canvas.fill(bx, styleY, bx + bw, styleY + DOCK_STYLE_H,
				active ? t.selectedFill() : (hot ? t.controlHover() : t.controlBg()));
			canvas.outline(bx, styleY, bx + bw, styleY + DOCK_STYLE_H,
				active ? t.accent() : (hot ? t.textPrimary() : t.controlBorder()));
			canvas.centeredText(font, STYLE_LABELS[i], bx + bw / 2, styleY + (DOCK_STYLE_H - 8) / 2, t.textPrimary());
		}
	}

	private boolean isStyleActive(int index) {
		return switch (index) {
			case 0 -> activeBold;
			case 1 -> activeItalic;
			case 2 -> activeUnderline;
			case 3 -> activeStrike;
			case 4 -> activeObfuscated;
			default -> false;
		};
	}

	public boolean clickAt(double mouseX, double mouseY) {
		if (!isMouseOver(mouseX, mouseY) || onPick == null) {
			return false;
		}
		if (docked) {
			return clickDocked(mouseX, mouseY);
		}
		return clickInline(mouseX, mouseY);
	}

	private boolean clickInline(double mouseX, double mouseY) {
		int sx = getX();
		int sy = getY();

		for (int i = 0; i < COLORS.length; i++) {
			int col = i % COLS;
			int row = i / COLS;
			int cx = sx + col * (SWATCH_SIZE + SWATCH_GAP);
			int cy = sy + row * (SWATCH_SIZE + SWATCH_GAP);
			if (mouseX >= cx && mouseX < cx + SWATCH_SIZE && mouseY >= cy && mouseY < cy + SWATCH_SIZE) {
				char code = colorCode(COLORS[i]);
				if (code != '\0') {
					onPick.accept("&" + code);
					return true;
				}
			}
		}

		if (showStyles) {
			int bxStart = styleStartX();
			for (int i = 0; i < STYLE_CODES.length; i++) {
				int bx = bxStart + i * (STYLE_BTN_SIZE + STYLE_GAP);
				if (mouseX >= bx && mouseX < bx + STYLE_BTN_SIZE
					&& mouseY >= sy && mouseY < sy + STYLE_BTN_SIZE) {
					onPick.accept(STYLE_CODES[i]);
					return true;
				}
			}
		}
		return false;
	}

	private boolean clickDocked(double mouseX, double mouseY) {
		int x = getX();
		int y = getY();
		int w = getWidth();
		int innerX = x + DOCK_PAD;
		int innerW = Math.max(80, w - DOCK_PAD * 2);

		int cell = dockedCellSize(w);
		int gridW = COLS * cell + (COLS - 1) * SWATCH_GAP;
		int gridX = innerX + Math.max(0, (innerW - gridW) / 2);
		int gridY = y + DOCK_PAD + DOCK_HEADER_H;

		for (int i = 0; i < COLORS.length; i++) {
			int col = i % COLS;
			int row = i / COLS;
			int cx = gridX + col * (cell + SWATCH_GAP);
			int cy = gridY + row * (cell + SWATCH_GAP);
			if (mouseX >= cx && mouseX < cx + cell && mouseY >= cy && mouseY < cy + cell) {
				char code = colorCode(COLORS[i]);
				if (code != '\0') {
					onPick.accept("&" + code);
					return true;
				}
			}
		}

		int styleY = gridY + 2 * cell + SWATCH_GAP + 4;
		int count = STYLE_CODES.length;
		int btnW = (innerW - (count - 1) * STYLE_GAP) / count;
		for (int i = 0; i < count; i++) {
			int bx = innerX + i * (btnW + STYLE_GAP);
			int bw = (i == count - 1) ? (innerX + innerW - bx) : btnW;
			if (mouseX >= bx && mouseX < bx + bw && mouseY >= styleY && mouseY < styleY + DOCK_STYLE_H) {
				onPick.accept(STYLE_CODES[i]);
				return true;
			}
		}
		return false;
	}

	@Override
	protected boolean handleClick(double mouseX, double mouseY, boolean left, boolean right) {
		return left && clickAt(mouseX, mouseY);
	}

	private static char colorCode(ChatFormatting f) {
		return switch (f) {
			case BLACK -> '0';
			case DARK_BLUE -> '1';
			case DARK_GREEN -> '2';
			case DARK_AQUA -> '3';
			case DARK_RED -> '4';
			case DARK_PURPLE -> '5';
			case GOLD -> '6';
			case GRAY -> '7';
			case DARK_GRAY -> '8';
			case BLUE -> '9';
			case GREEN -> 'a';
			case AQUA -> 'b';
			case RED -> 'c';
			case LIGHT_PURPLE -> 'd';
			case YELLOW -> 'e';
			case WHITE -> 'f';
			default -> '\0';
		};
	}

	private static int colorRgb(ChatFormatting f) {
		return switch (f) {
			case BLACK -> 0x000000;
			case DARK_BLUE -> 0x0000AA;
			case DARK_GREEN -> 0x00AA00;
			case DARK_AQUA -> 0x00AAAA;
			case DARK_RED -> 0xAA0000;
			case DARK_PURPLE -> 0xAA00AA;
			case GOLD -> 0xFFAA00;
			case GRAY -> 0xAAAAAA;
			case DARK_GRAY -> 0x555555;
			case BLUE -> 0x5555FF;
			case GREEN -> 0x55FF55;
			case AQUA -> 0x55FFFF;
			case RED -> 0xFF5555;
			case LIGHT_PURPLE -> 0xFF55FF;
			case YELLOW -> 0xFFFF55;
			case WHITE -> 0xFFFFFF;
			default -> 0xFFFFFF;
		};
	}

	private static String colorName(ChatFormatting f) {
		return switch (f) {
			case BLACK -> "Black";
			case DARK_BLUE -> "Dark Blue";
			case DARK_GREEN -> "Dark Green";
			case DARK_AQUA -> "Dark Aqua";
			case DARK_RED -> "Dark Red";
			case DARK_PURPLE -> "Dark Purple";
			case GOLD -> "Gold";
			case GRAY -> "Gray";
			case DARK_GRAY -> "Dark Gray";
			case BLUE -> "Blue";
			case GREEN -> "Green";
			case AQUA -> "Aqua";
			case RED -> "Red";
			case LIGHT_PURPLE -> "Light Purple";
			case YELLOW -> "Yellow";
			case WHITE -> "White";
			default -> "Unknown";
		};
	}
}
