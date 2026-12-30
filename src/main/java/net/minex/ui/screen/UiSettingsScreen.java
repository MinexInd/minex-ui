package net.minex.ui.screen;

import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minex.ui.config.UiPreferences;
import net.minex.ui.layout.UiLayout;
import net.minex.ui.platform.UiCanvas;
import net.minex.ui.platform.UiInput;
import net.minex.ui.platform.UiScreen;
import net.minex.ui.theme.UiTheme;
import net.minex.ui.widget.UiButton;
import net.minex.ui.widget.UiChrome;
import net.minex.ui.widget.UiSlider;
import net.minex.ui.widget.UiToggle;

public class UiSettingsScreen extends UiScreen {
	private static final int PAD = 12;
	private static final int GAP = 12;
	private static final int HEADER_H = 26;
	private static final int FOOTER_H = 30;
	private static final int[] ACCENT_SWATCHES = {
		0,          // mod default
		0xFF8B6CEB, // amethyst
		0xFF5B8DEF, // slate blue
		0xFF34B371, // emerald
		0xFFE6B84C, // gold
		0xFFD95B7A, // rose
		0xFF3CB8D6  // cyan
	};

	private final UiPreferences prefs = UiPreferences.get();

	private int modalX;
	private int modalY;
	private int modalW;
	private int modalH;
	private int leftX;
	private int leftW;
	private int rightX;
	private int rightW;
	private int contentTop;
	private int accentY;

	public UiSettingsScreen(Screen parent, UiTheme modDefaultTheme) {
		super(Component.literal("UI Settings"), parent);
		setTheme(modDefaultTheme);
	}

	@Override
	protected void init() {
		clearWidgets();

		int maxAvailW = Math.max(240, width - 16);
		modalW = Math.min(maxAvailW, UiLayout.clamp(470, Math.min(340, maxAvailW), 470));
		int innerW = Math.max(120, modalW - PAD * 2);
		leftW = Math.max(100, (innerW - GAP) * 58 / 100);
		rightW = Math.max(80, innerW - GAP - leftW);
		modalH = HEADER_H + PAD + 168 + PAD + FOOTER_H;
		modalX = (width - modalW) / 2;
		modalY = Math.max(4, (height - modalH) / 2);
		leftX = modalX + PAD;
		rightX = leftX + leftW + GAP;
		contentTop = modalY + HEADER_H + PAD;

		int y = contentTop + 11;
		int modeW = (leftW - 8) / 3;
		addModeBtn(leftX, y, modeW, "Auto", UiPreferences.ThemeMode.MOD_DEFAULT);
		addModeBtn(leftX + modeW + 4, y, modeW, "Dark", UiPreferences.ThemeMode.DARK);
		addModeBtn(leftX + (modeW + 4) * 2, y, leftW - (modeW + 4) * 2, "Light", UiPreferences.ThemeMode.LIGHT);

		y += 30;
		UiPreferences.Preset[] presets = UiPreferences.Preset.values();
		int pCols = 3;
		int pW = (leftW - 4 * (pCols - 1)) / pCols;
		for (int i = 0; i < presets.length; i++) {
			int col = i % pCols;
			int row = i / pCols;
			int px = leftX + col * (pW + 4);
			int py = y + row * 20;
			int bw = col == pCols - 1 ? leftX + leftW - px : pW;
			UiPreferences.Preset p = presets[i];
			UiButton.Style style = (prefs.themeMode != UiPreferences.ThemeMode.MOD_DEFAULT && prefs.preset == p)
				? UiButton.Style.PRIMARY : UiButton.Style.DEFAULT;
			addThemed(new UiButton(px, py, bw, 17, p.label(), style, () -> {
				prefs.themeMode = p == UiPreferences.Preset.LIGHT_FROST
					? UiPreferences.ThemeMode.LIGHT : UiPreferences.ThemeMode.DARK;
				prefs.preset = p;
				prefs.save();
				init();
			}));
		}

		y += 46;
		addThemed(new UiSlider(
			leftX, y, leftW, 18, "Opacity",
			(prefs.opacity - 50) / 50.0,
			(88 - 50) / 50.0,
			v -> Math.round(50 + v * 50) + "%",
			v -> {
				prefs.opacity = (int) Math.round(50 + v * 50);
				prefs.save();
			}
		));

		y += 30;
		UiPreferences.CornerStyle[] corners = UiPreferences.CornerStyle.values();
		int cW = (leftW - 8) / 3;
		for (int i = 0; i < corners.length; i++) {
			UiPreferences.CornerStyle cs = corners[i];
			int cx = leftX + i * (cW + 4);
			int cw = i == corners.length - 1 ? leftX + leftW - cx : cW;
			UiButton.Style style = prefs.cornerStyle == cs ? UiButton.Style.PRIMARY : UiButton.Style.DEFAULT;
			addThemed(new UiButton(cx, y, cw, 17, cs.label(), style, () -> {
				prefs.cornerStyle = cs;
				prefs.save();
				init();
			}));
		}

		accentY = y + 32;

		int previewY = contentTop + 11;
		addThemed(new UiToggle(rightX + 8, previewY + 34, rightW - 16, 18, "Sample", true, v -> {
		}));
		addThemed(new UiSlider(rightX + 8, previewY + 58, rightW - 16, 16, "Level", 0.72, 0.72,
			v -> Math.round(v * 100) + "%", v -> {
			}));
		UiToggle hintsToggle = addThemed(new UiToggle(rightX + 8, previewY + 96, rightW - 16, 18, "Show hints", prefs.showHints, v -> {
			prefs.showHints = v;
			prefs.save();
		}));
		hintsToggle.setShowBadge(false);

		int footerTop = modalY + modalH - FOOTER_H;
		int btnY = footerTop + 5;
		addThemed(new UiButton(leftX, btnY, 64, 20, "Reset", UiButton.Style.SUBTLE_DANGER, () -> {
			prefs.resetDefaults();
			init();
		}));
		addThemed(new UiButton(modalX + modalW - PAD - 56, btnY, 56, 20, "Done", UiButton.Style.PRIMARY, this::onClose));
	}

