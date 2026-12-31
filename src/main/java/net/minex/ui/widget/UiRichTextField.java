package net.minex.ui.widget;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minex.ui.platform.UiCanvas;
import net.minex.ui.platform.UiInput;
import net.minex.ui.platform.UiWidget;
import net.minex.ui.theme.UiTheme;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Objects;

public class UiRichTextField extends UiWidget {
	public record CharStyle(
		ChatFormatting color,
		boolean bold,
		boolean italic,
		boolean underline,
		boolean strikethrough,
		boolean obfuscated
	) {
		public static final CharStyle EMPTY = new CharStyle(null, false, false, false, false, false);

		public CharStyle withColor(ChatFormatting next) {
			return new CharStyle(next, bold, italic, underline, strikethrough, obfuscated);
		}

		public CharStyle withBold(boolean next) {
			return new CharStyle(color, next, italic, underline, strikethrough, obfuscated);
		}

		public CharStyle withItalic(boolean next) {
			return new CharStyle(color, bold, next, underline, strikethrough, obfuscated);
		}

		public CharStyle withUnderline(boolean next) {
			return new CharStyle(color, bold, italic, next, strikethrough, obfuscated);
		}

		public CharStyle withStrikethrough(boolean next) {
			return new CharStyle(color, bold, italic, underline, next, obfuscated);
		}

		public CharStyle withObfuscated(boolean next) {
			return new CharStyle(color, bold, italic, underline, strikethrough, next);
		}
	}

	private record Snapshot(String text, List<CharStyle> styles, int cursor, int anchor) {
	}

	private static final int MAX_UNDO = 40;
	private static final long MULTI_CLICK_MS = 320L;

	private final StringBuilder text = new StringBuilder();
	private final List<CharStyle> styles = new ArrayList<>();
	private final Deque<Snapshot> undoStack = new ArrayDeque<>();
	private final Deque<Snapshot> redoStack = new ArrayDeque<>();

	private CharStyle typingStyle = CharStyle.EMPTY;
	private int cursor;
	private int anchor;
	private int scrollX;
	private int maxLength = 255;
	private String placeholder = "";
	private Runnable onChange;
	private int tickCounter;
	private boolean dragging;
	private long lastClickMs;
	private int clickCount;
	private int lastClickIndex = -1;

	public UiRichTextField(int x, int y, int width, int height, String placeholder) {
		super(x, y, width, height, Component.empty());
		this.placeholder = placeholder != null ? placeholder : "";
	}

	public void setPlaceholder(String placeholder) {
		this.placeholder = placeholder != null ? placeholder : "";
	}

	public void setMaxLength(int maxLength) {
		this.maxLength = Math.max(1, maxLength);
	}

	public void setOnChange(Runnable onChange) {
		this.onChange = onChange;
	}

	public void tick() {
		tickCounter++;
	}

	public boolean isEmpty() {
		return text.isEmpty();
	}

	public String rawText() {
		return text.toString();
	}

	public boolean hasSelection() {
		return anchor != cursor;
	}

	public int selStart() {
		return Math.min(anchor, cursor);
	}

	public int selEnd() {
		return Math.max(anchor, cursor);
	}

	public void setFromSectionString(String raw) {
		text.setLength(0);
		styles.clear();
		undoStack.clear();
		redoStack.clear();
		CharStyle current = CharStyle.EMPTY;
		if (raw != null) {
			for (int i = 0; i < raw.length() && text.length() < maxLength; i++) {
				char ch = raw.charAt(i);
				if ((ch == '\u00A7' || ch == '&') && i + 1 < raw.length()) {
					char code = Character.toLowerCase(raw.charAt(i + 1));
					ChatFormatting fmt = formattingFor(code);
					if (fmt != null) {
						if (isColor(fmt)) {
							current = new CharStyle(fmt, false, false, false, false, false);
						} else if (fmt == ChatFormatting.RESET) {
							current = CharStyle.EMPTY;
						} else {
							current = toggleFlag(current, fmt);
						}
						i++;
						continue;
					}
				}
				text.append(ch);
				styles.add(current);
			}
		}
		cursor = text.length();
		anchor = cursor;
		scrollX = 0;
		typingStyle = styles.isEmpty() ? CharStyle.EMPTY : styles.get(styles.size() - 1);
	}

