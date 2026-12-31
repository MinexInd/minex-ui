package net.minex.ui.screen;

import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minex.ui.config.UiPreferences;
import net.minex.ui.layout.UiColumn;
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
	private static final int HEADER_H = 26;
	private static final int FOOTER_H = 30;
	private static final int BODY_H = 156;
	private static final int MODAL_W = 280;
	private static final int[] ACCENT_SWATCHES = {
		0,
		0xFF8B6CEB,
		0xFF5B8DEF,
		0xFF34B371,
		0xFFE6B84C,
		0xFFD95B7A,
		0xFF3CB8D6
	};

	private final UiPreferences prefs;

	private int modalX;
	private int modalY;
	private int modalW;
	private int modalH;
	private int contentX;
	private int contentW;
	private int modeLabelY;
	private int cornersLabelY;
	private int accentLabelY;
	private int accentY;

	public UiSettingsScreen(Screen parent, UiTheme modDefaultTheme) {
		this(parent, modDefaultTheme, UiPreferences.get());
	}

	public UiSettingsScreen(Screen parent, UiTheme modDefaultTheme, UiPreferences preferences) {
		super(Component.literal("UI Settings"), parent);
		this.prefs = preferences != null ? preferences : UiPreferences.get();
		setTheme(modDefaultTheme);
		setPreferences(this.prefs);
	}

	@Override
	protected void init() {
		clearWidgets();

		int maxAvailW = Math.max(200, width - 16);
		modalW = Math.min(maxAvailW, MODAL_W);
		contentW = Math.max(120, modalW - PAD * 2);
		modalH = HEADER_H + PAD + BODY_H + PAD + FOOTER_H;
		modalX = (width - modalW) / 2;
		modalY = Math.max(4, (height - modalH) / 2);
		contentX = modalX + PAD;
		int contentTop = modalY + HEADER_H + PAD;

		UiColumn col = UiColumn.of(contentX, contentTop, contentW, 4);

		modeLabelY = col.take(10, 2);
		int modeY = col.take(18, 8);
		int[] modeX = col.splitX(3, 4);
		int[] modeW = col.splitW(3, 4);
		addModeBtn(modeX[0], modeY, modeW[0], "Default", UiPreferences.ThemeMode.MOD_DEFAULT);
		addModeBtn(modeX[1], modeY, modeW[1], "Dark", UiPreferences.ThemeMode.DARK);
		addModeBtn(modeX[2], modeY, modeW[2], "Light", UiPreferences.ThemeMode.LIGHT);

		int opacityY = col.take(18, 8);
		addThemed(new UiSlider(
			contentX, opacityY, contentW, 18, "Opacity",
			() -> prefs.opacity / 100.0,
			0.88,
			v -> Math.round(v * 100.0) + "%",
			v -> {
				prefs.opacity = (int) Math.round(v * 100.0);
				prefs.save();
			}
		));

		cornersLabelY = col.take(10, 2);
		int cornersY = col.take(18, 8);
		UiPreferences.CornerStyle[] corners = UiPreferences.CornerStyle.values();
		int[] cornerX = col.splitX(corners.length, 4);
		int[] cornerW = col.splitW(corners.length, 4);
		for (int i = 0; i < corners.length; i++) {
			UiPreferences.CornerStyle cs = corners[i];
			UiButton.Style style = prefs.cornerStyle == cs ? UiButton.Style.PRIMARY : UiButton.Style.DEFAULT;
			addThemed(new UiButton(cornerX[i], cornersY, cornerW[i], 18, cs.label(), style, () -> {
				prefs.cornerStyle = cs;
				prefs.save();
				init();
			}));
		}

		accentLabelY = col.take(10, 2);
		accentY = col.take(16, 8);

		int hintsY = col.take(18, 0);
		UiToggle hintsToggle = addThemed(new UiToggle(contentX, hintsY, contentW, 18, "Show hints",
			() -> prefs.showHints, v -> {
				prefs.showHints = v;
				prefs.save();
			}));
		hintsToggle.setShowBadge(false);

		int footerTop = modalY + modalH - FOOTER_H;
		int btnY = footerTop + 5;
		addThemed(new UiButton(contentX, btnY, 64, 20, "Reset", UiButton.Style.SUBTLE_DANGER, () -> {
			prefs.resetDefaults();
			init();
		}));
		addThemed(new UiButton(modalX + modalW - PAD - 56, btnY, 56, 20, "Done", UiButton.Style.PRIMARY, this::onClose));
	}

	private void addModeBtn(int x, int y, int w, String label, UiPreferences.ThemeMode mode) {
		UiButton.Style style = prefs.themeMode == mode ? UiButton.Style.PRIMARY : UiButton.Style.DEFAULT;
		addThemed(new UiButton(x, y, w, 18, label, style, () -> {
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
			int sx = contentX + i * (size + gap);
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
		UiChrome.modal(canvas, modalX, modalY, modalW, modalH, t, cornerRadius());
		UiChrome.divider(canvas, contentX, modalX + modalW - PAD, modalY + HEADER_H, t);
		UiChrome.divider(canvas, contentX, modalX + modalW - PAD, modalY + modalH - FOOTER_H, t);
	}

	@Override
	protected void drawForeground(UiCanvas canvas, int mouseX, int mouseY) {
		UiTheme t = theme();
		int r = Math.min(2, cornerRadius());

		canvas.fillRounded(contentX, modalY + 10, contentX + 6, modalY + 16, r == 0 ? 0 : 1, t.accent());
		canvas.text(font, "\u00A7lUI Settings", contentX + 11, modalY + 9, t.textPrimary(), false);
		if (showHints()) {
			String esc = "[ESC]";
			canvas.text(font, esc, modalX + modalW - PAD - font.width(esc), modalY + 9, t.textMuted(), false);
		}

		UiChrome.separatorText(canvas, font, "MODE", contentX, modeLabelY, contentW, t);
		UiChrome.separatorText(canvas, font, "CORNERS", contentX, cornersLabelY, contentW, t);
		UiChrome.separatorText(canvas, font, "ACCENT", contentX, accentLabelY, contentW, t);

		int size = 16;
		int gap = 4;
		for (int i = 0; i < ACCENT_SWATCHES.length; i++) {
			int sx = contentX + i * (size + gap);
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
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}
}
