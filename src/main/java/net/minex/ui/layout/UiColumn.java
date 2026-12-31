package net.minex.ui.layout;

public final class UiColumn {
	private final int x;
	private final int width;
	private final int gap;
	private int y;

	private UiColumn(int x, int y, int width, int gap) {
		this.x = x;
		this.y = y;
		this.width = Math.max(0, width);
		this.gap = Math.max(0, gap);
	}

	public static UiColumn of(int x, int y, int width) {
		return new UiColumn(x, y, width, 4);
	}

	public static UiColumn of(int x, int y, int width, int gap) {
		return new UiColumn(x, y, width, gap);
	}

	public int x() {
		return x;
	}

	public int y() {
		return y;
	}

	public int width() {
		return width;
	}

	public int take(int height) {
		return take(height, gap);
	}

	public int take(int height, int spacing) {
		int top = y;
		y += Math.max(0, height) + Math.max(0, spacing);
		return top;
	}

	public void space(int px) {
		y += px;
	}

	public int[] splitX(int count, int colGap) {
		int n = Math.max(1, count);
		int[] xs = new int[n];
		int cellW = Math.max(1, (width - colGap * (n - 1)) / n);
		for (int i = 0; i < n; i++) {
			xs[i] = x + i * (cellW + colGap);
		}
		return xs;
	}

	public int[] splitW(int count, int colGap) {
		int n = Math.max(1, count);
		int[] ws = new int[n];
		int cellW = Math.max(1, (width - colGap * (n - 1)) / n);
		for (int i = 0; i < n; i++) {
			int start = i * (cellW + colGap);
			ws[i] = (i == n - 1) ? Math.max(1, width - start) : cellW;
		}
		return ws;
	}

	public static int clamp(int value, int min, int max) {
		if (max < min) {
			return min;
		}
		return Math.max(min, Math.min(max, value));
	}
}