	public String toSectionString() {
		return toSectionString(0, text.length());
	}

	public String toSectionString(int from, int to) {
		int start = clamp(from, 0, text.length());
		int end = clamp(to, start, text.length());
		StringBuilder out = new StringBuilder();
		CharStyle prev = CharStyle.EMPTY;
		for (int i = start; i < end; i++) {
			CharStyle st = styles.get(i);
			if (!st.equals(prev)) {
				boolean needReset = (prev.color() != null && st.color() == null)
					|| (prev.bold() && !st.bold())
					|| (prev.italic() && !st.italic())
					|| (prev.underline() && !st.underline())
					|| (prev.strikethrough() && !st.strikethrough())
					|| (prev.obfuscated() && !st.obfuscated());
				if (needReset) {
					if (st.color() != null) {
						appendCode(out, codeFor(st.color()));
					} else {
						appendCode(out, 'r');
					}
					if (st.bold()) appendCode(out, 'l');
					if (st.italic()) appendCode(out, 'o');
					if (st.underline()) appendCode(out, 'n');
					if (st.strikethrough()) appendCode(out, 'm');
					if (st.obfuscated()) appendCode(out, 'k');
				} else {
					if (!Objects.equals(prev.color(), st.color()) && st.color() != null) {
						appendCode(out, codeFor(st.color()));
						if (st.bold()) appendCode(out, 'l');
						if (st.italic()) appendCode(out, 'o');
						if (st.underline()) appendCode(out, 'n');
						if (st.strikethrough()) appendCode(out, 'm');
						if (st.obfuscated()) appendCode(out, 'k');
					} else {
						if (!prev.bold() && st.bold()) appendCode(out, 'l');
						if (!prev.italic() && st.italic()) appendCode(out, 'o');
						if (!prev.underline() && st.underline()) appendCode(out, 'n');
						if (!prev.strikethrough() && st.strikethrough()) appendCode(out, 'm');
						if (!prev.obfuscated() && st.obfuscated()) appendCode(out, 'k');
					}
				}
				prev = st;
			}
			out.append(text.charAt(i));
		}
		return out.toString();
	}

	public Component toComponent() {
		return toComponent(0, text.length());
	}

	public Component toComponent(int from, int to) {
		int start = clamp(from, 0, text.length());
		int end = clamp(to, start, text.length());
		if (start >= end) {
			return Component.empty();
		}
		MutableComponent result = Component.empty();
		int runStart = start;
		CharStyle runStyle = styles.get(start);
		for (int i = start + 1; i <= end; i++) {
			if (i == end || !styles.get(i).equals(runStyle)) {
				result.append(styledRun(text.substring(runStart, i), runStyle));
				if (i < end) {
					runStart = i;
					runStyle = styles.get(i);
				}
			}
		}
		return result;
	}

	private static MutableComponent styledRun(String s, CharStyle st) {
		MutableComponent chunk = Component.literal(s);
		if (st.color() != null) chunk = chunk.withStyle(st.color());
		if (st.bold()) chunk = chunk.withStyle(ChatFormatting.BOLD);
		if (st.italic()) chunk = chunk.withStyle(ChatFormatting.ITALIC);
		if (st.underline()) chunk = chunk.withStyle(ChatFormatting.UNDERLINE);
		if (st.strikethrough()) chunk = chunk.withStyle(ChatFormatting.STRIKETHROUGH);
		if (st.obfuscated()) chunk = chunk.withStyle(ChatFormatting.OBFUSCATED);
		return chunk;
	}

	public CharStyle activeStyle() {
		if (!hasSelection()) {
			return typingStyle;
		}
		int s = selStart();
		int e = selEnd();
		ChatFormatting color = styles.get(s).color();
		boolean bold = true;
		boolean italic = true;
		boolean underline = true;
		boolean strike = true;
		boolean obf = true;
		for (int i = s; i < e; i++) {
			CharStyle st = styles.get(i);
			if (!Objects.equals(color, st.color())) {
				color = null;
			}
			bold &= st.bold();
			italic &= st.italic();
			underline &= st.underline();
			strike &= st.strikethrough();
			obf &= st.obfuscated();
		}
		return new CharStyle(color, bold, italic, underline, strike, obf);
	}

