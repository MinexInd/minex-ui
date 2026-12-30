package net.minex.ui.theme;

public record UiTheme(
	int panelBg,
	int panelAccent,
	int cardBg,
	int cardBorder,
	int controlBg,
	int controlHover,
	int controlBorder,
	int accent,
	int accentHover,
	int danger,
	int dangerHover,
	int textPrimary,
	int textMuted,
	int textLabel,
	int scrollbarBg,
	int scrollbarThumb,
	int rowHover,
	int selectedFill,
	int selectedBar,
	int selectedText,
	int tooltipBg,
	int tooltipBorder,
	int pad,
	int gap
) {
	public static final UiTheme DEFAULT = new UiTheme(
		0xF010101C,
		0xFF4444CC,
		0xFF141420,
		0xFF333355,
		0xFF222234,
		0xFF32324D,
		0xFF444466,
		0xFF4466DD,
		0xFF5577EE,
		0xFFAA3344,
		0xFFCC4455,
		0xFFEAEAF2,
		0xFF888899,
		0xFF88BBFF,
		0xFF1A1A28,
		0xFF7777BB,
		0x14FFFFFF,
		0x33FFDD55,
		0xFFFFDD55,
		0xFFFFE899,
		0xEE0D0D18,
		0xFF555577,
		14,
		12
	);

	public static final UiTheme VANILLA_MINIMAL = new UiTheme(
		0xD8101010,
		0xFF6A6A6A,
		0xC0181818,
		0xFF505050,
		0xFF2A2A2A,
		0xFF3D3D3D,
		0xFF666666,
		0xFF4A7A4A,
		0xFF5B915B,
		0xFF993333,
		0xFFBB4444,
		0xFFFFFFFF,
		0xFFAAAAAA,
		0xFFE0E0E0,
		0xFF141414,
		0xFF808080,
		0x1AFFFFFF,
		0x33FFFFFF,
		0xFFFFFFFF,
		0xFFFFFFFF,
		0xEE000000,
		0xFF555555,
		12,
		10
	);

	public static final UiTheme HIGH_CONTRAST = new UiTheme(
		0xFF000000,
		0xFFFFFFFF,
		0xFF0A0A0A,
		0xFFFFFFFF,
		0xFF111111,
		0xFF2A2A2A,
		0xFFFFFFFF,
		0xFF0077FF,
		0xFF3399FF,
		0xFFCC0000,
		0xFFFF2222,
		0xFFFFFFFF,
		0xFFD0D0D0,
		0xFFFFFF55,
		0xFF111111,
		0xFFFFFFFF,
		0x33FFFFFF,
		0x44FFFF00,
		0xFFFFFF00,
		0xFFFFFF55,
		0xFF000000,
		0xFFFFFFFF,
		12,
		10
	);

	public static final UiTheme OBSIDIAN_SLATE = new UiTheme(
		0xEC111218,
		0xFF2D3140,
		0xFF181A22,
		0xFF2A2D3A,
		0xFF202330,
		0xFF2A2E3F,
		0xFF34394B,
		0xFF5B8DEF,
		0xFF729EF5,
		0xFFC94A56,
		0xFFD95B67,
		0xFFECEFF4,
		0xFF8A91A6,
		0xFF9BB8F2,
		0xFF101218,
		0xFF34394B,
		0x14FFFFFF,
		0x2E5B8DEF,
		0xFF5B8DEF,
		0xFFECEFF4,
		0xEB100416,
		0xFF4A2A8A,
		12,
		10
	);

	public static final UiTheme MIDNIGHT_AMETHYST = new UiTheme(
		0xEE12101A,
		0xFF332D49,
		0xFF191624,
		0xFF2E2942,
		0xFF231F33,
		0xFF2F2A44,
		0xFF3C3556,
		0xFF8B6CEB,
		0xFF9F84F2,
		0xFFD15268,
		0xFFE0647A,
		0xFFF0EDF8,
		0xFF938CA8,
		0xFFB9A5F5,
		0xFF110F19,
		0xFF3C3556,
		0x14FFFFFF,
		0x338B6CEB,
		0xFF8B6CEB,
		0xFFF0EDF8,
		0xEB100416,
		0xFF532BA3,
		12,
		10
	);

	public static final UiTheme EMERALD_FORGE = new UiTheme(
		0xEE111412,
		0xFF2A362F,
		0xFF171C19,
		0xFF28332C,
		0xFF1F2622,
		0xFF2A342E,
		0xFF35433A,
		0xFF34B371,
		0xFF46C683,
		0xFFD45555,
		0xFFE26666,
		0xFFEDF4EF,
		0xFF86998D,
		0xFF7ED9A6,
		0xFF0F1311,
		0xFF35433A,
		0x14FFFFFF,
		0x2E34B371,
		0xFF34B371,
		0xFFEDF4EF,
		0xEB0E1612,
		0xFF2E6B4B,
		12,
		10
	);

	public static final UiTheme LIGHT_FROST = new UiTheme(
		0xEEF0F2F7,
		0xFFC5CBD8,
		0xFFE4E8F0,
		0xFFCCD2DE,
		0xFFD9DEE8,
		0xFFCDD4E1,
		0xFFB4BCCE,
		0xFF5B6CEB,
		0xFF4657D6,
		0xFFC94452,
		0xFFB33644,
		0xFF1A1D26,
		0xFF5C6478,
		0xFF3A499E,
		0xFFD5DBE6,
		0xFF9AA4B8,
		0x14000000,
		0x285B6CEB,
		0xFF5B6CEB,
		0xFF1A1D26,
		0xF21E2028,
		0xFF4A56B8,
		12,
		10
	);

	public boolean isLight() {
		int r = (panelBg >>> 16) & 0xFF;
		int g = (panelBg >>> 8) & 0xFF;
		int b = panelBg & 0xFF;
		return (r * 299 + g * 587 + b * 114) / 1000 > 140;
	}

	public int topHighlight() {
		return isLight() ? 0x66FFFFFF : 0x1AFFFFFF;
	}

	public UiTheme withAccent(int accentArgb, int accentHoverArgb) {
		return new UiTheme(
			panelBg, panelAccent, cardBg, cardBorder,
			controlBg, controlHover, controlBorder,
			accentArgb, accentHoverArgb, danger, dangerHover,
			textPrimary, textMuted, textLabel,
			scrollbarBg, scrollbarThumb, rowHover,
			selectedFill, selectedBar, selectedText,
			tooltipBg, tooltipBorder, pad, gap
		);
	}
}