	private void addModeBtn(int x, int y, int w, String label, UiPreferences.ThemeMode mode) {
		UiButton.Style style = prefs.themeMode == mode ? UiButton.Style.PRIMARY : UiButton.Style.DEFAULT;
		addThemed(new UiButton(x, y, w, 17, label, style, () -> {
			prefs.themeMode = mode;
			prefs.save();
			init();
		}));
	}

	@Override
	protected boolean handleMouseClick(double mouseX, double mouseY, int button, boolean doubled) {
		if (!UiInput.isLeftButton(button)) {
			return false;
		}
		int size = 16;
		int gap = 4;
		for (int i = 0; i < ACCENT_SWATCHES.length; i++) {
			int sx = leftX + i * (size + gap);
			if (mouseX >= sx && mouseX < sx + size && mouseY >= accentY && mouseY < accentY + size) {
				prefs.accentOverride = ACCENT_SWATCHES[i];
				prefs.save();
				return true;
			}
		}
		return false;
	}

	@Override
	protected void drawBackground(UiCanvas canvas) {
		UiTheme t = theme();
		UiChrome.modal(canvas, modalX, modalY, modalW, modalH, t);
		UiChrome.divider(canvas, modalX + PAD, modalX + modalW - PAD, modalY + HEADER_H, t);
		UiChrome.divider(canvas, modalX + PAD, modalX + modalW - PAD, modalY + modalH - FOOTER_H, t);

		int previewY = contentTop + 11;
		int r = Math.min(2, cornerRadius());
		canvas.fillRounded(rightX, previewY, rightX + rightW, previewY + 124, r, t.cardBg());
		canvas.outlineRounded(rightX, previewY, rightX + rightW, previewY + 124, r, t.cardBorder());
	}

	@Override
	protected void drawForeground(UiCanvas canvas, int mouseX, int mouseY) {
		UiTheme t = theme();
		int r = Math.min(2, cornerRadius());

		canvas.fillRounded(modalX + PAD, modalY + 10, modalX + PAD + 6, modalY + 16, r == 0 ? 0 : 1, t.accent());
		canvas.text(font, "\u00A7lMinex UI Settings", modalX + PAD + 11, modalY + 9, t.textPrimary(), false);
		if (showHints()) {
			String esc = "[ESC]";
			canvas.text(font, esc, modalX + modalW - PAD - font.width(esc), modalY + 9, t.textMuted(), false);
		}

		canvas.text(font, "MODE", leftX, contentTop, t.textLabel(), false);
		canvas.text(font, "PRESET", leftX, contentTop + 30, t.textLabel(), false);
		canvas.text(font, "CORNERS", leftX, contentTop + 107, t.textLabel(), false);
		canvas.text(font, "ACCENT", leftX, accentY - 11, t.textLabel(), false);

		int size = 16;
		int gap = 4;
		for (int i = 0; i < ACCENT_SWATCHES.length; i++) {
			int sx = leftX + i * (size + gap);
			int argb = ACCENT_SWATCHES[i];
			boolean active = prefs.accentOverride == argb;
			canvas.fillRounded(sx, accentY, sx + size, accentY + size, r == 0 ? 0 : 1,
				active ? t.textPrimary() : t.controlBorder());
			if (argb == 0) {
				canvas.fillRounded(sx + 2, accentY + 2, sx + size - 2, accentY + size - 2, r == 0 ? 0 : 1, t.cardBg());
				canvas.centeredText(font, "D", sx + size / 2, accentY + 4, t.textMuted());
			} else {
				canvas.fillRounded(sx + 2, accentY + 2, sx + size - 2, accentY + size - 2, r == 0 ? 0 : 1, argb);
			}
		}

		int previewY = contentTop + 11;
		canvas.text(font, "PREVIEW", rightX, contentTop, t.textLabel(), false);
		int topFill = UiCanvas.withAlpha(t.accent(), t.isLight() ? 0x38 : 0x52);
		int botFill = UiCanvas.withAlpha(t.accent(), t.isLight() ? 0x1E : 0x26);
		canvas.fillGradientRounded(rightX + 8, previewY + 8, rightX + rightW - 8, previewY + 28, r, topFill, botFill);
		canvas.outlineRounded(rightX + 8, previewY + 8, rightX + rightW - 8, previewY + 28, r, t.accentHover());
		canvas.text(font, "Selected row", rightX + 14, previewY + 14, t.textPrimary(), false);

		if (showHints()) {
			canvas.centeredText(font, "Applies to all MinexInd mods",
				modalX + modalW / 2, modalY + modalH - FOOTER_H + 11, t.textMuted());
		}
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}
}