	public void applyFormatCode(String code) {
		if (code == null || code.length() < 2) {
			return;
		}
		char prefix = code.charAt(0);
		if (prefix != '&' && prefix != '\u00A7') {
			return;
		}
		ChatFormatting fmt = formattingFor(Character.toLowerCase(code.charAt(1)));
		if (fmt == null) {
			return;
		}
		if (!hasSelection()) {
			if (fmt == ChatFormatting.RESET) {
				typingStyle = CharStyle.EMPTY;
			} else if (isColor(fmt)) {
				typingStyle = typingStyle.withColor(fmt);
			} else {
				typingStyle = toggleFlag(typingStyle, fmt);
			}
			return;
		}
		pushUndo();
		int s = selStart();
		int e = selEnd();
		if (fmt == ChatFormatting.RESET) {
			for (int i = s; i < e; i++) {
				styles.set(i, CharStyle.EMPTY);
			}
			typingStyle = CharStyle.EMPTY;
		} else if (isColor(fmt)) {
			for (int i = s; i < e; i++) {
				styles.set(i, styles.get(i).withColor(fmt));
			}
			typingStyle = typingStyle.withColor(fmt);
		} else {
			boolean allSet = true;
			for (int i = s; i < e; i++) {
				if (!hasFlag(styles.get(i), fmt)) {
					allSet = false;
					break;
				}
			}
			boolean next = !allSet;
			for (int i = s; i < e; i++) {
				styles.set(i, setFlag(styles.get(i), fmt, next));
			}
			typingStyle = setFlag(typingStyle, fmt, next);
		}
		fireChange();
	}

	@Override
	protected void draw(UiCanvas canvas, int mouseX, int mouseY) {
		UiTheme t = theme();
		Font font = Minecraft.getInstance().font;
		int x = getX();
		int y = getY();
		int w = getWidth();
		int h = getHeight();

		int r = Math.min(2, cornerRadius());
		canvas.fillRounded(x, y, x + w, y + h, r, t.scrollbarBg());
		canvas.outlineRounded(x, y, x + w, y + h, r, isFocused() ? t.accent() : t.controlBorder());

		if (!canvas.pushScissor(x + 3, y + 1, x + w - 3, y + h - 1)) {
			return;
		}
		try {
			int viewW = Math.max(1, w - 8);
			int cursorPx = font.width(toComponent(0, cursor));
			if (cursorPx - scrollX > viewW) {
				scrollX = cursorPx - viewW;
			} else if (cursorPx - scrollX < 0) {
				scrollX = cursorPx;
			}
			int totalW = font.width(toComponent());
			if (scrollX > 0 && totalW - scrollX < viewW) {
				scrollX = Math.max(0, totalW - viewW);
			}

			int textX = x + 4 - scrollX;
			int textY = y + (h - 8) / 2;

			if (hasSelection()) {
				int sPx = font.width(toComponent(0, selStart()));
				int ePx = font.width(toComponent(0, selEnd()));
				canvas.fill(textX + sPx, y + 3, textX + ePx, y + h - 3, t.selectedFill());
			}

			if (text.isEmpty() && !isFocused()) {
				canvas.text(font, placeholder, textX, textY, t.textMuted(), false);
			} else if (!text.isEmpty()) {
				canvas.text(font, toComponent(), textX, textY, t.textPrimary(), false);
			}

			if (isFocused() && (tickCounter / 6) % 2 == 0) {
				int cx = textX + cursorPx;
				canvas.fill(cx, y + 3, cx + 1, y + h - 3, t.textPrimary());
			}
		} finally {
			canvas.popScissor();
		}
	}

