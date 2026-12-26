package net.minex.ui.layout;

public record UiLayout(
	Mode mode,
	int scaledWidth,
	int scaledHeight,
	int panelX,
	int panelW,
	int outerMargin,
	int pad,
	int gap,
	int headerH,
	int controlsH,
	int footerH,
	int listH
) {
	public enum Mode {
		STANDARD,
		COMPACT,
		SCROLL_ROOT
	}

	public static final int MIN_LIST_H = 64;
	public static final int MAX_LIST_H = 220;
	public static final int MIN_PANEL_W = 260;
	public static final int MAX_PANEL_W = 520;

	public static UiLayout compute(int scaledWidth, int scaledHeight) {
		boolean standard = scaledWidth >= 420 && scaledHeight >= 280;
		if (standard) {
			int outerMargin = 24;
			int headerH = 32;
			int controlsH = 72;
			int footerH = 36;
			int available = scaledHeight - (outerMargin * 2 + headerH + controlsH + footerH);
			if (available >= MIN_LIST_H) {
				int panelW = clamp(scaledWidth - 80, MIN_PANEL_W, MAX_PANEL_W);
				return new UiLayout(
					Mode.STANDARD,
					scaledWidth,
					scaledHeight,
					(scaledWidth - panelW) / 2,
					panelW,
					outerMargin,
					14,
					12,
					headerH,
					controlsH,
					footerH,
					clamp(available, MIN_LIST_H, MAX_LIST_H)
				);
			}
		}

		int outerMargin = 12;
		int headerH = 24;
		int controlsH = 56;
		int footerH = 28;
		int available = scaledHeight - (outerMargin * 2 + headerH + controlsH + footerH);
		int panelW = Math.min(scaledWidth - 8, clamp(scaledWidth - 32, MIN_PANEL_W, MAX_PANEL_W));
		if (panelW < 1) {
			panelW = Math.max(1, scaledWidth);
		}
		Mode mode = available >= MIN_LIST_H ? Mode.COMPACT : Mode.SCROLL_ROOT;
		int listH = mode == Mode.COMPACT ? clamp(available, MIN_LIST_H, MAX_LIST_H) : MIN_LIST_H;
		return new UiLayout(
			mode,
			scaledWidth,
			scaledHeight,
			(scaledWidth - panelW) / 2,
			panelW,
			outerMargin,
			10,
			8,
			headerH,
			controlsH,
			footerH,
			listH
		);
	}

	public int innerX() {
		return panelX + pad;
	}

	public int innerW() {
		return Math.max(1, panelW - pad * 2);
	}

	public int columnW(int columns) {
		if (columns <= 1) {
			return innerW();
		}
		return Math.max(1, (innerW() - gap * (columns - 1)) / columns);
	}

	public static int clamp(int value, int min, int max) {
		if (max < min) {
			return min;
		}
		return Math.max(min, Math.min(max, value));
	}
}