	@Override
	protected boolean handleClick(double mouseX, double mouseY, boolean left, boolean right) {
		if (!left || !isMouseOver(mouseX, mouseY)) {
			return false;
		}
		int idx = indexAtPixel(mouseX);
		long now = System.currentTimeMillis();
		if (now - lastClickMs <= MULTI_CLICK_MS && Math.abs(idx - lastClickIndex) <= 1) {
			clickCount++;
		} else {
			clickCount = 1;
		}
		lastClickMs = now;
		lastClickIndex = idx;
		tickCounter = 0;

		if (clickCount >= 3) {
			anchor = 0;
			cursor = text.length();
			dragging = false;
			return true;
		}
		if (clickCount == 2) {
			anchor = wordStart(idx);
			cursor = wordEnd(idx);
			dragging = false;
			return true;
		}

		cursor = idx;
		if (!UiInput.isShiftDown()) {
			anchor = idx;
		}
		syncTypingStyleToCursor();
		dragging = true;
		return true;
	}

	@Override
	protected boolean handleDrag(double mouseX, double mouseY, double deltaX, double deltaY, boolean left) {
		if (!dragging || !left) {
			return false;
		}
		cursor = indexAtPixel(mouseX);
		tickCounter = 0;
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
	protected boolean handleKey(int keyCode, int scanCode, int modifiers) {
		if (!isFocused()) {
			return false;
		}
		boolean ctrl = UiInput.isControlDown();
		boolean shift = UiInput.isShiftDown();
		tickCounter = 0;

		if (ctrl) {
			if (keyCode == InputConstants.KEY_A) {
				anchor = 0;
				cursor = text.length();
				return true;
			}
			if (keyCode == InputConstants.KEY_C) {
				if (hasSelection()) {
					UiInput.setClipboard(toSectionString(selStart(), selEnd()));
				}
				return true;
			}
			if (keyCode == InputConstants.KEY_X) {
				if (hasSelection()) {
					UiInput.setClipboard(toSectionString(selStart(), selEnd()));
					pushUndo();
					deleteSelection();
					fireChange();
				}
				return true;
			}
			if (keyCode == InputConstants.KEY_V) {
				pasteText(UiInput.getClipboard());
				return true;
			}
			if (keyCode == InputConstants.KEY_Z) {
				undo();
				return true;
			}
			if (keyCode == InputConstants.KEY_Y) {
				redo();
				return true;
			}
			if (keyCode == InputConstants.KEY_B) {
				applyFormatCode("&l");
				return true;
			}
			if (keyCode == InputConstants.KEY_I) {
				applyFormatCode("&o");
				return true;
			}
			if (keyCode == InputConstants.KEY_U) {
				applyFormatCode("&n");
				return true;
			}
		}

		if (keyCode == InputConstants.KEY_LEFT) {
			cursor = ctrl ? prevWord(cursor) : Math.max(0, cursor - 1);
			if (!shift) {
				anchor = cursor;
				syncTypingStyleToCursor();
			}
			return true;
		}
		if (keyCode == InputConstants.KEY_RIGHT) {
			cursor = ctrl ? nextWord(cursor) : Math.min(text.length(), cursor + 1);
			if (!shift) {
				anchor = cursor;
				syncTypingStyleToCursor();
			}
			return true;
		}
		if (keyCode == InputConstants.KEY_HOME) {
			cursor = 0;
			if (!shift) {
				anchor = cursor;
				syncTypingStyleToCursor();
			}
			return true;
		}
		if (keyCode == InputConstants.KEY_END) {
			cursor = text.length();
			if (!shift) {
				anchor = cursor;
				syncTypingStyleToCursor();
			}
			return true;
		}
		if (keyCode == InputConstants.KEY_BACKSPACE) {
			if (hasSelection()) {
				pushUndo();
				deleteSelection();
				fireChange();
			} else if (cursor > 0) {
				pushUndo();
				int from = ctrl ? prevWord(cursor) : cursor - 1;
				deleteRange(from, cursor);
				cursor = from;
				anchor = cursor;
				fireChange();
			}
			return true;
		}
		if (keyCode == InputConstants.KEY_DELETE) {
			if (hasSelection()) {
				pushUndo();
				deleteSelection();
				fireChange();
			} else if (cursor < text.length()) {
				pushUndo();
				int to = ctrl ? nextWord(cursor) : cursor + 1;
				deleteRange(cursor, to);
				fireChange();
			}
			return true;
		}
		return false;
	}

	@Override
	protected boolean handleChar(int codePoint, int modifiers) {
		if (!isFocused() || codePoint < 32 || codePoint == 127 || codePoint == '\u00A7') {
			return false;
		}
		String ch = new String(Character.toChars(codePoint));
		pushUndo();
		if (hasSelection()) {
			deleteSelection();
		}
		if (text.length() + ch.length() <= maxLength) {
			text.insert(cursor, ch);
			for (int i = 0; i < ch.length(); i++) {
				styles.add(cursor + i, typingStyle);
			}
			cursor += ch.length();
			anchor = cursor;
			tickCounter = 0;
			fireChange();
		}
		return true;
	}

	private void pasteText(String clip) {
		if (clip == null || clip.isEmpty()) {
			return;
		}
		pushUndo();
		if (hasSelection()) {
			deleteSelection();
		}
		CharStyle current = typingStyle;
		for (int i = 0; i < clip.length() && text.length() < maxLength; i++) {
			char ch = clip.charAt(i);
			if (ch == '\r' || ch == '\n') {
				continue;
			}
			if ((ch == '\u00A7' || ch == '&') && i + 1 < clip.length()) {
				ChatFormatting fmt = formattingFor(Character.toLowerCase(clip.charAt(i + 1)));
				if (fmt != null) {
					if (isColor(fmt)) {
						current = new CharStyle(fmt, false, false, false, false, false);
					} else if (fmt == ChatFormatting.RESET) {
						current = CharStyle.EMPTY;
					} else {
						current = toggleFlag(current, fmt);
					}
					i++;
					continue;
				}
			}
			if (ch < 32 || ch == 127 || ch == '\u00A7') {
				continue;
			}
			text.insert(cursor, ch);
			styles.add(cursor, current);
			cursor++;
		}
		anchor = cursor;
		typingStyle = current;
		fireChange();
	}

	private void pushUndo() {
		if (undoStack.size() >= MAX_UNDO) {
			undoStack.removeFirst();
		}
		undoStack.addLast(new Snapshot(text.toString(), new ArrayList<>(styles), cursor, anchor));
		redoStack.clear();
	}

	private void undo() {
		if (undoStack.isEmpty()) {
			return;
		}
		redoStack.addLast(new Snapshot(text.toString(), new ArrayList<>(styles), cursor, anchor));
		restoreSnapshot(undoStack.removeLast());
	}

	private void redo() {
		if (redoStack.isEmpty()) {
			return;
		}
		undoStack.addLast(new Snapshot(text.toString(), new ArrayList<>(styles), cursor, anchor));
		restoreSnapshot(redoStack.removeLast());
	}

	private void restoreSnapshot(Snapshot snap) {
		text.setLength(0);
		text.append(snap.text());
		styles.clear();
		styles.addAll(snap.styles());
		cursor = clamp(snap.cursor(), 0, text.length());
		anchor = clamp(snap.anchor(), 0, text.length());
		syncTypingStyleToCursor();
		fireChange();
	}

	private void deleteSelection() {
		int s = selStart();
		int e = selEnd();
		deleteRange(s, e);
		cursor = s;
		anchor = s;
	}

	private void deleteRange(int from, int to) {
		if (from >= to) {
			return;
		}
		text.delete(from, to);
		styles.subList(from, to).clear();
	}

	private void syncTypingStyleToCursor() {
		if (cursor > 0 && cursor - 1 < styles.size()) {
			typingStyle = styles.get(cursor - 1);
		} else if (!styles.isEmpty()) {
			typingStyle = styles.get(0);
		} else {
			typingStyle = CharStyle.EMPTY;
		}
	}

	private int indexAtPixel(double mouseX) {
		Font font = Minecraft.getInstance().font;
		double target = mouseX - (getX() + 4) + scrollX;
		if (target <= 0) {
			return 0;
		}
		int best = text.length();
		double prevW = 0;
		for (int i = 1; i <= text.length(); i++) {
			double curW = font.width(toComponent(0, i));
			if (target < curW) {
				best = (target - prevW < curW - target) ? i - 1 : i;
				break;
			}
			prevW = curW;
		}
		return best;
	}

	private int prevWord(int pos) {
		int i = pos;
		while (i > 0 && Character.isWhitespace(text.charAt(i - 1))) i--;
		while (i > 0 && !Character.isWhitespace(text.charAt(i - 1))) i--;
		return i;
	}

	private int nextWord(int pos) {
		int i = pos;
		int len = text.length();
		while (i < len && !Character.isWhitespace(text.charAt(i))) i++;
		while (i < len && Character.isWhitespace(text.charAt(i))) i++;
		return i;
	}

	private int wordStart(int pos) {
		int i = clamp(pos, 0, text.length());
		while (i > 0 && !Character.isWhitespace(text.charAt(i - 1))) i--;
		return i;
	}

	private int wordEnd(int pos) {
		int i = clamp(pos, 0, text.length());
		int len = text.length();
		while (i < len && !Character.isWhitespace(text.charAt(i))) i++;
		return i;
	}

	private void fireChange() {
		if (onChange != null) {
			onChange.run();
		}
	}

	private static int clamp(int value, int min, int max) {
		return Math.max(min, Math.min(max, value));
	}

	private static void appendCode(StringBuilder out, char code) {
		if (code != '\0') {
			out.append('\u00A7').append(code);
		}
	}

	private static boolean hasFlag(CharStyle st, ChatFormatting fmt) {
		return switch (fmt) {
			case BOLD -> st.bold();
			case ITALIC -> st.italic();
			case UNDERLINE -> st.underline();
			case STRIKETHROUGH -> st.strikethrough();
			case OBFUSCATED -> st.obfuscated();
			default -> false;
		};
	}

	private static CharStyle setFlag(CharStyle st, ChatFormatting fmt, boolean value) {
		return switch (fmt) {
			case BOLD -> st.withBold(value);
			case ITALIC -> st.withItalic(value);
			case UNDERLINE -> st.withUnderline(value);
			case STRIKETHROUGH -> st.withStrikethrough(value);
			case OBFUSCATED -> st.withObfuscated(value);
			default -> st;
		};
	}

	private static CharStyle toggleFlag(CharStyle st, ChatFormatting fmt) {
		return setFlag(st, fmt, !hasFlag(st, fmt));
	}

	private static boolean isColor(ChatFormatting f) {
		return switch (f) {
			case BLACK, DARK_BLUE, DARK_GREEN, DARK_AQUA, DARK_RED, DARK_PURPLE, GOLD, GRAY,
				DARK_GRAY, BLUE, GREEN, AQUA, RED, LIGHT_PURPLE, YELLOW, WHITE -> true;
			default -> false;
		};
	}

	private static ChatFormatting formattingFor(char code) {
		return switch (code) {
			case '0' -> ChatFormatting.BLACK;
			case '1' -> ChatFormatting.DARK_BLUE;
			case '2' -> ChatFormatting.DARK_GREEN;
			case '3' -> ChatFormatting.DARK_AQUA;
			case '4' -> ChatFormatting.DARK_RED;
			case '5' -> ChatFormatting.DARK_PURPLE;
			case '6' -> ChatFormatting.GOLD;
			case '7' -> ChatFormatting.GRAY;
			case '8' -> ChatFormatting.DARK_GRAY;
			case '9' -> ChatFormatting.BLUE;
			case 'a' -> ChatFormatting.GREEN;
			case 'b' -> ChatFormatting.AQUA;
			case 'c' -> ChatFormatting.RED;
			case 'd' -> ChatFormatting.LIGHT_PURPLE;
			case 'e' -> ChatFormatting.YELLOW;
			case 'f' -> ChatFormatting.WHITE;
			case 'l' -> ChatFormatting.BOLD;
			case 'o' -> ChatFormatting.ITALIC;
			case 'n' -> ChatFormatting.UNDERLINE;
			case 'm' -> ChatFormatting.STRIKETHROUGH;
			case 'k' -> ChatFormatting.OBFUSCATED;
			case 'r' -> ChatFormatting.RESET;
			default -> null;
		};
	}

	private static char codeFor(ChatFormatting f) {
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
}
